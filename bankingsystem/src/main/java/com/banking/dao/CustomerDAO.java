package com.banking.dao;

import com.banking.config.DatabaseConfig;
import com.banking.model.Account;
import com.banking.model.Customer;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CustomerDAO {

    public String createCustomer(Customer customer, Account.AccountType accountType) throws SQLException {
        Connection connection = DatabaseConfig.getInstance().getConnection();
        String customerSql =
            "INSERT INTO customer (first_name, last_name, address, phone, email, date_of_birth) VALUES (?, ?, ?, ?, ?, ?)";
        String accountSql =
            "INSERT INTO account (account_number, customer_id, account_type, balance, interest_rate, status, created_date) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try {
            connection.setAutoCommit(false);
            int customerId;
            try (PreparedStatement customerStatement = connection.prepareStatement(customerSql, Statement.RETURN_GENERATED_KEYS)) {
                customerStatement.setString(1, customer.getFirstName());
                customerStatement.setString(2, customer.getLastName());
                customerStatement.setString(3, customer.getAddress());
                customerStatement.setString(4, customer.getPhone());
                customerStatement.setString(5, customer.getEmail());
                customerStatement.setDate(6, customer.getDateOfBirth() == null ? null : Date.valueOf(customer.getDateOfBirth()));
                customerStatement.executeUpdate();

                try (ResultSet generatedKeys = customerStatement.getGeneratedKeys()) {
                    if (!generatedKeys.next()) {
                        throw new SQLException("Failed to generate customer ID.");
                    }
                    customerId = generatedKeys.getInt(1);
                }
            }

            String accountNumber = generateAccountNumber();
            try (PreparedStatement accountStatement = connection.prepareStatement(accountSql)) {
                accountStatement.setString(1, accountNumber);
                accountStatement.setInt(2, customerId);
                accountStatement.setString(3, accountType.name());
                accountStatement.setDouble(4, 0.0);
                accountStatement.setDouble(5, 0.0);
                accountStatement.setString(6, Account.AccountStatus.ACTIVE.name());
                accountStatement.setDate(7, Date.valueOf(LocalDate.now()));
                accountStatement.executeUpdate();
            }

            connection.commit();
            customer.setPrimaryAccountNumber(accountNumber);
            return accountNumber;
        } catch (SQLException exception) {
            connection.rollback();
            throw exception;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    public boolean updateCustomer(Customer customer) throws SQLException {
        String sql =
            "UPDATE customer SET first_name = ?, last_name = ?, address = ?, phone = ?, email = ?, date_of_birth = ? WHERE customer_id = ?";
        Connection connection = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, customer.getFirstName());
            statement.setString(2, customer.getLastName());
            statement.setString(3, customer.getAddress());
            statement.setString(4, customer.getPhone());
            statement.setString(5, customer.getEmail());
            statement.setDate(6, customer.getDateOfBirth() == null ? null : Date.valueOf(customer.getDateOfBirth()));
            statement.setInt(7, customer.getId());
            return statement.executeUpdate() > 0;
        }
    }

    public List<Customer> searchCustomers(String keyword) throws SQLException {
        List<Customer> customers = new ArrayList<>();
        String baseSql = """
            SELECT c.customer_id, c.first_name, c.last_name, c.address, c.phone, c.email, c.date_of_birth,
                   MIN(a.account_number) AS account_number
            FROM customer c
            LEFT JOIN account a ON a.customer_id = c.customer_id
            """;

        String sql;
        boolean hasKeyword = keyword != null && !keyword.isBlank();
        boolean numericSearch = hasKeyword && keyword.chars().allMatch(Character::isDigit);
        if (!hasKeyword) {
            sql = baseSql + " GROUP BY c.customer_id, c.first_name, c.last_name, c.address, c.phone, c.email, c.date_of_birth ORDER BY c.customer_id DESC";
        } else if (numericSearch) {
            sql = baseSql +
                " WHERE c.customer_id = ? OR c.first_name LIKE ? OR c.last_name LIKE ? OR CONCAT(c.first_name, ' ', c.last_name) LIKE ? " +
                " GROUP BY c.customer_id, c.first_name, c.last_name, c.address, c.phone, c.email, c.date_of_birth ORDER BY c.customer_id DESC";
        } else {
            sql = baseSql +
                " WHERE c.first_name LIKE ? OR c.last_name LIKE ? OR CONCAT(c.first_name, ' ', c.last_name) LIKE ? " +
                " GROUP BY c.customer_id, c.first_name, c.last_name, c.address, c.phone, c.email, c.date_of_birth ORDER BY c.customer_id DESC";
        }

        Connection connection = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            if (hasKeyword) {
                String likeValue = "%" + keyword.trim() + "%";
                if (numericSearch) {
                    statement.setInt(1, Integer.parseInt(keyword.trim()));
                    statement.setString(2, likeValue);
                    statement.setString(3, likeValue);
                    statement.setString(4, likeValue);
                } else {
                    statement.setString(1, likeValue);
                    statement.setString(2, likeValue);
                    statement.setString(3, likeValue);
                }
            }

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    customers.add(mapCustomer(resultSet));
                }
            }
        }
        return customers;
    }

    public Customer getCustomerById(int customerId) throws SQLException {
        String sql = """
            SELECT c.customer_id, c.first_name, c.last_name, c.address, c.phone, c.email, c.date_of_birth,
                   MIN(a.account_number) AS account_number
            FROM customer c
            LEFT JOIN account a ON a.customer_id = c.customer_id
            WHERE c.customer_id = ?
            GROUP BY c.customer_id, c.first_name, c.last_name, c.address, c.phone, c.email, c.date_of_birth
            """;

        Connection connection = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, customerId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapCustomer(resultSet);
                }
            }
        }
        return null;
    }

    public long countCustomers() throws SQLException {
        String sql = "SELECT COUNT(*) FROM customer";
        Connection connection = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql); ResultSet resultSet = statement.executeQuery()) {
            return resultSet.next() ? resultSet.getLong(1) : 0L;
        }
    }

    private Customer mapCustomer(ResultSet resultSet) throws SQLException {
        Customer customer = new Customer(
            resultSet.getInt("customer_id"),
            resultSet.getString("first_name"),
            resultSet.getString("last_name"),
            resultSet.getString("address"),
            resultSet.getString("phone"),
            resultSet.getString("email"),
            resultSet.getDate("date_of_birth") == null ? null : resultSet.getDate("date_of_birth").toLocalDate()
        );
        customer.setPrimaryAccountNumber(resultSet.getString("account_number"));
        return customer;
    }

    private String generateAccountNumber() {
        return "ACC" + System.currentTimeMillis();
    }
}
