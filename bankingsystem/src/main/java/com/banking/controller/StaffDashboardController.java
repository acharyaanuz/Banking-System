package com.banking.controller;

import com.banking.dao.CustomerDAO;
import com.banking.dao.TransactionDAO;
import com.banking.model.Account;
import com.banking.model.Customer;
import com.banking.model.Transaction;
import com.banking.util.AlertUtil;
import com.banking.util.SceneManager;
import com.banking.util.SessionManager;
import com.banking.util.ValidationUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class StaffDashboardController {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @FXML private Label welcomeLabel;
    @FXML private TextField firstNameField;
    @FXML private TextField lastNameField;
    @FXML private TextField phoneField;
    @FXML private TextField emailField;
    @FXML private TextArea addressArea;
    @FXML private DatePicker dobPicker;
    @FXML private ComboBox<Account.AccountType> accountTypeComboBox;
    @FXML private TextField searchField;
    @FXML private TableView<Customer> customerTable;
    @FXML private TableColumn<Customer, Integer> customerIdColumn;
    @FXML private TableColumn<Customer, String> customerNameColumn;
    @FXML private TableColumn<Customer, String> customerEmailColumn;
    @FXML private TableColumn<Customer, String> customerPhoneColumn;
    @FXML private TableColumn<Customer, String> customerAccountColumn;
    @FXML private DatePicker transactionFromDatePicker;
    @FXML private DatePicker transactionToDatePicker;
    @FXML private ComboBox<String> transactionTypeComboBox;
    @FXML private TableView<Transaction> transactionTable;
    @FXML private TableColumn<Transaction, Integer> transactionIdColumn;
    @FXML private TableColumn<Transaction, String> transactionAccountColumn;
    @FXML private TableColumn<Transaction, Transaction.TransactionType> transactionTypeColumn;
    @FXML private TableColumn<Transaction, Double> transactionAmountColumn;
    @FXML private TableColumn<Transaction, String> transactionDescriptionColumn;
    @FXML private TableColumn<Transaction, Transaction.TransactionStatus> transactionStatusColumn;
    @FXML private TableColumn<Transaction, LocalDateTime> transactionDateColumn;
    @FXML private Label totalDepositsLabel;
    @FXML private Label totalWithdrawalsLabel;
    @FXML private Label totalTransfersLabel;

    private final CustomerDAO customerDAO = new CustomerDAO();
    private final TransactionDAO transactionDAO = new TransactionDAO();
    private final ObservableList<Customer> customerList = FXCollections.observableArrayList();
    private final ObservableList<Transaction> transactionList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        welcomeLabel.setText("Staff Dashboard - " + SessionManager.getCurrentUser().getDisplayName());
        accountTypeComboBox.setItems(FXCollections.observableArrayList(Account.AccountType.values()));
        accountTypeComboBox.setValue(Account.AccountType.SAVINGS);
        transactionTypeComboBox.setItems(FXCollections.observableArrayList("ALL", "DEPOSIT", "WITHDRAWAL", "TRANSFER"));
        transactionTypeComboBox.setValue("ALL");

        customerIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        customerNameColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getFullName()));
        customerEmailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        customerPhoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));
        customerAccountColumn.setCellValueFactory(new PropertyValueFactory<>("primaryAccountNumber"));
        customerTable.setItems(customerList);
        customerTable.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> populateCustomerForm(newValue));

        transactionIdColumn.setCellValueFactory(new PropertyValueFactory<>("transactionId"));
        transactionAccountColumn.setCellValueFactory(new PropertyValueFactory<>("accountNumber"));
        transactionTypeColumn.setCellValueFactory(new PropertyValueFactory<>("transactionType"));
        transactionAmountColumn.setCellValueFactory(new PropertyValueFactory<>("amount"));
        transactionDescriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
        transactionStatusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        transactionDateColumn.setCellValueFactory(new PropertyValueFactory<>("transactionDate"));
        transactionDateColumn.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(LocalDateTime item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : DATE_TIME_FORMATTER.format(item));
            }
        });
        transactionTable.setItems(transactionList);

        refreshCustomers();
        refreshTransactions();
        refreshReports();
    }

    @FXML
    private void handleCreateCustomer() {
        try {
            Customer customer = buildCustomerFromForm(0);
            String accountNumber = customerDAO.createCustomer(customer, accountTypeComboBox.getValue());
            AlertUtil.showInfo("Create Customer", "Customer created successfully. Account Number: " + accountNumber);
            clearCustomerForm();
            refreshCustomers();
        } catch (IllegalArgumentException | SQLException exception) {
            AlertUtil.showError("Create Customer", exception.getMessage());
        }
    }

    @FXML
    private void handleSearchCustomer() {
        refreshCustomers();
    }

    @FXML
    private void handleUpdateCustomer() {
        Customer selectedCustomer = customerTable.getSelectionModel().getSelectedItem();
        if (selectedCustomer == null) {
            AlertUtil.showWarning("Update Customer", "Select a customer to update.");
            return;
        }

        try {
            Customer updatedCustomer = buildCustomerFromForm(selectedCustomer.getId());
            updatedCustomer.setPrimaryAccountNumber(selectedCustomer.getPrimaryAccountNumber());
            customerDAO.updateCustomer(updatedCustomer);
            AlertUtil.showInfo("Update Customer", "Customer updated successfully.");
            refreshCustomers();
        } catch (IllegalArgumentException | SQLException exception) {
            AlertUtil.showError("Update Customer", exception.getMessage());
        }
    }

    @FXML
    private void handleApplyTransactionFilter() {
        refreshTransactions();
    }

    @FXML
    private void handleGenerateReports() {
        refreshReports();
    }

    @FXML
    private void handleLogout() {
        SessionManager.clear();
        SceneManager.switchScene("fxml/Login.fxml");
    }

    private void refreshCustomers() {
        try {
            customerList.setAll(customerDAO.searchCustomers(searchField.getText()));
        } catch (SQLException exception) {
            AlertUtil.showError("Customer Search", exception.getMessage());
        }
    }

    private void refreshTransactions() {
        try {
            transactionList.setAll(
                transactionDAO.getAllTransactions(
                    transactionFromDatePicker.getValue(),
                    transactionToDatePicker.getValue(),
                    transactionTypeComboBox.getValue()
                )
            );
        } catch (SQLException exception) {
            AlertUtil.showError("Transactions", exception.getMessage());
        }
    }

    private void refreshReports() {
        try {
            TransactionDAO.TransactionSummary summary =
                transactionDAO.getSummary(transactionFromDatePicker.getValue(), transactionToDatePicker.getValue());
            totalDepositsLabel.setText(String.format("$%,.2f", summary.getTotalDeposits()));
            totalWithdrawalsLabel.setText(String.format("$%,.2f", summary.getTotalWithdrawals()));
            totalTransfersLabel.setText(String.format("$%,.2f", summary.getTotalTransfers()));
        } catch (SQLException exception) {
            AlertUtil.showError("Reports", exception.getMessage());
        }
    }

    private Customer buildCustomerFromForm(int customerId) {
        ValidationUtil.requireNonEmpty(firstNameField.getText(), "First name");
        ValidationUtil.requireNonEmpty(lastNameField.getText(), "Last name");
        ValidationUtil.requireNonEmpty(addressArea.getText(), "Address");
        ValidationUtil.validatePhone(phoneField.getText());
        ValidationUtil.validateEmail(emailField.getText());
        if (dobPicker.getValue() == null) {
            throw new IllegalArgumentException("Date of birth is required.");
        }

        return new Customer(
            customerId,
            firstNameField.getText().trim(),
            lastNameField.getText().trim(),
            addressArea.getText().trim(),
            phoneField.getText().trim(),
            emailField.getText().trim(),
            dobPicker.getValue()
        );
    }

    private void populateCustomerForm(Customer customer) {
        if (customer == null) {
            return;
        }
        firstNameField.setText(customer.getFirstName());
        lastNameField.setText(customer.getLastName());
        phoneField.setText(customer.getPhone());
        emailField.setText(customer.getEmail());
        addressArea.setText(customer.getAddress());
        dobPicker.setValue(customer.getDateOfBirth());
    }

    private void clearCustomerForm() {
        firstNameField.clear();
        lastNameField.clear();
        phoneField.clear();
        emailField.clear();
        addressArea.clear();
        dobPicker.setValue(null);
        accountTypeComboBox.setValue(Account.AccountType.SAVINGS);
    }
}
