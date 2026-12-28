package com.bookstore.helpdesk.dao;

import com.bookstore.helpdesk.database.DatabaseConnection;
import com.bookstore.helpdesk.model.Category;
import com.bookstore.helpdesk.model.Ticket;
import com.bookstore.helpdesk.model.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class TicketDAO {

    private Connection connect() throws SQLException {
        Connection conn = DatabaseConnection.getConnection();

        if (conn == null) {
            throw new SQLException("Khong the ket noi database");
        }

        return conn;
    }

    // 1. Lay danh sach danh muc
    public List<Category> getCategories() throws SQLException {

        List<Category> categories = new ArrayList<>();

        String sql = "SELECT * FROM Categories ORDER BY category_id";

        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                categories.add(new Category(
                    rs.getInt("category_id"),
                    rs.getString("category_name"),
                    rs.getString("description")
                ));
            }
        }

        return categories;
    }

    // 2. Tao Ticket
    public boolean createTicket(int customerId,
                                int categoryId,
                                String title,
                                String description,
                                String priority)
            throws SQLException {

        if (!Set.of("LOW", "MEDIUM", "HIGH", "URGENT")
                .contains(priority)) {
            throw new IllegalArgumentException(
                "Muc do uu tien khong hop le"
            );
        }

        String sql = """
            INSERT INTO Tickets
            (customer_id, category_id, title,
             description, priority, status,
             created_at, updated_at)
            VALUES (?, ?, ?, ?, ?, 'OPEN',
                    GETDATE(), GETDATE())
            """;

        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, customerId);
            ps.setInt(2, categoryId);
            ps.setString(3, title);
            ps.setString(4, description);
            ps.setString(5, priority);

            return ps.executeUpdate() > 0;
        }
    }

    // 3. Chuyen ResultSet thanh Ticket
    private Ticket readTicket(ResultSet rs)
            throws SQLException {

        return new Ticket(
            rs.getInt("ticket_id"),
            rs.getInt("customer_id"),
            rs.getObject("staff_id", Integer.class),
            rs.getInt("category_id"),
            rs.getString("title"),
            rs.getString("description"),
            rs.getString("priority"),
            rs.getString("status"),
            rs.getString("created_at"),
            rs.getString("updated_at"),
            rs.getString("resolved_at")
        );
    }

    // 4. Lay danh sach Ticket theo quyen
    public List<Ticket> getTickets(User user)
            throws SQLException {

        List<Ticket> tickets = new ArrayList<>();

        String sql = switch (user.getRole()) {
            case "CUSTOMER" ->
                "SELECT * FROM Tickets WHERE customer_id = ?";

            case "STAFF" ->
                "SELECT * FROM Tickets WHERE staff_id = ?";

            case "ADMIN" ->
                "SELECT * FROM Tickets";

            default ->
                throw new IllegalArgumentException(
                    "Quyen khong hop le"
                );
        };

        sql += " ORDER BY ticket_id DESC";

        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (!"ADMIN".equals(user.getRole())) {
                ps.setInt(1, user.getUserId());
            }

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    tickets.add(readTicket(rs));
                }
            }
        }

        return tickets;
    }

    // 5. Lay chi tiet Ticket theo quyen
    public Ticket getTicketDetail(int ticketId, User user)
            throws SQLException {

        String sql = switch (user.getRole()) {
            case "CUSTOMER" ->
                """
                SELECT * FROM Tickets
                WHERE ticket_id = ? AND customer_id = ?
                """;

            case "STAFF" ->
                """
                SELECT * FROM Tickets
                WHERE ticket_id = ? AND staff_id = ?
                """;

            case "ADMIN" ->
                "SELECT * FROM Tickets WHERE ticket_id = ?";

            default ->
                throw new IllegalArgumentException(
                    "Quyen khong hop le"
                );
        };

        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, ticketId);

            if (!"ADMIN".equals(user.getRole())) {
                ps.setInt(2, user.getUserId());
            }

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return readTicket(rs);
                }
            }
        }

        return null;
    }

    // 6. Lay danh sach nhan vien
    public List<User> getStaff() throws SQLException {

        List<User> staffList = new ArrayList<>();

        String sql = """
            SELECT user_id, full_name, username,
                   email, phone, role
            FROM Users
            WHERE role = 'STAFF'
            ORDER BY user_id
            """;

        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                staffList.add(new User(
                    rs.getInt("user_id"),
                    rs.getString("full_name"),
                    rs.getString("username"),
                    rs.getString("email"),
                    rs.getString("phone"),
                    rs.getString("role")
                ));
            }
        }

        return staffList;
    }

    // 7. Phan cong nhan vien
    public boolean assignTicket(int ticketId,
                                int staffId,
                                User admin)
            throws SQLException {

        if (!"ADMIN".equals(admin.getRole())) {
            return false;
        }

        String sql = """
            UPDATE Tickets
            SET staff_id = ?, updated_at = GETDATE()
            OUTPUT deleted.staff_id,
                   inserted.staff_id,
                   deleted.status,
                   inserted.status
            WHERE ticket_id = ?
            AND status IN ('OPEN', 'IN_PROGRESS')
            AND EXISTS (
                SELECT 1 FROM Users
                WHERE user_id = ? AND role = 'STAFF'
            )
            """;

        try (Connection conn = connect()) {

            conn.setAutoCommit(false);

            try (PreparedStatement ps =
                    conn.prepareStatement(sql)) {

                ps.setInt(1, staffId);
                ps.setInt(2, ticketId);
                ps.setInt(3, staffId);

                Integer oldStaff;
                Integer newStaff;
                String oldStatus;
                String newStatus;

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        conn.rollback();
                        return false;
                    }

                    oldStaff = rs.getObject(1, Integer.class);
                    newStaff = rs.getObject(2, Integer.class);
                    oldStatus = rs.getString(3);
                    newStatus = rs.getString(4);
                }

                saveHistory(
                    conn, ticketId, admin.getUserId(),
                    oldStatus, newStatus,
                    oldStaff, newStaff,
                    "Phan cong nhan vien"
                );

                conn.commit();

                return true;

            } catch (SQLException e) {

                conn.rollback();
                throw e;
            }
        }
    }

    // 8. Cap nhat trang thai Ticket
    public boolean updateStatus(int ticketId,
                                String newStatus,
                                User user)
            throws SQLException {

        boolean isAdmin = "ADMIN".equals(user.getRole());
        boolean isStaff = "STAFF".equals(user.getRole());

        if (!isAdmin && !isStaff) {
            return false;
        }

        if (!Set.of("OPEN", "IN_PROGRESS",
                    "RESOLVED", "CLOSED")
                .contains(newStatus)) {

            throw new IllegalArgumentException(
                "Trang thai khong hop le"
            );
        }

        String sql = """
            UPDATE Tickets
            SET status = ?,
                updated_at = GETDATE(),
                resolved_at = CASE
                    WHEN ? IN ('RESOLVED', 'CLOSED')
                    THEN COALESCE(resolved_at, GETDATE())
                    ELSE NULL
                END
            OUTPUT deleted.status,
                   inserted.status,
                   deleted.staff_id,
                   inserted.staff_id
            WHERE ticket_id = ?
            """;

        if (isStaff) {
            sql += " AND staff_id = ?";
        }

        try (Connection conn = connect()) {

            conn.setAutoCommit(false);

            try (PreparedStatement ps =
                    conn.prepareStatement(sql)) {

                ps.setString(1, newStatus);
                ps.setString(2, newStatus);
                ps.setInt(3, ticketId);

                if (isStaff) {
                    ps.setInt(4, user.getUserId());
                }

                String oldStatus;
                String updatedStatus;
                Integer oldStaff;
                Integer newStaff;

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        conn.rollback();
                        return false;
                    }

                    oldStatus = rs.getString(1);
                    updatedStatus = rs.getString(2);
                    oldStaff = rs.getObject(3, Integer.class);
                    newStaff = rs.getObject(4, Integer.class);
                }

                saveHistory(
                    conn, ticketId, user.getUserId(),
                    oldStatus, updatedStatus,
                    oldStaff, newStaff,
                    "Cap nhat trang thai"
                );

                conn.commit();

                return true;

            } catch (SQLException e) {

                conn.rollback();
                throw e;
            }
        }
    }

    // 9. Luu lich su xu ly Ticket
    private void saveHistory(Connection conn,
                             int ticketId,
                             int changedBy,
                             String oldStatus,
                             String newStatus,
                             Integer oldStaffId,
                             Integer newStaffId,
                             String note)
            throws SQLException {

        String sql = """
            INSERT INTO TicketHistory
            (ticket_id, changed_by,
             old_status, new_status,
             old_staff_id, new_staff_id,
             changed_at, note)
            VALUES (?, ?, ?, ?, ?, ?, GETDATE(), ?)
            """;

        try (PreparedStatement ps =
                conn.prepareStatement(sql)) {

            ps.setInt(1, ticketId);
            ps.setInt(2, changedBy);
            ps.setString(3, oldStatus);
            ps.setString(4, newStatus);
            ps.setObject(5, oldStaffId, Types.INTEGER);
            ps.setObject(6, newStaffId, Types.INTEGER);
            ps.setString(7, note);

            ps.executeUpdate();
        }
    }
}
