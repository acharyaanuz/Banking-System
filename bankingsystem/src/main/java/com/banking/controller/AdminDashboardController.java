package com.banking.controller;

import com.banking.config.DatabaseConfig;
import com.banking.dao.AccountDAO;
import com.banking.dao.CustomerDAO;
import com.banking.dao.StaffDAO;
import com.banking.dao.TransactionDAO;
import com.banking.model.Staff;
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
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class AdminDashboardController {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @FXML private Label welcomeLabel;
    @FXML private TextField staffNameField;
    @FXML private TextField staffDepartmentField;
    @FXML private TextField staffRoleField;
    @FXML private TextField staffUsernameField;
    @FXML private TextField staffPasswordField;
    @FXML private DatePicker staffOpenDatePicker;
    @FXML private TableView<Staff> staffTable;
    @FXML private TableColumn<Staff, Integer> staffIdColumn;
    @FXML private TableColumn<Staff, String> staffNameColumn;
    @FXML private TableColumn<Staff, String> staffDepartmentColumn;
    @FXML private TableColumn<Staff, String> staffRoleColumn;
    @FXML private TableColumn<Staff, String> staffUsernameColumn;
    @FXML private TableColumn<Staff, String> staffOpenDateColumn;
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
    @FXML private Label customerCountLabel;
    @FXML private Label accountCountLabel;
    @FXML private Label staffCountLabel;
    @FXML private Label totalBalanceLabel;
    @FXML private Label depositsLabel;
    @FXML private Label withdrawalsLabel;
    @FXML private Label transfersLabel;

    private final StaffDAO staffDAO = new StaffDAO();
    private final TransactionDAO transactionDAO = new TransactionDAO();
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final AccountDAO accountDAO = new AccountDAO();
    private final ObservableList<Staff> staffList = FXCollections.observableArrayList();
    private final ObservableList<Transaction> transactionList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        welcomeLabel.setText("Admin Dashboard - " + SessionManager.getCurrentUser().getDisplayName());
        transactionTypeComboBox.setItems(FXCollections.observableArrayList("ALL", "DEPOSIT", "WITHDRAWAL", "TRANSFER"));
        transactionTypeComboBox.setValue("ALL");

        staffIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        staffNameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        staffDepartmentColumn.setCellValueFactory(new PropertyValueFactory<>("department"));
        staffRoleColumn.setCellValueFactory(new PropertyValueFactory<>("role"));
        staffUsernameColumn.setCellValueFactory(new PropertyValueFactory<>("username"));
        staffOpenDateColumn.setCellValueFactory(cellData ->
            new SimpleStringProperty(cellData.getValue().getOpenDate() == null ? "" : cellData.getValue().getOpenDate().toString())
        );
        staffTable.setItems(staffList);
        staffTable.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> populateStaffForm(newValue));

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

        refreshStaff();
        refreshTransactions();
        refreshSystemReports();
    }

    @FXML
    private void handleAddStaff() {
        try {
            Staff staff = buildStaffFromForm(0, true);
            staffDAO.addStaff(staff);
            AlertUtil.showInfo("Staff", "Staff member added successfully.");
            clearStaffForm();
            refreshStaff();
            refreshSystemReports();
        } catch (IllegalArgumentException | SQLException exception) {
            AlertUtil.showError("Add Staff", exception.getMessage());
        }
    }

    @FXML
    private void handleUpdateStaff() {
        Staff selectedStaff = staffTable.getSelectionModel().getSelectedItem();
        if (selectedStaff == null) {
            AlertUtil.showWarning("Update Staff", "Select a staff member to update.");
            return;
        }

        try {
            boolean updatePassword = !staffPasswordField.getText().isBlank();
            Staff staff = buildStaffFromForm(selectedStaff.getId(), updatePassword);
            staffDAO.updateStaff(staff, updatePassword);
            AlertUtil.showInfo("Staff", "Staff member updated successfully.");
            refreshStaff();
        } catch (IllegalArgumentException | SQLException exception) {
            AlertUtil.showError("Update Staff", exception.getMessage());
        }
    }

    @FXML
    private void handleDeleteStaff() {
        Staff selectedStaff = staffTable.getSelectionModel().getSelectedItem();
        if (selectedStaff == null) {
            AlertUtil.showWarning("Delete Staff", "Select a staff member to delete.");
            return;
        }

        try {
            if (AlertUtil.showConfirmation("Delete Staff", "Delete selected staff member?")) {
                staffDAO.deleteStaff(selectedStaff.getId());
                clearStaffForm();
                refreshStaff();
                refreshSystemReports();
                AlertUtil.showInfo("Staff", "Staff member deleted successfully.");
            }
        } catch (SQLException exception) {
            AlertUtil.showError("Delete Staff", exception.getMessage());
        }
    }

    @FXML
    private void handleAssignPermissions() {
        Staff selectedStaff = staffTable.getSelectionModel().getSelectedItem();
        if (selectedStaff == null) {
            AlertUtil.showWarning("Permissions", "Select a staff member first.");
            return;
        }

        try {
            ValidationUtil.requireNonEmpty(staffRoleField.getText(), "Role");
            staffDAO.updateRole(selectedStaff.getId(), staffRoleField.getText().trim());
            refreshStaff();
            AlertUtil.showInfo("Permissions", "Staff role updated successfully.");
        } catch (IllegalArgumentException | SQLException exception) {
            AlertUtil.showError("Permissions", exception.getMessage());
        }
    }

    @FXML
    private void handleApplyTransactionFilter() {
        refreshTransactions();
    }

    @FXML
    private void handleRefreshReports() {
        refreshSystemReports();
    }

    @FXML
    private void handleBackupDatabase() {
        try {
            DatabaseConfig databaseConfig = DatabaseConfig.getInstance();
            Path backupDirectory = Paths.get(databaseConfig.getProperty("backup.directory", "backups"));
            Files.createDirectories(backupDirectory);
            String fileName = "banking_system_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".sql";
            Path backupFile = backupDirectory.resolve(fileName);

            List<String> command = new ArrayList<>();
            command.add(databaseConfig.getProperty("mysqldump.path", "mysqldump"));
            command.add("--host=" + databaseConfig.getProperty("db.host", "localhost"));
            command.add("--port=" + databaseConfig.getProperty("db.port", "3306"));
            command.add("--user=" + databaseConfig.getProperty("db.username"));
            command.add("--result-file=" + backupFile.toAbsolutePath());
            command.add(databaseConfig.getProperty("db.name", "banking_system"));

            ProcessBuilder processBuilder = new ProcessBuilder(command);
            processBuilder.redirectErrorStream(true);
            processBuilder.environment().put("MYSQL_PWD", databaseConfig.getProperty("db.password", ""));
            Process process = processBuilder.start();
            int exitCode = process.waitFor();
            String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);

            if (exitCode == 0) {
                AlertUtil.showInfo("Backup", "Backup created at: " + backupFile.toAbsolutePath());
            } else {
                AlertUtil.showError("Backup", output.isBlank() ? "Database backup failed." : output);
            }
        } catch (IOException | InterruptedException exception) {
            if (exception instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            AlertUtil.showError("Backup", exception.getMessage());
        }
    }

    @FXML
    private void handleLogout() {
        SessionManager.clear();
        SceneManager.switchScene("fxml/Login.fxml");
    }

    private void refreshStaff() {
        try {
            staffList.setAll(staffDAO.getAllStaff());
        } catch (SQLException exception) {
            AlertUtil.showError("Staff", exception.getMessage());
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

    private void refreshSystemReports() {
        try {
            TransactionDAO.TransactionSummary summary =
                transactionDAO.getSummary(transactionFromDatePicker.getValue(), transactionToDatePicker.getValue());
            customerCountLabel.setText(String.valueOf(customerDAO.countCustomers()));
            accountCountLabel.setText(String.valueOf(accountDAO.countAccounts()));
            staffCountLabel.setText(String.valueOf(staffDAO.countStaff()));
            totalBalanceLabel.setText(String.format("$%,.2f", accountDAO.getTotalBalance()));
            depositsLabel.setText(String.format("$%,.2f", summary.getTotalDeposits()));
            withdrawalsLabel.setText(String.format("$%,.2f", summary.getTotalWithdrawals()));
            transfersLabel.setText(String.format("$%,.2f", summary.getTotalTransfers()));
        } catch (SQLException exception) {
            AlertUtil.showError("Reports", exception.getMessage());
        }
    }

    private Staff buildStaffFromForm(int staffId, boolean passwordRequired) {
        ValidationUtil.requireNonEmpty(staffNameField.getText(), "Name");
        ValidationUtil.requireNonEmpty(staffDepartmentField.getText(), "Department");
        ValidationUtil.requireNonEmpty(staffRoleField.getText(), "Role");
        ValidationUtil.requireNonEmpty(staffUsernameField.getText(), "Username");
        if (passwordRequired) {
            ValidationUtil.requireNonEmpty(staffPasswordField.getText(), "Password");
        }

        LocalDate openDate = staffOpenDatePicker.getValue() == null ? LocalDate.now() : staffOpenDatePicker.getValue();
        return new Staff(
            staffId,
            staffNameField.getText().trim(),
            staffDepartmentField.getText().trim(),
            staffRoleField.getText().trim(),
            staffUsernameField.getText().trim(),
            staffPasswordField.getText().trim(),
            openDate
        );
    }

    private void populateStaffForm(Staff staff) {
        if (staff == null) {
            return;
        }
        staffNameField.setText(staff.getName());
        staffDepartmentField.setText(staff.getDepartment());
        staffRoleField.setText(staff.getRole());
        staffUsernameField.setText(staff.getUsername());
        staffPasswordField.clear();
        staffOpenDatePicker.setValue(staff.getOpenDate());
    }

    private void clearStaffForm() {
        staffNameField.clear();
        staffDepartmentField.clear();
        staffRoleField.clear();
        staffUsernameField.clear();
        staffPasswordField.clear();
        staffOpenDatePicker.setValue(null);
    }
}
