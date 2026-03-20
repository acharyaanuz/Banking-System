package com.banking.dao;

import com.banking.config.DatabaseConfig;
import com.banking.model.Staff;
import com.banking.util.PasswordUtil;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StaffDAO {

    public List<Staff> getAllStaff() throws SQLException {
        String sql = "SELECT staff_id, name, department, role, username, password, open_date FROM staff ORDER BY staff_id DESC";
        List<Staff> staffMembers = new ArrayList<>();
        Connection connection = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql); ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                Date openDate = resultSet.getDate("open_date");
                staffMembers.add(
                    new Staff(
                        resultSet.getInt("staff_id"),
                        resultSet.getString("name"),
                        resultSet.getString("department"),
                        resultSet.getString("role"),
                        resultSet.getString("username"),
                        resultSet.getString("password"),
                        openDate == null ? null : openDate.toLocalDate()
                    )
                );
            }
        }
        return staffMembers;
    }

    public boolean addStaff(Staff staff) throws SQLException {
        String sql = "INSERT INTO staff (name, department, role, username, password, open_date) VALUES (?, ?, ?, ?, ?, ?)";
        Connection connection = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, staff.getName());
            statement.setString(2, staff.getDepartment());
            statement.setString(3, staff.getRole());
            statement.setString(4, staff.getUsername());
            statement.setString(5, PasswordUtil.hashPassword(staff.getPassword()));
            statement.setDate(6, staff.getOpenDate() == null ? null : Date.valueOf(staff.getOpenDate()));
            return statement.executeUpdate() > 0;
        }
    }

    public boolean updateStaff(Staff staff, boolean updatePassword) throws SQLException {
        String sql = updatePassword
            ? "UPDATE staff SET name = ?, department = ?, role = ?, username = ?, password = ?, open_date = ? WHERE staff_id = ?"
            : "UPDATE staff SET name = ?, department = ?, role = ?, username = ?, open_date = ? WHERE staff_id = ?";
        Connection connection = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, staff.getName());
            statement.setString(2, staff.getDepartment());
            statement.setString(3, staff.getRole());
            statement.setString(4, staff.getUsername());
            if (updatePassword) {
                statement.setString(5, PasswordUtil.hashPassword(staff.getPassword()));
                statement.setDate(6, staff.getOpenDate() == null ? null : Date.valueOf(staff.getOpenDate()));
                statement.setInt(7, staff.getId());
            } else {
                statement.setDate(5, staff.getOpenDate() == null ? null : Date.valueOf(staff.getOpenDate()));
                statement.setInt(6, staff.getId());
            }
            return statement.executeUpdate() > 0;
        }
    }

    public boolean deleteStaff(int staffId) throws SQLException {
        String sql = "DELETE FROM staff WHERE staff_id = ?";
        Connection connection = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, staffId);
            return statement.executeUpdate() > 0;
        }
    }

    public boolean updateRole(int staffId, String role) throws SQLException {
        String sql = "UPDATE staff SET role = ? WHERE staff_id = ?";
        Connection connection = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, role);
            statement.setInt(2, staffId);
            return statement.executeUpdate() > 0;
        }
    }

    public long countStaff() throws SQLException {
        String sql = "SELECT COUNT(*) FROM staff";
        Connection connection = DatabaseConfig.getInstance().getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql); ResultSet resultSet = statement.executeQuery()) {
            return resultSet.next() ? resultSet.getLong(1) : 0L;
        }
    }
}
