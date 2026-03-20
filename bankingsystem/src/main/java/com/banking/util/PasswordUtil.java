package com.banking.util;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class PasswordUtil {

    private static final int PBKDF2_ITERATIONS = 65536;
    private static final int PBKDF2_KEY_LENGTH = 256;
    private static final int SALT_BYTES = 16;
    private static final String PBKDF2_PREFIX = "pbkdf2";

    private PasswordUtil() {
    }

    public static String hashPassword(String plainPassword) {
        ValidationUtil.requireNonEmpty(plainPassword, "Password");

        if (isBcryptAvailable()) {
            return hashWithBcrypt(plainPassword);
        }

        return hashWithPbkdf2(plainPassword);
    }

    public static boolean verifyPassword(String plainPassword, String hashedPassword) {
        ValidationUtil.requireNonEmpty(plainPassword, "Password");
        ValidationUtil.requireNonEmpty(hashedPassword, "Hashed password");

        if (hashedPassword.startsWith("$2")) {
            return verifyWithBcrypt(plainPassword, hashedPassword);
        }

        if (hashedPassword.startsWith(PBKDF2_PREFIX + "$")) {
            return verifyWithPbkdf2(plainPassword, hashedPassword);
        }

        return plainPassword.equals(hashedPassword);
    }

    private static boolean isBcryptAvailable() {
        try {
            Class.forName("org.mindrot.jbcrypt.BCrypt");
            return true;
        } catch (ClassNotFoundException exception) {
            return false;
        }
    }

    private static String hashWithBcrypt(String plainPassword) {
        try {
            Class<?> bcryptClass = Class.forName("org.mindrot.jbcrypt.BCrypt");
            Method gensalt = bcryptClass.getMethod("gensalt");
            Method hashpw = bcryptClass.getMethod("hashpw", String.class, String.class);
            String salt = (String) gensalt.invoke(null);
            return (String) hashpw.invoke(null, plainPassword, salt);
        } catch (ClassNotFoundException exception) {
            return hashWithPbkdf2(plainPassword);
        } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException exception) {
            throw new IllegalStateException("Unable to hash password using BCrypt.", exception);
        }
    }

    private static boolean verifyWithBcrypt(String plainPassword, String hashedPassword) {
        try {
            Class<?> bcryptClass = Class.forName("org.mindrot.jbcrypt.BCrypt");
            Method checkpw = bcryptClass.getMethod("checkpw", String.class, String.class);
            return (boolean) checkpw.invoke(null, plainPassword, hashedPassword);
        } catch (ClassNotFoundException exception) {
            return false;
        } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException exception) {
            throw new IllegalStateException("Unable to verify password using BCrypt.", exception);
        }
    }

    private static String hashWithPbkdf2(String plainPassword) {
        byte[] salt = new byte[SALT_BYTES];
        new SecureRandom().nextBytes(salt);
        byte[] hash = pbkdf2(plainPassword.toCharArray(), salt, PBKDF2_ITERATIONS, PBKDF2_KEY_LENGTH);
        return String.format(
            "%s$%d$%s$%s",
            PBKDF2_PREFIX,
            PBKDF2_ITERATIONS,
            Base64.getEncoder().encodeToString(salt),
            Base64.getEncoder().encodeToString(hash)
        );
    }

    private static boolean verifyWithPbkdf2(String plainPassword, String storedHash) {
        String[] parts = storedHash.split("\\$");
        if (parts.length != 4) {
            return false;
        }

        int iterations = Integer.parseInt(parts[1]);
        byte[] salt = Base64.getDecoder().decode(parts[2].getBytes(StandardCharsets.UTF_8));
        byte[] expectedHash = Base64.getDecoder().decode(parts[3].getBytes(StandardCharsets.UTF_8));
        byte[] actualHash = pbkdf2(plainPassword.toCharArray(), salt, iterations, expectedHash.length * 8);
        return slowEquals(expectedHash, actualHash);
    }

    private static byte[] pbkdf2(char[] password, byte[] salt, int iterations, int keyLength) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password, salt, iterations, keyLength);
            SecretKeyFactory secretKeyFactory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            return secretKeyFactory.generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException exception) {
            throw new IllegalStateException("Unable to hash password using PBKDF2.", exception);
        }
    }

    private static boolean slowEquals(byte[] first, byte[] second) {
        if (first.length != second.length) {
            return false;
        }

        int diff = 0;
        for (int index = 0; index < first.length; index++) {
            diff |= first[index] ^ second[index];
        }
        return diff == 0;
    }
}
