package com.banking.dao;

import com.banking.config.DatabaseConfig;
import com.banking.model.Account;
import com.banking.model.Transaction;
import com.banking.util.ValidationUtil;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class AccountDAO {

    private final TransactionDAO transactionDAO = new TransactionDAO();

    public Account getAccountByCustomerId(int customerId) throws SQLException {
        String sql =
            "SELECT account_number, customer_id, account_type, balance, interest_rate, status, created_date FROM account WHERE customer_id = ? ORDER BY created_date DESC LIMIT 1";
        Connection connection = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, customerId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapAccount(resultSet);
                }
            }
        }
        return null;
    }

    public Account getAccountByNumber(String accountNumber) throws SQLException {
        String sql =
            "SELECT account_number, customer_id, account_type, balance, interest_rate, status, created_date FROM account WHERE account_number = ?";
        Connection connection = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, accountNumber);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapAccount(resultSet);
                }
            }
        }
        return null;
    }

    public boolean deposit(String accountNumber, double amount, String description) throws SQLException {
        ValidationUtil.validatePositiveAmount(amount);
        Connection connection = DatabaseConfig.getInstance().getConnection();
        String selectSql = "SELECT balance, status FROM account WHERE account_number = ? FOR UPDATE";
        String updateSql = "UPDATE account SET balance = balance + ? WHERE account_number = ?";

        try {
            connection.setAutoCommit(false);
            try (PreparedStatement selectStatement = connection.prepareStatement(selectSql)) {
                selectStatement.setString(1, accountNumber);
                try (ResultSet resultSet = selectStatement.executeQuery()) {
                    if (!resultSet.next() || !Account.AccountStatus.ACTIVE.name().equals(resultSet.getString("status"))) {
                        transactionDAO.recordTransaction(
                            connection,
                            new Transaction(0, accountNumber, Transaction.TransactionType.DEPOSIT, amount, description, Transaction.TransactionStatus.FAILED, LocalDateTime.now())
                        );
                        connection.commit();
                        return false;
                    }
                }
            }

            try (PreparedStatement updateStatement = connection.prepareStatement(updateSql)) {
                updateStatement.setDouble(1, amount);
                updateStatement.setString(2, accountNumber);
                updateStatement.executeUpdate();
            }

            transactionDAO.recordTransaction(
                connection,
                new Transaction(0, accountNumber, Transaction.TransactionType.DEPOSIT, amount, description, Transaction.TransactionStatus.SUCCESS, LocalDateTime.now())
            );
            connection.commit();
            return true;
        } catch (SQLException exception) {
            connection.rollback();
            throw exception;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    public boolean withdraw(String accountNumber, double amount, String description) throws SQLException {
        ValidationUtil.validatePositiveAmount(amount);
        Connection connection = DatabaseConfig.getInstance().getConnection();
        String selectSql = "SELECT balance, status FROM account WHERE account_number = ? FOR UPDATE";
        String updateSql = "UPDATE account SET balance = balance - ? WHERE account_number = ?";

        try {
            connection.setAutoCommit(false);
            double currentBalance;
            try (PreparedStatement selectStatement = connection.prepareStatement(selectSql)) {
                selectStatement.setString(1, accountNumber);
                try (ResultSet resultSet = selectStatement.executeQuery()) {
                    if (!resultSet.next() || !Account.AccountStatus.ACTIVE.name().equals(resultSet.getString("status"))) {
                        transactionDAO.recordTransaction(
                            connection,
                            new Transaction(0, accountNumber, Transaction.TransactionType.WITHDRAWAL, amount, description, Transaction.TransactionStatus.FAILED, LocalDateTime.now())
                        );
                        connection.commit();
                        return false;
                    }
                    currentBalance = resultSet.getDouble("balance");
                }
            }

            if (amount > currentBalance) {
                transactionDAO.recordTransaction(
                    connection,
                    new Transaction(0, accountNumber, Transaction.TransactionType.WITHDRAWAL, amount, description, Transaction.TransactionStatus.FAILED, LocalDateTime.now())
                );
                connection.commit();
                return false;
            }

            try (PreparedStatement updateStatement = connection.prepareStatement(updateSql)) {
                updateStatement.setDouble(1, amount);
                updateStatement.setString(2, accountNumber);
                updateStatement.executeUpdate();
            }

            transactionDAO.recordTransaction(
                connection,
                new Transaction(0, accountNumber, Transaction.TransactionType.WITHDRAWAL, amount, description, Transaction.TransactionStatus.SUCCESS, LocalDateTime.now())
            );
            connection.commit();
            return true;
        } catch (SQLException exception) {
            connection.rollback();
            throw exception;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    public boolean transfer(String sourceAccountNumber, String targetAccountNumber, double amount) throws SQLException {
        ValidationUtil.validatePositiveAmount(amount);
        Connection connection = DatabaseConfig.getInstance().getConnection();
        String selectSql = "SELECT balance, status FROM account WHERE account_number = ? FOR UPDATE";
        String debitSql = "UPDATE account SET balance = balance - ? WHERE account_number = ?";
        String creditSql = "UPDATE account SET balance = balance + ? WHERE account_number = ?";

        try {
            connection.setAutoCommit(false);
            double sourceBalance;
            try (PreparedStatement sourceStatement = connection.prepareStatement(selectSql)) {
                sourceStatement.setString(1, sourceAccountNumber);
                try (ResultSet resultSet = sourceStatement.executeQuery()) {
                    if (!resultSet.next() || !Account.AccountStatus.ACTIVE.name().equals(resultSet.getString("status"))) {
                        transactionDAO.recordTransaction(
                            connection,
                            new Transaction(0, sourceAccountNumber, Transaction.TransactionType.TRANSFER, amount, "Transfer failed", Transaction.TransactionStatus.FAILED, LocalDateTime.now())
                        );
                        connection.commit();
                        return false;
                    }
                    sourceBalance = resultSet.getDouble("balance");
                }
            }

            boolean targetValid;
            try (PreparedStatement targetStatement = connection.prepareStatement(selectSql)) {
                targetStatement.setString(1, targetAccountNumber);
                try (ResultSet resultSet = targetStatement.executeQuery()) {
                    targetValid = resultSet.next() && Account.AccountStatus.ACTIVE.name().equals(resultSet.getString("status"));
                }
            }

            if (!targetValid || amount > sourceBalance) {
                transactionDAO.recordTransaction(
                    connection,
                    new Transaction(
                        0,
                        sourceAccountNumber,
                        Transaction.TransactionType.TRANSFER,
                        amount,
                        "Transfer to " + targetAccountNumber + " failed",
                        Transaction.TransactionStatus.FAILED,
                        LocalDateTime.now()
                    )
                );
                connection.commit();
                return false;
            }

            try (PreparedStatement debitStatement = connection.prepareStatement(debitSql);
                 PreparedStatement creditStatement = connection.prepareStatement(creditSql)) {
                debitStatement.setDouble(1, amount);
                debitStatement.setString(2, sourceAccountNumber);
                debitStatement.executeUpdate();

                creditStatement.setDouble(1, amount);
                creditStatement.setString(2, targetAccountNumber);
                creditStatement.executeUpdate();
            }

            transactionDAO.recordTransaction(
                connection,
                new Transaction(
                    0,
                    sourceAccountNumber,
                    Transaction.TransactionType.TRANSFER,
                    amount,
                    "Transfer to " + targetAccountNumber,
                    Transaction.TransactionStatus.SUCCESS,
                    LocalDateTime.now()
                )
            );
            transactionDAO.recordTransaction(
                connection,
                new Transaction(
                    0,
                    targetAccountNumber,
                    Transaction.TransactionType.TRANSFER,
                    amount,
                    "Transfer from " + sourceAccountNumber,
                    Transaction.TransactionStatus.SUCCESS,
                    LocalDateTime.now()
                )
            );
            connection.commit();
            return true;
        } catch (SQLException exception) {
            connection.rollback();
            throw exception;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    public long countAccounts() throws SQLException {
        String sql = "SELECT COUNT(*) FROM account";
        Connection connection = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql); ResultSet resultSet = statement.executeQuery()) {
            return resultSet.next() ? resultSet.getLong(1) : 0L;
        }
    }

    public double getTotalBalance() throws SQLException {
        String sql = "SELECT COALESCE(SUM(balance), 0) FROM account";
        Connection connection = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql); ResultSet resultSet = statement.executeQuery()) {
            return resultSet.next() ? resultSet.getDouble(1) : 0.0;
        }
    }

    private Account mapAccount(ResultSet resultSet) throws SQLException {
        Date createdDate = resultSet.getDate("created_date");
        return new Account(
            resultSet.getString("account_number"),
            resultSet.getInt("customer_id"),
            Account.AccountType.valueOf(resultSet.getString("account_type")),
            resultSet.getDouble("balance"),
            resultSet.getDouble("interest_rate"),
            Account.AccountStatus.valueOf(resultSet.getString("status")),
            createdDate == null ? LocalDate.now() : createdDate.toLocalDate()
        );
    }
}
