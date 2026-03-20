package com.banking.dao;

import com.banking.config.DatabaseConfig;
import com.banking.model.Admin;
import com.banking.model.Customer;
import com.banking.model.Staff;
import com.banking.model.User;
import com.banking.util.PasswordUtil;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDAO {

    public User authenticate(String username, String password, String role) throws SQLException {
        if (role == null) {
            return null;
        }

        return switch (role.toUpperCase()) {
            case "CUSTOMER" -> authenticateCustomer(username, password);
            case "STAFF" -> authenticateStaff(username, password);
            case "ADMIN" -> authenticateAdmin(username, password);
            default -> null;
        };
    }

    private Customer authenticateCustomer(String email, String phone) throws SQLException {
        String sql = """
            SELECT c.customer_id, c.first_name, c.last_name, c.address, c.phone, c.email, c.date_of_birth,
                   (SELECT a.account_number FROM account a WHERE a.customer_id = c.customer_id ORDER BY a.created_date LIMIT 1) AS account_number
            FROM customer c
            WHERE c.email = ? AND c.phone = ?
            """;

        Connection connection = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            statement.setString(2, phone);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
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
            }
        }
        return null;
    }

    private Staff authenticateStaff(String username, String password) throws SQLException {
        String sql = "SELECT staff_id, name, department, role, username, password, open_date FROM staff WHERE username = ?";
        Connection connection = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next() && PasswordUtil.verifyPassword(password, resultSet.getString("password"))) {
                    Date openDate = resultSet.getDate("open_date");
                    return new Staff(
                        resultSet.getInt("staff_id"),
                        resultSet.getString("name"),
                        resultSet.getString("department"),
                        resultSet.getString("role"),
                        resultSet.getString("username"),
                        resultSet.getString("password"),
                        openDate == null ? null : openDate.toLocalDate()
                    );
                }
            }
        }
        return null;
    }

    private Admin authenticateAdmin(String username, String password) throws SQLException {
        String sql = "SELECT admin_id, username, password, access_level FROM admin WHERE username = ?";
        Connection connection = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next() && PasswordUtil.verifyPassword(password, resultSet.getString("password"))) {
                    return new Admin(
                        resultSet.getInt("admin_id"),
                        resultSet.getString("username"),
                        resultSet.getString("password"),
                        resultSet.getInt("access_level")
                    );
                }
            }
        }
        return null;
    }
}
