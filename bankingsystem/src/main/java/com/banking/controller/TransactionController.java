package com.banking.controller;

import com.banking.dao.TransactionDAO;
import com.banking.model.Transaction;
import com.banking.util.AlertUtil;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.CopyOnWriteArrayList;

public class TransactionController {

    private static final CopyOnWriteArrayList<TransactionController> ACTIVE_CONTROLLERS = new CopyOnWriteArrayList<>();
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @FXML private Label headerLabel;
    @FXML private DatePicker fromDatePicker;
    @FXML private DatePicker toDatePicker;
    @FXML private ComboBox<String> typeComboBox;
    @FXML private TableView<Transaction> transactionTable;
    @FXML private TableColumn<Transaction, Integer> idColumn;
    @FXML private TableColumn<Transaction, Transaction.TransactionType> typeColumn;
    @FXML private TableColumn<Transaction, Double> amountColumn;
    @FXML private TableColumn<Transaction, String> descriptionColumn;
    @FXML private TableColumn<Transaction, Transaction.TransactionStatus> statusColumn;
    @FXML private TableColumn<Transaction, LocalDateTime> dateColumn;

    private final ObservableList<Transaction> transactionList = FXCollections.observableArrayList();
    private final TransactionDAO transactionDAO = new TransactionDAO();
    private String accountNumber;

    @FXML
    public void initialize() {
        ACTIVE_CONTROLLERS.add(this);
        typeComboBox.setItems(FXCollections.observableArrayList("ALL", "DEPOSIT", "WITHDRAWAL", "TRANSFER"));
        typeComboBox.setValue("ALL");

        idColumn.setCellValueFactory(new PropertyValueFactory<>("transactionId"));
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("transactionType"));
        amountColumn.setCellValueFactory(new PropertyValueFactory<>("amount"));
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("transactionDate"));
        dateColumn.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(LocalDateTime item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : DATE_TIME_FORMATTER.format(item));
            }
        });

        transactionTable.setItems(transactionList);
    }

    public void loadAccountTransactions(String accountNumber) {
        this.accountNumber = accountNumber;
        headerLabel.setText("Transactions for " + accountNumber);
        refreshTransactions();
    }

    @FXML
    private void handleApplyFilter() {
        refreshTransactions();
    }

    @FXML
    private void handleResetFilter() {
        fromDatePicker.setValue(null);
        toDatePicker.setValue(null);
        typeComboBox.setValue("ALL");
        refreshTransactions();
    }

    public static void notifyTransactionsChanged(String accountNumber) {
        for (TransactionController controller : ACTIVE_CONTROLLERS) {
            if (accountNumber != null && accountNumber.equals(controller.accountNumber)) {
                Platform.runLater(controller::refreshTransactions);
            }
        }
    }

    private void refreshTransactions() {
        if (accountNumber == null || accountNumber.isBlank()) {
            transactionList.clear();
            return;
        }

        try {
            transactionList.setAll(
                transactionDAO.getTransactionsByAccount(
                    accountNumber,
                    fromDatePicker.getValue(),
                    toDatePicker.getValue(),
                    typeComboBox.getValue()
                )
            );
        } catch (SQLException exception) {
            AlertUtil.showError("Transaction History", exception.getMessage());
        }
    }
}
