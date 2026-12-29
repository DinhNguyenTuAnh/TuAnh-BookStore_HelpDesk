import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import com.google.gson.*;

public class AdminFrame extends JFrame {

    private final String username;

    private DefaultTableModel ticketModel;
    private DefaultTableModel userModel;
    private DefaultTableModel catModel;

    private JTable ticketTable;

    // Labels cho cac Stat Cards o tab Thong ke
    private final JLabel lblStatTotal = new JLabel("0");
    private final JLabel lblStatOpen = new JLabel("0");
    private final JLabel lblStatProgress = new JLabel("0");
    private final JLabel lblStatResolved = new JLabel("0");
    private final JLabel lblStatClosed = new JLabel("0");
    private final JLabel lblStatAvg = new JLabel("Chưa có dữ liệu");

    private final Map<Integer, String> categories = new HashMap<>();
    private final Map<Integer, String> staffNames = new HashMap<>();

    // ==================== CONSTRUCTOR ====================
    public AdminFrame(String username, String fullName) {
        this.username = username;

        setTitle("Admin - " + fullName + " | Bookstore Help Desk");
        setSize(1140, 680);
        setMinimumSize(new Dimension(960, 560));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_CREAM);

        // ==================== HEADER BAR ====================
        JButton btnLogout = UITheme.dangerButton("Đăng xuất");
        btnLogout.addActionListener(e -> {
            SocketService.logout();
            dispose();
            new LoginRegisterFrame().setVisible(true);
        });

        JPanel header = UITheme.createHeaderBar(
                "Bookstore Help Desk — Quản trị viên",
                "Quản trị viên: " + fullName + " (" + username + ")",
                btnLogout
        );
        root.add(header, BorderLayout.NORTH);

        // ==================== TABS ====================
        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(UITheme.BG_CREAM);
        content.setBorder(new EmptyBorder(14, 20, 18, 20));

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(UITheme.FONT_BOLD);
        tabs.setBackground(UITheme.CARD_WHITE);
        tabs.setForeground(UITheme.PRIMARY_BROWN);

        tabs.addTab("Toàn bộ Ticket & Phân công", buildTicketsTab());
        tabs.addTab("Danh sách nhân viên", buildUsersTab());
        tabs.addTab("Danh mục hỗ trợ", buildCategoriesTab());
        tabs.addTab("Thống kê", buildStatsTab());

        tabs.addChangeListener(e -> {
            switch (tabs.getSelectedIndex()) {
                case 0 -> refreshTickets();
                case 1 -> refreshStaff();
                case 2 -> refreshCategories();
                case 3 -> refreshStats();
            }
        });

        content.add(tabs, BorderLayout.CENTER);
        root.add(content, BorderLayout.CENTER);
        setContentPane(root);

        refreshAll();
    }

    // ==================== TAB TICKET ====================
    private JPanel buildTicketsTab() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(UITheme.BG_CREAM);
        wrapper.setBorder(new EmptyBorder(14, 0, 0, 0));

        JPanel card = UITheme.createCardPanel();
        card.setLayout(new BorderLayout(0, 12));

        // Toolbar phia tren bang
        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);

        JLabel lblTitle = new JLabel("Quản lý toàn bộ Ticket & Phân công");
        lblTitle.setFont(new Font("Serif", Font.BOLD, 18));
        lblTitle.setForeground(UITheme.PRIMARY_DARK);
        toolbar.add(lblTitle, BorderLayout.WEST);

        JPanel btnGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnGroup.setOpaque(false);

        JButton btnRefresh = UITheme.secondaryButton("Làm mới");
        JButton btnChat = UITheme.brownButton("Xem chi tiết / Chat");
        JButton btnUpdate = UITheme.secondaryButton("Cập nhật trạng thái");
        JButton btnAssign = UITheme.primaryButton("Phân công cho Staff");

        btnGroup.add(btnRefresh);
        btnGroup.add(btnChat);
        btnGroup.add(btnUpdate);
        btnGroup.add(btnAssign);
        toolbar.add(btnGroup, BorderLayout.EAST);
        card.add(toolbar, BorderLayout.NORTH);

        // Bang Ticket
        ticketModel = createTableModel(new String[]{
                "Mã Ticket",
                "Khách hàng",
                "Nhân viên",
                "Danh mục",
                "Tiêu đề",
                "Ưu tiên",
                "Trạng thái",
                "Ngày tạo"
        });

        ticketTable = new JTable(ticketModel);
        UITheme.styleTable(ticketTable);
        ticketTable.setRowHeight(34);
        ticketTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        int[] colWidths = {75, 80, 130, 120, 250, 85, 115, 145};
        for (int i = 0; i < colWidths.length; i++) {
            ticketTable.getColumnModel().getColumn(i).setPreferredWidth(colWidths[i]);
        }

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        ticketTable.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        ticketTable.getColumnModel().getColumn(1).setCellRenderer(centerRenderer);
        ticketTable.getColumnModel().getColumn(5).setCellRenderer(new PriorityCellRenderer());
        ticketTable.getColumnModel().getColumn(6).setCellRenderer(new StatusCellRenderer());

        // Nhap dup chuot de mo chi tiet / chat
        ticketTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && ticketTable.getSelectedRow() >= 0) {
                    openChat();
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(ticketTable);
        scrollPane.setBorder(new LineBorder(UITheme.BORDER_SOFT, 1));
        scrollPane.getViewport().setBackground(UITheme.CARD_WHITE);
        card.add(scrollPane, BorderLayout.CENTER);

        JLabel lblHint = new JLabel("Mẹo: Nhấp đúp vào một Ticket để mở khung chat. Chỉ phân công được Ticket ở trạng thái OPEN hoặc IN_PROGRESS.");
        lblHint.setFont(UITheme.FONT_SMALL);
        lblHint.setForeground(UITheme.TEXT_MUTED);
        card.add(lblHint, BorderLayout.SOUTH);

        btnRefresh.addActionListener(e -> refreshTickets());
        btnAssign.addActionListener(e -> assignTicket());
        btnChat.addActionListener(e -> openChat());
        btnUpdate.addActionListener(e -> updateStatus());

        wrapper.add(card, BorderLayout.CENTER);
        return wrapper;
    }

    // ==================== TAB NHAN VIEN ====================
    private JPanel buildUsersTab() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(UITheme.BG_CREAM);
        wrapper.setBorder(new EmptyBorder(14, 0, 0, 0));

        JPanel card = UITheme.createCardPanel();
        card.setLayout(new BorderLayout(0, 12));

        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);

        JLabel lblTitle = new JLabel("Danh sách nhân viên hỗ trợ");
        lblTitle.setFont(new Font("Serif", Font.BOLD, 18));
        lblTitle.setForeground(UITheme.PRIMARY_DARK);
        toolbar.add(lblTitle, BorderLayout.WEST);

        JButton btnRefresh = UITheme.secondaryButton("Làm mới danh sách");
        btnRefresh.addActionListener(e -> refreshStaff());
        toolbar.add(btnRefresh, BorderLayout.EAST);
        card.add(toolbar, BorderLayout.NORTH);

        userModel = createTableModel(new String[]{
                "ID", "Username", "Họ và tên", "Email", "Số điện thoại", "Vai trò"
        });

        JTable table = new JTable(userModel);
        UITheme.styleTable(table);
        table.setRowHeight(34);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(5).setCellRenderer(centerRenderer);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(new LineBorder(UITheme.BORDER_SOFT, 1));
        scrollPane.getViewport().setBackground(UITheme.CARD_WHITE);
        card.add(scrollPane, BorderLayout.CENTER);

        wrapper.add(card, BorderLayout.CENTER);
        return wrapper;
    }

    // ==================== TAB DANH MUC ====================
    private JPanel buildCategoriesTab() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(UITheme.BG_CREAM);
        wrapper.setBorder(new EmptyBorder(14, 0, 0, 0));

        JPanel card = UITheme.createCardPanel();
        card.setLayout(new BorderLayout(0, 12));

        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);

        JLabel lblTitle = new JLabel("Danh mục hỗ trợ Bookstore");
        lblTitle.setFont(new Font("Serif", Font.BOLD, 18));
        lblTitle.setForeground(UITheme.PRIMARY_DARK);
        toolbar.add(lblTitle, BorderLayout.WEST);

        JButton btnRefresh = UITheme.secondaryButton("Làm mới danh mục");
        btnRefresh.addActionListener(e -> refreshCategories());
        toolbar.add(btnRefresh, BorderLayout.EAST);
        card.add(toolbar, BorderLayout.NORTH);

        catModel = createTableModel(new String[]{
                "ID danh mục", "Tên danh mục hỗ trợ", "Mô tả"
        });

        JTable table = new JTable(catModel);
        UITheme.styleTable(table);
        table.setRowHeight(34);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(0).setPreferredWidth(100);
        table.getColumnModel().getColumn(1).setPreferredWidth(240);
        table.getColumnModel().getColumn(2).setPreferredWidth(520);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(new LineBorder(UITheme.BORDER_SOFT, 1));
        scrollPane.getViewport().setBackground(UITheme.CARD_WHITE);
        card.add(scrollPane, BorderLayout.CENTER);

        wrapper.add(card, BorderLayout.CENTER);
        return wrapper;
    }

    // ==================== TAB THONG KE ====================
    private JPanel buildStatsTab() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 16));
        wrapper.setBackground(UITheme.BG_CREAM);
        wrapper.setBorder(new EmptyBorder(16, 4, 8, 4));

        // Tieu de + nut cap nhat
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        JLabel lblHeader = new JLabel("Tổng quan hiệu suất hệ thống Help Desk");
        lblHeader.setFont(new Font("Serif", Font.BOLD, 20));
        lblHeader.setForeground(UITheme.PRIMARY_DARK);
        topBar.add(lblHeader, BorderLayout.WEST);

        JButton btnRefresh = UITheme.primaryButton("Cập nhật thống kê");
        btnRefresh.addActionListener(e -> refreshStats());
        topBar.add(btnRefresh, BorderLayout.EAST);

        wrapper.add(topBar, BorderLayout.NORTH);

        // Luoi Stat Cards (5 chi so) + Card thoi gian trung binh
        JPanel body = new JPanel(new BorderLayout(0, 18));
        body.setOpaque(false);

        JPanel grid = new JPanel(new GridLayout(1, 5, 14, 0));
        grid.setOpaque(false);
        grid.add(createStatCard("Tổng số Ticket", lblStatTotal, UITheme.PRIMARY_DARK));
        grid.add(createStatCard("Chờ xử lý (OPEN)", lblStatOpen, UITheme.PRIMARY_BROWN));
        grid.add(createStatCard("Đang xử lý", lblStatProgress, UITheme.ACCENT_AMBER));
        grid.add(createStatCard("Đã giải quyết", lblStatResolved, UITheme.ACCENT_GREEN));
        grid.add(createStatCard("Đã đóng", lblStatClosed, UITheme.TEXT_MUTED));
        body.add(grid, BorderLayout.NORTH);

        // Card noi bat cho thoi gian giai quyet trung binh
        JPanel avgCard = UITheme.createCardPanel();
        avgCard.setLayout(new GridBagLayout());
        avgCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 5, 0, 0, UITheme.ACCENT_AMBER),
                BorderFactory.createCompoundBorder(
                        new LineBorder(UITheme.BORDER_SOFT, 1),
                        new EmptyBorder(36, 24, 36, 24)
                )
        ));

        JPanel avgInner = new JPanel();
        avgInner.setOpaque(false);
        avgInner.setLayout(new BoxLayout(avgInner, BoxLayout.Y_AXIS));

        JLabel lblAvgTitle = new JLabel("THỜI GIAN GIẢI QUYẾT TRUNG BÌNH");
        lblAvgTitle.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblAvgTitle.setForeground(UITheme.TEXT_MUTED);
        lblAvgTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        lblStatAvg.setFont(new Font("Serif", Font.BOLD, 34));
        lblStatAvg.setForeground(UITheme.PRIMARY_DARK);
        lblStatAvg.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblAvgNote = new JLabel("Tính trung bình trên tất cả các yêu cầu đã hoàn tất giải quyết.");
        lblAvgNote.setFont(UITheme.FONT_SMALL);
        lblAvgNote.setForeground(UITheme.TEXT_MUTED);
        lblAvgNote.setAlignmentX(Component.CENTER_ALIGNMENT);

        avgInner.add(lblAvgTitle);
        avgInner.add(Box.createVerticalStrut(12));
        avgInner.add(lblStatAvg);
        avgInner.add(Box.createVerticalStrut(10));
        avgInner.add(lblAvgNote);

        avgCard.add(avgInner);
        body.add(avgCard, BorderLayout.CENTER);

        wrapper.add(body, BorderLayout.CENTER);
        return wrapper;
    }

    // ==================== STAT CARD HELPER ====================
    private JPanel createStatCard(String label, JLabel valueLabel, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(UITheme.CARD_WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, accentColor),
                BorderFactory.createCompoundBorder(
                        new LineBorder(UITheme.BORDER_SOFT, 1),
                        new EmptyBorder(16, 16, 16, 16)
                )
        ));

        JLabel lblTitle = new JLabel(label);
        lblTitle.setFont(UITheme.FONT_SMALL);
        lblTitle.setForeground(UITheme.TEXT_MUTED);

        valueLabel.setFont(new Font("Serif", Font.BOLD, 28));
        valueLabel.setForeground(UITheme.TEXT_DARK);

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    // ==================== CELL RENDERERS ====================
    private static class PriorityCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setHorizontalAlignment(SwingConstants.CENTER);
            setFont(UITheme.FONT_BOLD);
            String val = value == null ? "" : value.toString().toUpperCase();
            if (!isSelected) {
                switch (val) {
                    case "URGENT" -> setForeground(UITheme.DANGER_RED);
                    case "HIGH" -> setForeground(UITheme.ACCENT_AMBER);
                    case "MEDIUM" -> setForeground(UITheme.PRIMARY_BROWN);
                    default -> setForeground(UITheme.TEXT_MUTED);
                }
            }
            return c;
        }
    }

    private static class StatusCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setHorizontalAlignment(SwingConstants.CENTER);
            setFont(UITheme.FONT_BOLD);
            String val = value == null ? "" : value.toString().toUpperCase();
            if (!isSelected) {
                if (val.contains("RESOLVED") || val.contains("CLOSED")) {
                    setForeground(UITheme.ACCENT_GREEN);
                } else if (val.contains("PROGRESS")) {
                    setForeground(UITheme.ACCENT_AMBER);
                } else {
                    setForeground(UITheme.PRIMARY_BROWN);
                }
            }
            return c;
        }
    }

    // ==================== TABLE MODEL ====================
    private DefaultTableModel createTableModel(String[] columns) {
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
            int id = category.get("category_id").getAsInt();
            String name = SocketService.getText(category, "category_name");
            String description = SocketService.getText(category, "description");

            categories.put(id, name);
            catModel.addRow(new Object[]{id, name, description});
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
            String fullName = SocketService.getText(user, "full_name");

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
            int ticketId = ticket.get("ticket_id").getAsInt();
            int categoryId = ticket.get("category_id").getAsInt();
            String categoryName = categories.getOrDefault(categoryId, "Danh mục #" + categoryId);

            String staffId = SocketService.getText(ticket, "staff_id");
            String staffName = "Chưa phân công";
            if (!staffId.isEmpty()) {
                int id = Integer.parseInt(staffId);
                staffName = staffNames.getOrDefault(id, "NV #" + id);
            }

            ticketModel.addRow(new Object[]{
                    ticketId,
                    "KH #" + SocketService.getText(ticket, "customer_id"),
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
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một Ticket!");
            return -1;
        }
        row = ticketTable.convertRowIndexToModel(row);
        return Integer.parseInt(ticketModel.getValueAt(row, 0).toString());
    }

    // ==================== PHAN CONG ====================
    private void assignTicket() {
        int ticketId = getSelectedTicketId();
        if (ticketId <= 0) {
            return;
        }
        try {
            JsonObject ticket = SocketService.getTicketDetail(ticketId);
            String status = SocketService.getText(ticket, "status");

            if (!"OPEN".equals(status) && !"IN_PROGRESS".equals(status)) {
                JOptionPane.showMessageDialog(this, "Chỉ phân công Ticket OPEN hoặc IN_PROGRESS!");
                return;
            }

            JsonArray staffList = SocketService.getStaff();
            JComboBox<StaffItem> cboStaff = new JComboBox<>();
            for (JsonElement element : staffList) {
                JsonObject staff = element.getAsJsonObject();
                cboStaff.addItem(new StaffItem(
                        staff.get("user_id").getAsInt(),
                        SocketService.getText(staff, "username"),
                        SocketService.getText(staff, "full_name")
                ));
            }
            cboStaff.setFont(UITheme.FONT_BODY);
            cboStaff.setBackground(UITheme.CARD_WHITE);

            if (cboStaff.getItemCount() == 0) {
                JOptionPane.showMessageDialog(this, "Không có nhân viên hỗ trợ!");
                return;
            }

            JPanel panel = new JPanel(new GridBagLayout());
            panel.setBackground(UITheme.BG_CREAM);
            panel.setBorder(new EmptyBorder(10, 12, 10, 12));

            GridBagConstraints g = new GridBagConstraints();
            g.fill = GridBagConstraints.HORIZONTAL;
            g.weightx = 1.0;
            g.insets = new Insets(4, 2, 4, 2);

            g.gridx = 0; g.gridy = 0; panel.add(makeInfoLabel("Mã Ticket: #" + ticketId), g);
            g.gridy = 1; panel.add(makeInfoLabel("Tiêu đề: " + SocketService.getText(ticket, "title")), g);
            g.gridy = 2; g.insets = new Insets(10, 2, 4, 2);
            JLabel lblPick = new JLabel("Chọn nhân viên hỗ trợ:");
            lblPick.setFont(UITheme.FONT_BOLD);
            lblPick.setForeground(UITheme.PRIMARY_DARK);
            panel.add(lblPick, g);
            g.gridy = 3; g.insets = new Insets(2, 2, 4, 2); panel.add(cboStaff, g);

            int option = JOptionPane.showConfirmDialog(
                    this,
                    panel,
                    "Phân công Ticket #" + ticketId,
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE
            );

            if (option != JOptionPane.OK_OPTION) {
                return;
            }

            StaffItem staff = (StaffItem) cboStaff.getSelectedItem();
            SocketService.assignTicket(ticketId, staff.id);
            JOptionPane.showMessageDialog(this, "Phân công nhân viên thành công!");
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
            new TicketChatDialog(this, ticketId, username).setVisible(true);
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
            JsonObject ticket = SocketService.getTicketDetail(ticketId);
            String currentStatus = SocketService.getText(ticket, "status");

            JComboBox<String> cboStatus = new JComboBox<>(new String[]{
                    "OPEN", "IN_PROGRESS", "RESOLVED", "CLOSED"
            });
            cboStatus.setSelectedItem(currentStatus);
            cboStatus.setFont(UITheme.FONT_BODY);
            cboStatus.setBackground(UITheme.CARD_WHITE);

            JPanel panel = new JPanel(new GridBagLayout());
            panel.setBackground(UITheme.BG_CREAM);
            panel.setBorder(new EmptyBorder(10, 12, 10, 12));

            GridBagConstraints g = new GridBagConstraints();
            g.fill = GridBagConstraints.HORIZONTAL;
            g.weightx = 1.0;
            g.insets = new Insets(4, 2, 4, 2);

            g.gridx = 0; g.gridy = 0; panel.add(makeInfoLabel("Mã Ticket: #" + ticketId), g);
            g.gridy = 1; panel.add(makeInfoLabel("Trạng thái hiện tại: " + currentStatus), g);
            g.gridy = 2; g.insets = new Insets(10, 2, 4, 2);
            JLabel lblNew = new JLabel("Chọn trạng thái mới:");
            lblNew.setFont(UITheme.FONT_BOLD);
            lblNew.setForeground(UITheme.PRIMARY_DARK);
            panel.add(lblNew, g);
            g.gridy = 3; g.insets = new Insets(2, 2, 4, 2); panel.add(cboStatus, g);

            int option = JOptionPane.showConfirmDialog(
                    this,
                    panel,
                    "Cập nhật trạng thái Ticket #" + ticketId,
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE
            );

            if (option != JOptionPane.OK_OPTION) {
                return;
            }

            String newStatus = (String) cboStatus.getSelectedItem();
            if (currentStatus.equals(newStatus)) {
                return;
            }

            SocketService.updateStatus(ticketId, newStatus);
            JOptionPane.showMessageDialog(this, "Cập nhật trạng thái thành công!");
            refreshAll();

        } catch (Exception e) {
            showError(e);
        }
    }

    private JLabel makeInfoLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(UITheme.FONT_BODY);
        lbl.setForeground(UITheme.TEXT_DARK);
        return lbl;
    }

    // ==================== THONG KE ====================
    private void refreshStats() {
        try {
            JsonObject stats = SocketService.getStatistics();

            lblStatTotal.setText(SocketService.getText(stats, "total_tickets"));
            lblStatOpen.setText(SocketService.getText(stats, "open_tickets"));
            lblStatProgress.setText(SocketService.getText(stats, "in_progress_tickets"));
            lblStatResolved.setText(SocketService.getText(stats, "resolved_tickets"));
            lblStatClosed.setText(SocketService.getText(stats, "closed_tickets"));

            String average = "Chưa có dữ liệu";
            JsonElement avg = stats.get("avg_resolution_minutes");
            if (avg != null && !avg.isJsonNull()) {
                double minutes = avg.getAsDouble();
                average = String.format(Locale.US, "%.2f phút (%.2f giờ)", minutes, minutes / 60.0);
            }
            lblStatAvg.setText(average);

        } catch (Exception e) {
            lblStatAvg.setText("Không thể tải thống kê!");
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

        public StaffItem(int id, String username, String fullName) {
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