package com.banking.util;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public final class ResourceUtil {

    private static final Path RESOURCE_ROOT = Paths.get("src", "main", "resources");

    private ResourceUtil() {
    }

    public static URL getResourceUrl(String resourcePath) {
        String normalizedPath = normalize(resourcePath);
        URL classpathResource = Thread.currentThread().getContextClassLoader().getResource(normalizedPath);
        if (classpathResource != null) {
            return classpathResource;
        }

        Path fileSystemPath = RESOURCE_ROOT.resolve(Paths.get(normalizedPath));
        if (Files.exists(fileSystemPath)) {
            try {
                return fileSystemPath.toUri().toURL();
            } catch (MalformedURLException exception) {
                throw new IllegalStateException("Invalid resource path: " + normalizedPath, exception);
            }
        }

        throw new IllegalStateException("Resource not found: " + normalizedPath);
    }

    public static InputStream getResourceAsStream(String resourcePath) throws IOException {
        return getResourceUrl(resourcePath).openStream();
    }

    public static String getExternalForm(String resourcePath) {
        return getResourceUrl(resourcePath).toExternalForm();
    }

    private static String normalize(String resourcePath) {
        return resourcePath.startsWith("/") ? resourcePath.substring(1) : resourcePath;
    }
}
