package com.bookstore.helpdesk.dao;

import com.bookstore.helpdesk.database.DatabaseConnection;
import com.bookstore.helpdesk.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

public class UserDAO {

    // Ma hoa mat khau SHA-256
    private String hashPassword(String password) {
        try {
            MessageDigest md =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = md.digest(
                    password.getBytes(StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    // Dang nhap
    public User login(String username, String password)
            throws SQLException {

        String sql = """
                SELECT user_id, full_name, username,
                       email, phone, role
                FROM Users
                WHERE username = ?
                AND password_hash = ?
                """;

        try (Connection conn = DatabaseConnection.getConnection()) {

            if (conn == null) {
                throw new SQLException("Khong the ket noi database");
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, username);
                ps.setString(2, hashPassword(password));

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {
                        return new User(
                            rs.getInt("user_id"),
                            rs.getString("full_name"),
                            rs.getString("username"),
                            rs.getString("email"),
                            rs.getString("phone"),
                            rs.getString("role")
                        );
                    }
                }
            }
        }

        return null;
    }

    // Dang ky tai khoan Customer
    public boolean register(String fullName,
                            String username,
                            String password,
                            String email,
                            String phone)
            throws SQLException {

        String sql = """
                INSERT INTO Users
                (full_name, username, password_hash,
                 email, phone, role, created_at)
                VALUES (?, ?, ?, ?, ?, 'CUSTOMER', GETDATE())
                """;

        try (Connection conn = DatabaseConnection.getConnection()) {

            if (conn == null) {
                throw new SQLException("Khong the ket noi database");
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, fullName);
                ps.setString(2, username);
                ps.setString(3, hashPassword(password));
                ps.setString(4, email);
                ps.setString(5, phone);

                return ps.executeUpdate() > 0;
            }
        }
    }

    // Kiem tra username da ton tai
    public boolean usernameExists(String username)
            throws SQLException {

        String sql = "SELECT user_id FROM Users WHERE username = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {

            if (conn == null) {
                throw new SQLException("Khong the ket noi database");
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, username);

                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next();
                }
            }
        }
    }
}
