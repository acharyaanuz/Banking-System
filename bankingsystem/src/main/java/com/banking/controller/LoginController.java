package com.banking.controller;

import com.banking.model.Customer;
import com.banking.model.User;
import com.banking.dao.UserDAO;
import com.banking.util.AlertUtil;
import com.banking.util.SceneManager;
import com.banking.util.SessionManager;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import java.sql.SQLException;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private ComboBox<String> roleComboBox;
    @FXML private Label errorLabel;

    private final UserDAO userDAO = new UserDAO();

    @FXML
    public void initialize() {
        roleComboBox.setItems(FXCollections.observableArrayList("Customer", "Staff", "Admin"));
        roleComboBox.setValue("Customer");
        errorLabel.setText("");
    }

    @FXML
    private void handleLogin() {
        String username = usernameField.getText();
        String password = passwordField.getText();
        String selectedRole = roleComboBox.getValue();

        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            errorLabel.setText("Username and password are required.");
            return;
        }

        try {
            User user = userDAO.authenticate(username.trim(), password.trim(), selectedRole);
            if (user == null) {
                errorLabel.setText("Invalid credentials. Please try again.");
                return;
            }

            SessionManager.clear();
            SessionManager.setCurrentUser(user);
            SessionManager.setCurrentRole(selectedRole.toUpperCase());
            if (user instanceof Customer customer) {
                SessionManager.setCurrentCustomerId(customer.getId());
                SessionManager.setCurrentAccountNumber(customer.getPrimaryAccountNumber());
                SceneManager.switchScene("fxml/CustomerDashboard.fxml");
            } else if ("Staff".equals(selectedRole)) {
                SceneManager.switchScene("fxml/StaffDashboard.fxml");
            } else {
                SceneManager.switchScene("fxml/AdminDashboard.fxml");
            }
        } catch (SQLException | IllegalStateException exception) {
            errorLabel.setText("Login failed. Check your setup and credentials.");
            AlertUtil.showError("Login Error", exception.getMessage());
        }
    }
}
