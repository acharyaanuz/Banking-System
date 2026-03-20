package com.banking.controller;

import com.banking.dao.CustomerDAO;
import com.banking.model.Account;
import com.banking.model.Customer;
import com.banking.util.AlertUtil;
import com.banking.util.ResourceUtil;
import com.banking.util.SceneManager;
import com.banking.util.SessionManager;
import com.banking.util.ValidationUtil;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import java.io.IOException;
import java.sql.SQLException;

public class CustomerDashboardController {

    @FXML private Label welcomeLabel;
    @FXML private Label accountNumberLabel;
    @FXML private Label balanceLabel;
    @FXML private TextField amountField;
    @FXML private TextField transferTargetField;
    @FXML private TextField transferAmountField;
    @FXML private TextField phoneField;
    @FXML private TextField emailField;
    @FXML private TextArea addressArea;

    private final CustomerDAO customerDAO = new CustomerDAO();
    private final AccountController accountController = new AccountController();
    private Customer currentCustomer;
    private Account currentAccount;

    @FXML
    public void initialize() {
        Platform.runLater(this::loadDashboardData);
    }

    @FXML
    private void handleDeposit() {
        try {
            double amount = ValidationUtil.parseAmount(amountField.getText());
            if (accountController.deposit(currentAccount, amount)) {
                refreshAccountState();
                amountField.clear();
                TransactionController.notifyTransactionsChanged(currentAccount.getAccountNumber());
                AlertUtil.showInfo("Deposit", "Deposit completed successfully.");
            } else {
                AlertUtil.showWarning("Deposit", "Deposit could not be completed.");
            }
        } catch (IllegalArgumentException | SQLException exception) {
            AlertUtil.showError("Deposit Error", exception.getMessage());
        }
    }

    @FXML
    private void handleWithdraw() {
        try {
            double amount = ValidationUtil.parseAmount(amountField.getText());
            if (accountController.withdraw(currentAccount, amount)) {
                refreshAccountState();
                amountField.clear();
                TransactionController.notifyTransactionsChanged(currentAccount.getAccountNumber());
                AlertUtil.showInfo("Withdrawal", "Withdrawal completed successfully.");
            } else {
                AlertUtil.showWarning("Withdrawal", "Withdrawal could not be completed.");
            }
        } catch (IllegalArgumentException | SQLException exception) {
            AlertUtil.showError("Withdrawal Error", exception.getMessage());
        }
    }

    @FXML
    private void handleTransfer() {
        try {
            String targetAccount = transferTargetField.getText();
            ValidationUtil.requireNonEmpty(targetAccount, "Target account number");
            double amount = ValidationUtil.parseAmount(transferAmountField.getText());
            if (currentAccount.getAccountNumber().equalsIgnoreCase(targetAccount.trim())) {
                throw new IllegalArgumentException("Target account must be different from your account.");
            }

            if (accountController.transfer(currentAccount, targetAccount.trim(), amount)) {
                refreshAccountState();
                transferTargetField.clear();
                transferAmountField.clear();
                TransactionController.notifyTransactionsChanged(currentAccount.getAccountNumber());
                TransactionController.notifyTransactionsChanged(targetAccount.trim());
                AlertUtil.showInfo("Transfer", "Transfer completed successfully.");
            } else {
                AlertUtil.showWarning("Transfer", "Transfer could not be completed.");
            }
        } catch (IllegalArgumentException | SQLException exception) {
            AlertUtil.showError("Transfer Error", exception.getMessage());
        }
    }

    @FXML
    private void handleViewTransactionHistory() {
        if (currentAccount == null) {
            AlertUtil.showWarning("Transaction History", "No account is available for this customer.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(ResourceUtil.getResourceUrl("com/banking/fxml/TransactionHistory.fxml"));
            Parent root = loader.load();
            TransactionController controller = loader.getController();
            controller.loadAccountTransactions(currentAccount.getAccountNumber());

            Scene scene = new Scene(root, 780, 500);
            scene.getStylesheets().add(ResourceUtil.getExternalForm("com/banking/css/style.css"));
            Stage stage = new Stage();
            stage.setTitle("Transaction History");
            stage.setScene(scene);
            stage.setResizable(false);
            stage.show();
        } catch (IOException exception) {
            AlertUtil.showError("Transaction History", exception.getMessage());
        }
    }

    @FXML
    private void handleUpdateProfile() {
        try {
            ValidationUtil.validatePhone(phoneField.getText());
            ValidationUtil.validateEmail(emailField.getText());
            ValidationUtil.requireNonEmpty(addressArea.getText(), "Address");

            currentCustomer.setPhone(phoneField.getText().trim());
            currentCustomer.setEmail(emailField.getText().trim());
            currentCustomer.setAddress(addressArea.getText().trim());
            customerDAO.updateCustomer(currentCustomer);
            AlertUtil.showInfo("Profile", "Profile updated successfully.");
        } catch (IllegalArgumentException | SQLException exception) {
            AlertUtil.showError("Profile Update", exception.getMessage());
        }
    }

    @FXML
    private void handleLogout() {
        SessionManager.clear();
        SceneManager.switchScene("fxml/Login.fxml");
    }

    private void loadDashboardData() {
        try {
            Integer customerId = SessionManager.getCurrentCustomerId();
            if (customerId == null) {
                AlertUtil.showWarning("Session", "No customer session found. Please log in again.");
                handleLogout();
                return;
            }

            currentCustomer = customerDAO.getCustomerById(customerId);
            currentAccount = accountController.loadCustomerAccount(customerId);
            if (currentCustomer == null || currentAccount == null) {
                AlertUtil.showError("Dashboard", "Unable to load customer profile or account.");
                return;
            }

            SessionManager.setCurrentAccountNumber(currentAccount.getAccountNumber());
            welcomeLabel.setText("Welcome, " + currentCustomer.getFullName());
            accountNumberLabel.setText(currentAccount.getAccountNumber() + " | " + currentAccount.getAccountType());
            balanceLabel.textProperty().unbind();
            balanceLabel.textProperty().bind(
                Bindings.createStringBinding(
                    () -> String.format("$%,.2f", currentAccount.getBalance()),
                    currentAccount.balanceProperty()
                )
            );
            phoneField.setText(currentCustomer.getPhone());
            emailField.setText(currentCustomer.getEmail());
            addressArea.setText(currentCustomer.getAddress());
        } catch (SQLException exception) {
            AlertUtil.showError("Dashboard", exception.getMessage());
        }
    }

    private void refreshAccountState() throws SQLException {
        Account refreshedAccount = accountController.refreshAccount(currentAccount.getAccountNumber());
        if (refreshedAccount != null) {
            currentAccount.setBalance(refreshedAccount.getBalance());
            currentAccount.setStatus(refreshedAccount.getStatus());
            currentAccount.setInterestRate(refreshedAccount.getInterestRate());
            currentAccount.setCreatedDate(refreshedAccount.getCreatedDate());
        }
    }
}
