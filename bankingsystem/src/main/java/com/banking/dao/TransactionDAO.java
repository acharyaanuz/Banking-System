package com.banking.dao;

import com.banking.config.DatabaseConfig;
import com.banking.model.Transaction;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TransactionDAO {

    public List<Transaction> getTransactionsByAccount(String accountNumber, LocalDate startDate, LocalDate endDate, String transactionType)
        throws SQLException {
        return getTransactions(accountNumber, startDate, endDate, transactionType);
    }

    public List<Transaction> getAllTransactions(LocalDate startDate, LocalDate endDate, String transactionType) throws SQLException {
        return getTransactions(null, startDate, endDate, transactionType);
    }

    public TransactionSummary getSummary(LocalDate startDate, LocalDate endDate) throws SQLException {
        StringBuilder sql = new StringBuilder(
            "SELECT " +
            "COALESCE(SUM(CASE WHEN transaction_type = 'DEPOSIT' AND status = 'SUCCESS' THEN amount ELSE 0 END), 0) AS total_deposit, " +
            "COALESCE(SUM(CASE WHEN transaction_type = 'WITHDRAWAL' AND status = 'SUCCESS' THEN amount ELSE 0 END), 0) AS total_withdrawal, " +
            "COALESCE(SUM(CASE WHEN transaction_type = 'TRANSFER' AND status = 'SUCCESS' THEN amount ELSE 0 END), 0) AS total_transfer " +
            "FROM `transaction` WHERE 1 = 1"
        );
        List<Object> parameters = new ArrayList<>();
        appendDateFilters(sql, parameters, startDate, endDate);

        Connection connection = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            bindParameters(statement, parameters);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return new TransactionSummary(
                        resultSet.getDouble("total_deposit"),
                        resultSet.getDouble("total_withdrawal"),
                        resultSet.getDouble("total_transfer")
                    );
                }
            }
        }
        return new TransactionSummary(0.0, 0.0, 0.0);
    }

    public void recordTransaction(Connection connection, Transaction transaction) throws SQLException {
        String sql =
            "INSERT INTO `transaction` (account_number, transaction_type, amount, description, status, transaction_date) VALUES (?, ?, ?, ?, ?, CURRENT_TIMESTAMP)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, transaction.getAccountNumber());
            statement.setString(2, transaction.getTransactionType().name());
            statement.setDouble(3, transaction.getAmount());
            statement.setString(4, transaction.getDescription());
            statement.setString(5, transaction.getStatus().name());
            statement.executeUpdate();
        }
    }

    private List<Transaction> getTransactions(String accountNumber, LocalDate startDate, LocalDate endDate, String transactionType)
        throws SQLException {
        StringBuilder sql = new StringBuilder(
            "SELECT transaction_id, account_number, transaction_type, amount, description, status, transaction_date FROM `transaction` WHERE 1 = 1"
        );
        List<Object> parameters = new ArrayList<>();

        if (accountNumber != null && !accountNumber.isBlank()) {
            sql.append(" AND account_number = ?");
            parameters.add(accountNumber);
        }

        appendDateFilters(sql, parameters, startDate, endDate);

        if (transactionType != null && !transactionType.isBlank() && !"ALL".equalsIgnoreCase(transactionType)) {
            sql.append(" AND transaction_type = ?");
            parameters.add(transactionType.toUpperCase());
        }

        sql.append(" ORDER BY transaction_date DESC");
        List<Transaction> transactions = new ArrayList<>();
        Connection connection = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            bindParameters(statement, parameters);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    transactions.add(
                        new Transaction(
                            resultSet.getInt("transaction_id"),
                            resultSet.getString("account_number"),
                            Transaction.TransactionType.valueOf(resultSet.getString("transaction_type")),
                            resultSet.getDouble("amount"),
                            resultSet.getString("description"),
                            Transaction.TransactionStatus.valueOf(resultSet.getString("status")),
                            resultSet.getTimestamp("transaction_date").toLocalDateTime()
                        )
                    );
                }
            }
        }
        return transactions;
    }

    private void appendDateFilters(StringBuilder sql, List<Object> parameters, LocalDate startDate, LocalDate endDate) {
        if (startDate != null) {
            sql.append(" AND transaction_date >= ?");
            parameters.add(Timestamp.valueOf(startDate.atStartOfDay()));
        }
        if (endDate != null) {
            sql.append(" AND transaction_date < ?");
            parameters.add(Timestamp.valueOf(endDate.plusDays(1).atStartOfDay()));
        }
    }

    private void bindParameters(PreparedStatement statement, List<Object> parameters) throws SQLException {
        for (int index = 0; index < parameters.size(); index++) {
            Object value = parameters.get(index);
            if (value instanceof Timestamp timestamp) {
                statement.setTimestamp(index + 1, timestamp);
            } else {
                statement.setObject(index + 1, value);
            }
        }
    }

    public static class TransactionSummary {

        private final double totalDeposits;
        private final double totalWithdrawals;
        private final double totalTransfers;

        public TransactionSummary(double totalDeposits, double totalWithdrawals, double totalTransfers) {
            this.totalDeposits = totalDeposits;
            this.totalWithdrawals = totalWithdrawals;
            this.totalTransfers = totalTransfers;
        }

        public double getTotalDeposits() {
            return totalDeposits;
        }

        public double getTotalWithdrawals() {
            return totalWithdrawals;
        }

        public double getTotalTransfers() {
            return totalTransfers;
        }
    }
}
