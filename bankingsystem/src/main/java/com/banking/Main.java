package com.banking;

import com.banking.util.SceneManager;
import javafx.application.Application;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        SceneManager.init(primaryStage);
        primaryStage.setTitle("Banking Management System");
        primaryStage.setResizable(false);
        SceneManager.switchScene("fxml/Login.fxml");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
