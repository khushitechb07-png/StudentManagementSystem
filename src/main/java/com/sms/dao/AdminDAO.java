package com.sms.dao;

import com.sms.model.Admin;
import com.sms.util.DBConnection;
import com.sms.util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Data Access Object for Admin authentication.
 * Uses JDBC PreparedStatement to prevent SQL Injection and
 * PasswordUtil for salted SHA-256 password verification.
 */
public class AdminDAO {

    /**
     * Authenticates an admin using username and plain-text password.
     *
     * @param username      admin username
     * @param plainPassword plain-text password submitted via login form
     * @return Admin object (without passwordHash) if valid, or null if invalid
     * @throws SQLException if a database error occurs
     */
    public Admin authenticate(String username, String plainPassword) throws SQLException {
        String sql = "SELECT admin_id, username, password_hash, full_name, email, role, created_at "
                   + "FROM admin WHERE username = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String storedHash = rs.getString("password_hash");
                    if (PasswordUtil.verifyPassword(plainPassword, storedHash)) {
                        Admin admin = new Admin();
                        admin.setId(rs.getInt("admin_id"));
                        admin.setUsername(rs.getString("username"));
                        // Do not keep passwordHash in session memory
                        admin.setPasswordHash(null);
                        admin.setFullName(rs.getString("full_name"));
                        admin.setEmail(rs.getString("email"));
                        admin.setRole(rs.getString("role"));
                        admin.setCreatedAt(rs.getTimestamp("created_at"));
                        return admin;
                    }
                }
            }
        }
        return null;
    }

    /**
     * Updates an admin's password with a new salted SHA-256 hash.
     */
    public boolean updatePassword(int adminId, String newPlainPassword) throws SQLException {
        String sql = "UPDATE admin SET password_hash = ? WHERE admin_id = ?";
        String newHash = PasswordUtil.hashPassword(newPlainPassword);

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newHash);
            ps.setInt(2, adminId);
            return ps.executeUpdate() > 0;
        }
    }
}
