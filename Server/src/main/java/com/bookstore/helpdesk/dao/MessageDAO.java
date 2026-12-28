package com.bookstore.helpdesk.dao;

import com.bookstore.helpdesk.database.DatabaseConnection;
import com.bookstore.helpdesk.model.Message;
import com.bookstore.helpdesk.model.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MessageDAO {

    private Connection connect() throws SQLException {

        Connection conn = DatabaseConnection.getConnection();

        if (conn == null) {
            throw new SQLException("Khong the ket noi database");
        }

        return conn;
    }

    // Dieu kien phan quyen
    private String accessCondition(User user) {

        return switch (user.getRole()) {
            case "CUSTOMER" -> " AND t.customer_id = ?";
            case "STAFF" -> " AND t.staff_id = ?";
            case "ADMIN" -> "";
            default -> throw new IllegalArgumentException(
                "Quyen khong hop le"
            );
        };
    }

    // 1. Gui tin nhan
    public boolean sendMessage(int ticketId,
                               User sender,
                               String content)
            throws SQLException {

        if (content == null || content.isBlank()) {
            return false;
        }

        String sql = """
            INSERT INTO Messages
            (ticket_id, sender_id, message_content, sent_at)
            SELECT t.ticket_id, ?, ?, GETDATE()
            FROM Tickets t
            WHERE t.ticket_id = ?
            AND t.status <> 'CLOSED'
            """ + accessCondition(sender);

        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, sender.getUserId());
            ps.setString(2, content);
            ps.setInt(3, ticketId);

            if (!"ADMIN".equals(sender.getRole())) {
                ps.setInt(4, sender.getUserId());
            }

            return ps.executeUpdate() > 0;
        }
    }

    // 2. Lay danh sach tin nhan
    public List<Message> getMessages(int ticketId, User user)
            throws SQLException {

        List<Message> messages = new ArrayList<>();

        String sql = """
            SELECT m.message_id, m.ticket_id,
                   m.sender_id, m.message_content,
                   m.sent_at
            FROM Messages m
            JOIN Tickets t ON m.ticket_id = t.ticket_id
            WHERE m.ticket_id = ?
            """ + accessCondition(user)
                + " ORDER BY m.message_id ASC";

        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, ticketId);

            if (!"ADMIN".equals(user.getRole())) {
                ps.setInt(2, user.getUserId());
            }

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    messages.add(new Message(
                        rs.getInt("message_id"),
                        rs.getInt("ticket_id"),
                        rs.getInt("sender_id"),
                        rs.getString("message_content"),
                        rs.getString("sent_at")
                    ));
                }
            }
        }

        return messages;
    }
}
