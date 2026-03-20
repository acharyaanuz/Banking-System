package com.banking.util;

import java.io.IOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public final class SceneManager {

    private static Stage primaryStage;

    private SceneManager() {
    }

    public static void init(Stage stage) {
        primaryStage = stage;
    }

    public static void switchScene(String fxmlPath) {
        if (primaryStage == null) {
            throw new IllegalStateException("Primary stage has not been initialized.");
        }

        try {
            String resolvedPath = resolvePath(fxmlPath);
            FXMLLoader loader = new FXMLLoader(ResourceUtil.getResourceUrl(resolvedPath));
            Parent root = loader.load();
            Scene scene = new Scene(root, 900, 600);
            scene.getStylesheets().add(ResourceUtil.getExternalForm("com/banking/css/style.css"));
            primaryStage.setScene(scene);
            primaryStage.setWidth(900);
            primaryStage.setHeight(600);
            primaryStage.centerOnScreen();
            primaryStage.show();
        } catch (IOException exception) {
            throw new IllegalStateException(
                "Unable to switch scene to " + fxmlPath + ". " + extractMeaningfulMessage(exception),
                exception
            );
        }
    }

    private static String resolvePath(String fxmlPath) {
        String normalized = fxmlPath.startsWith("/") ? fxmlPath.substring(1) : fxmlPath;
        return normalized.startsWith("com/banking/") ? normalized : "com/banking/" + normalized;
    }

    private static String extractMeaningfulMessage(Throwable throwable) {
        Throwable current = throwable;
        while (current.getCause() != null) {
            current = current.getCause();
        }
        String message = current.getMessage();
        return message == null || message.isBlank() ? "Scene load failed." : message;
    }
}
