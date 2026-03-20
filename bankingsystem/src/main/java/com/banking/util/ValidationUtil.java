package com.banking.util;

import java.util.regex.Pattern;

public final class ValidationUtil {

    private static final Pattern EMAIL_PATTERN =
        Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\d{10}$");

    private ValidationUtil() {
    }

    public static void requireNonEmpty(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty.");
        }
    }

    public static void validatePositiveAmount(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be greater than 0.");
        }
    }

    public static void validateSufficientBalance(double amount, double currentBalance) {
        if (amount > currentBalance) {
            throw new IllegalArgumentException("Withdrawal cannot exceed current balance.");
        }
    }

    public static void validatePhone(String phone) {
        requireNonEmpty(phone, "Phone");
        if (!PHONE_PATTERN.matcher(phone).matches()) {
            throw new IllegalArgumentException("Phone must be numeric and exactly 10 digits.");
        }
    }

    public static void validateEmail(String email) {
        requireNonEmpty(email, "Email");
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            throw new IllegalArgumentException("Enter a valid email address.");
        }
    }

    public static double parseAmount(String amountText) {
        requireNonEmpty(amountText, "Amount");
        try {
            double amount = Double.parseDouble(amountText);
            validatePositiveAmount(amount);
            return amount;
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Amount must be a valid number.", exception);
        }
    }
}
