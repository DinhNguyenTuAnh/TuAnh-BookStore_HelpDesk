import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Locale;

import com.google.gson.*;

public class AdminFrame extends JFrame {

    private final String username;

    private DefaultTableModel ticketModel;
    private DefaultTableModel userModel;
    private DefaultTableModel catModel;

    private JTable ticketTable;

    private JLabel lblStats;

    private final Map<Integer, String> categories =
            new HashMap<>();

    private final Map<Integer, String> staffNames =
            new HashMap<>();

    // ==================== CONSTRUCTOR ====================

    public AdminFrame(String username, String fullName) {

        this.username = username;

        setTitle("Admin - " + fullName
                + " | Bookstore Help Desk");

        setSize(1100, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        // ==================== HEADER ====================

        JPanel top = new JPanel(new BorderLayout());

        top.setBorder(
                BorderFactory.createEmptyBorder(8, 12, 4, 12)
        );

        top.add(
                new JLabel("Quản trị viên: " + fullName),
                BorderLayout.WEST
        );

        JButton btnLogout = new JButton("Đăng xuất");

        btnLogout.addActionListener(e -> {

            SocketService.logout();

            dispose();

            new LoginRegisterFrame().setVisible(true);
        });

        top.add(btnLogout, BorderLayout.EAST);

        add(top, BorderLayout.NORTH);

        // ==================== TABS ====================

        JTabbedPane tabs = new JTabbedPane();

        tabs.addTab(
                "Toàn bộ Ticket & Phân công",
                buildTicketsTab()
        );

        tabs.addTab(
                "Danh sách nhân viên",
                buildUsersTab()
        );

        tabs.addTab(
                "Danh mục hỗ trợ",
                buildCategoriesTab()
        );

        tabs.addTab(
                "Thống kê",
                buildStatsTab()
        );

        tabs.addChangeListener(e -> {

            switch (tabs.getSelectedIndex()) {

                case 0 -> refreshTickets();

                case 1 -> refreshStaff();

                case 2 -> refreshCategories();

                case 3 -> refreshStats();
            }
        });

        add(tabs, BorderLayout.CENTER);

        refreshAll();
    }

    // ==================== TAB TICKET ====================

    private JPanel buildTicketsTab() {

        JPanel panel = new JPanel(new BorderLayout());

        ticketModel = createTableModel(
                new String[]{
                        "Mã Ticket",
                        "Khách hàng",
                        "Nhân viên",
                        "Danh mục",
                        "Tiêu đề",
                        "Ưu tiên",
                        "Trạng thái",
                        "Ngày tạo"
                }
        );

        ticketTable = new JTable(ticketModel);

        ticketTable.setRowHeight(25);

        ticketTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        panel.add(
                new JScrollPane(ticketTable),
                BorderLayout.CENTER
        );

        JButton btnRefresh =
                new JButton("Làm mới");

        JButton btnAssign =
                new JButton("Phân công cho Staff");

        JButton btnChat =
                new JButton("Xem chi tiết / Chat");

        JButton btnUpdate =
                new JButton("Cập nhật trạng thái");

        btnRefresh.addActionListener(e -> refreshTickets());

        btnAssign.addActionListener(e -> assignTicket());

        btnChat.addActionListener(e -> openChat());

        btnUpdate.addActionListener(e -> updateStatus());

        JPanel bottom = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        bottom.add(btnRefresh);
        bottom.add(btnChat);
        bottom.add(btnUpdate);
        bottom.add(btnAssign);

        panel.add(bottom, BorderLayout.SOUTH);

        return panel;
    }

    // ==================== TAB NHAN VIEN ====================

    private JPanel buildUsersTab() {

        JPanel panel = new JPanel(new BorderLayout());

        userModel = createTableModel(
                new String[]{
                        "ID",
                        "Username",
                        "Họ và tên",
                        "Email",
                        "Số điện thoại",
                        "Vai trò"
                }
        );

        JTable table = new JTable(userModel);

        table.setRowHeight(25);

        panel.add(
                new JScrollPane(table),
                BorderLayout.CENTER
        );

        JButton btnRefresh =
                new JButton("Làm mới danh sách");

        btnRefresh.addActionListener(e -> refreshStaff());

        JPanel bottom = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        bottom.add(btnRefresh);

        panel.add(bottom, BorderLayout.SOUTH);

        return panel;
    }

    // ==================== TAB DANH MUC ====================

    private JPanel buildCategoriesTab() {

        JPanel panel = new JPanel(new BorderLayout());

        catModel = createTableModel(
                new String[]{
                        "ID danh mục",
                        "Tên danh mục hỗ trợ",
                        "Mô tả"
                }
        );

        JTable table = new JTable(catModel);

        table.setRowHeight(25);

        panel.add(
                new JScrollPane(table),
                BorderLayout.CENTER
        );

        JButton btnRefresh =
                new JButton("Làm mới danh mục");

        btnRefresh.addActionListener(
                e -> refreshCategories()
        );

        JPanel bottom = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        bottom.add(btnRefresh);

        panel.add(bottom, BorderLayout.SOUTH);

        return panel;
    }

    // ==================== TAB THONG KE ====================

    private JPanel buildStatsTab() {

        JPanel panel = new JPanel(new BorderLayout());

        lblStats = new JLabel(
                "", SwingConstants.CENTER
        );

        lblStats.setFont(
                new Font("SansSerif", Font.PLAIN, 16)
        );

        panel.add(lblStats, BorderLayout.CENTER);

        JButton btnRefresh =
                new JButton("Cập nhật thống kê");

        btnRefresh.addActionListener(e -> refreshStats());

        JPanel bottom = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        bottom.add(btnRefresh);

        panel.add(bottom, BorderLayout.SOUTH);

        return panel;
    }

    // ==================== TABLE MODEL ====================

    private DefaultTableModel createTableModel(
            String[] columns) {

        return new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
    }

    // ==================== LOAD DANH MUC ====================

    private void loadCategories() throws Exception {

        JsonArray result = SocketService.getCategories();

        categories.clear();

        catModel.setRowCount(0);

        for (JsonElement element : result) {

            JsonObject category = element.getAsJsonObject();

            int id =
                    category.get("category_id").getAsInt();

            String name =
                    SocketService.getText(
                            category, "category_name"
                    );

            String description =
                    SocketService.getText(
                            category, "description"
                    );

            categories.put(id, name);

            catModel.addRow(new Object[]{
                    id,
                    name,
                    description
            });
        }
    }

    // ==================== LOAD NHAN VIEN ====================

    private void loadStaff() throws Exception {

        JsonArray result = SocketService.getStaff();

        staffNames.clear();

        userModel.setRowCount(0);

        for (JsonElement element : result) {

            JsonObject user = element.getAsJsonObject();

            int id = user.get("user_id").getAsInt();

            String fullName =
                    SocketService.getText(user, "full_name");

            staffNames.put(id, fullName);

            userModel.addRow(new Object[]{

                    id,

                    SocketService.getText(user, "username"),

                    fullName,

                    SocketService.getText(user, "email"),

                    SocketService.getText(user, "phone"),

                    SocketService.getText(user, "role")
            });
        }
    }

    // ==================== LOAD TICKET ====================

    private void loadTickets() throws Exception {

        JsonArray tickets = SocketService.getTickets();

        ticketModel.setRowCount(0);

        for (JsonElement element : tickets) {

            JsonObject ticket = element.getAsJsonObject();

            int ticketId =
                    ticket.get("ticket_id").getAsInt();

            int categoryId =
                    ticket.get("category_id").getAsInt();

            String categoryName =
                    categories.getOrDefault(
                            categoryId,
                            "Danh mục #" + categoryId
                    );

            String staffId =
                    SocketService.getText(ticket, "staff_id");

            String staffName = "Chưa phân công";

            if (!staffId.isEmpty()) {

                int id = Integer.parseInt(staffId);

                staffName = staffNames.getOrDefault(
                        id, "NV #" + id
                );
            }

            ticketModel.addRow(new Object[]{

                    ticketId,

                    "KH #" + SocketService.getText(
                            ticket, "customer_id"
                    ),

                    staffName,

                    categoryName,

                    SocketService.getText(ticket, "title"),

                    SocketService.getText(ticket, "priority"),

                    SocketService.getText(ticket, "status"),

                    SocketService.getText(ticket, "created_at")
            });
        }
    }

    // ==================== CHON TICKET ====================

    private int getSelectedTicketId() {

        int row = ticketTable.getSelectedRow();

        if (row < 0) {

            JOptionPane.showMessageDialog(
                    this,
                    "Vui lòng chọn một Ticket!"
            );

            return -1;
        }

        row = ticketTable.convertRowIndexToModel(row);

        return Integer.parseInt(
                ticketModel.getValueAt(row, 0).toString()
        );
    }

    // ==================== PHAN CONG ====================

    private void assignTicket() {

        int ticketId = getSelectedTicketId();

        if (ticketId <= 0) {
            return;
        }

        try {

            JsonObject ticket =
                    SocketService.getTicketDetail(ticketId);

            String status =
                    SocketService.getText(ticket, "status");

            if (!"OPEN".equals(status)
                    && !"IN_PROGRESS".equals(status)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Chỉ phân công Ticket OPEN hoặc IN_PROGRESS!"
                );

                return;
            }

            JsonArray staffList = SocketService.getStaff();

            JComboBox<StaffItem> cboStaff =
                    new JComboBox<>();

            for (JsonElement element : staffList) {

                JsonObject staff = element.getAsJsonObject();

                cboStaff.addItem(
                        new StaffItem(

                                staff.get("user_id").getAsInt(),

                                SocketService.getText(
                                        staff, "username"
                                ),

                                SocketService.getText(
                                        staff, "full_name"
                                )
                        )
                );
            }

            if (cboStaff.getItemCount() == 0) {

                JOptionPane.showMessageDialog(
                        this,
                        "Không có nhân viên hỗ trợ!"
                );

                return;
            }

            JPanel panel =
                    new JPanel(new GridLayout(0, 1, 4, 4));

            panel.add(
                    new JLabel("Mã Ticket: " + ticketId)
            );

            panel.add(
                    new JLabel(
                            "Tiêu đề: "
                            + SocketService.getText(ticket, "title")
                    )
            );

            panel.add(new JLabel("Chọn nhân viên hỗ trợ:"));

            panel.add(cboStaff);

            int option = JOptionPane.showConfirmDialog(
                    this,
                    panel,
                    "Phân công Ticket #" + ticketId,
                    JOptionPane.OK_CANCEL_OPTION
            );

            if (option != JOptionPane.OK_OPTION) {
                return;
            }

            StaffItem staff =
                    (StaffItem) cboStaff.getSelectedItem();

            SocketService.assignTicket(
                    ticketId,
                    staff.id
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Phân công nhân viên thành công!"
            );

            refreshAll();

        } catch (Exception e) {

            showError(e);
        }
    }

    // ==================== XEM CHI TIET VA CHAT ====================

    private void openChat() {

        int ticketId = getSelectedTicketId();

        if (ticketId <= 0) {
            return;
        }

        try {

            new TicketChatDialog(
                    this,
                    ticketId,
                    username
            ).setVisible(true);

            refreshTickets();

        } catch (Exception e) {

            showError(e);
        }
    }

    // ==================== CAP NHAT TRANG THAI ====================

    private void updateStatus() {

        int ticketId = getSelectedTicketId();

        if (ticketId <= 0) {
            return;
        }

        try {

            JsonObject ticket =
                    SocketService.getTicketDetail(ticketId);

            String currentStatus =
                    SocketService.getText(ticket, "status");

            JComboBox<String> cboStatus =
                    new JComboBox<>(new String[]{
                            "OPEN",
                            "IN_PROGRESS",
                            "RESOLVED",
                            "CLOSED"
                    });

            cboStatus.setSelectedItem(currentStatus);

            JPanel panel =
                    new JPanel(new GridLayout(0, 1, 4, 4));

            panel.add(
                    new JLabel("Mã Ticket: " + ticketId)
            );

            panel.add(
                    new JLabel(
                            "Trạng thái hiện tại: " + currentStatus
                    )
            );

            panel.add(new JLabel("Trạng thái mới:"));

            panel.add(cboStatus);

            int option = JOptionPane.showConfirmDialog(
                    this,
                    panel,
                    "Cập nhật trạng thái",
                    JOptionPane.OK_CANCEL_OPTION
            );

            if (option != JOptionPane.OK_OPTION) {
                return;
            }

            String newStatus =
                    (String) cboStatus.getSelectedItem();

            if (currentStatus.equals(newStatus)) {
                return;
            }

            SocketService.updateStatus(
                    ticketId,
                    newStatus
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Cập nhật trạng thái thành công!"
            );

            refreshAll();

        } catch (Exception e) {

            showError(e);
        }
    }

    // ==================== THONG KE ====================

    private void refreshStats() {

        try {

            JsonObject stats =
                    SocketService.getStatistics();

            String total =
                    SocketService.getText(
                            stats, "total_tickets"
                    );

            String open =
                    SocketService.getText(
                            stats, "open_tickets"
                    );

            String inProgress =
                    SocketService.getText(
                            stats, "in_progress_tickets"
                    );

            String resolved =
                    SocketService.getText(
                            stats, "resolved_tickets"
                    );

            String closed =
                    SocketService.getText(
                            stats, "closed_tickets"
                    );

            String average = "Chưa có dữ liệu";

            JsonElement avg =
                    stats.get("avg_resolution_minutes");

            if (avg != null && !avg.isJsonNull()) {

                double minutes = avg.getAsDouble();

                average = String.format(
                        Locale.US,
                        "%.2f phút (%.2f giờ)",
                        minutes,
                        minutes / 60.0
                );
            }

            lblStats.setText(

                    "<html><div style='text-align:center;'>"

                    + "<h1>THỐNG KÊ HỆ THỐNG</h1>"

                    + "<p>Tổng số Ticket: <b>"
                    + total + "</b></p>"

                    + "<p>Chờ xử lý (OPEN): <b>"
                    + open + "</b></p>"

                    + "<p>Đang xử lý (IN_PROGRESS): <b>"
                    + inProgress + "</b></p>"

                    + "<p>Đã giải quyết (RESOLVED): <b>"
                    + resolved + "</b></p>"

                    + "<p>Đã đóng (CLOSED): <b>"
                    + closed + "</b></p>"

                    + "<hr>"

                    + "<p>Thời gian giải quyết trung bình:</p>"

                    + "<h2>" + average + "</h2>"

                    + "</div></html>"
            );

        } catch (Exception e) {

            lblStats.setText("Không thể tải thống kê!");

            showError(e);
        }
    }

    // ==================== LAM MOI DU LIEU ====================

    private void refreshTickets() {

        try {

            loadCategories();

            loadStaff();

            loadTickets();

        } catch (Exception e) {

            showError(e);
        }
    }

    private void refreshStaff() {

        try {

            loadStaff();

        } catch (Exception e) {

            showError(e);
        }
    }

    private void refreshCategories() {

        try {

            loadCategories();

        } catch (Exception e) {

            showError(e);
        }
    }

    private void refreshAll() {

        refreshTickets();

        refreshStats();
    }

    // ==================== THONG BAO LOI ====================

    private void showError(Exception e) {

        JOptionPane.showMessageDialog(
                this,
                "Lỗi: " + e.getMessage(),
                "Thông báo",
                JOptionPane.ERROR_MESSAGE
        );
    }

    // ==================== STAFF ITEM ====================

    private static class StaffItem {

        private final int id;
        private final String username;
        private final String fullName;

        public StaffItem(
                int id,
                String username,
                String fullName) {

            this.id = id;
            this.username = username;
            this.fullName = fullName;
        }

        @Override
        public String toString() {

            return username + " - " + fullName;
        }
    }
}
