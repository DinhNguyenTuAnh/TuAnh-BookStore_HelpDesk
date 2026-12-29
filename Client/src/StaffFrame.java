import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashMap;
import java.util.Map;

import com.google.gson.*;

public class StaffFrame extends JFrame {

    private final String username;
    private final DefaultTableModel model;
    private final JTable table;

    private final JLabel lblTotalCount = new JLabel("0");
    private final JLabel lblOpenCount = new JLabel("0");
    private final JLabel lblProgressCount = new JLabel("0");
    private final JLabel lblResolvedCount = new JLabel("0");

    private final Map<Integer, String> categories = new HashMap<>();

    public StaffFrame(String username, String fullName) {
        this.username = username;

        setTitle("Nhân viên hỗ trợ - " + fullName + " | Bookstore Help Desk");
        setSize(1080, 640);
        setMinimumSize(new Dimension(920, 540));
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
                "Bookstore Help Desk — Nhân viên",
                "Nhân viên hỗ trợ: " + fullName + " (" + username + ")",
                btnLogout
        );
        root.add(header, BorderLayout.NORTH);

        // ==================== MAIN CONTENT ====================
        JPanel content = new JPanel(new BorderLayout(0, 16));
        content.setBackground(UITheme.BG_CREAM);
        content.setBorder(new EmptyBorder(18, 22, 20, 22));

        // 1. 4 the thong ke nhanh (Stat Cards)
        JPanel statsRow = new JPanel(new GridLayout(1, 4, 14, 0));
        statsRow.setOpaque(false);
        statsRow.add(createStatCard("Tổng Ticket", lblTotalCount, UITheme.PRIMARY_DARK));
        statsRow.add(createStatCard("Chờ xử lý (OPEN)", lblOpenCount, UITheme.PRIMARY_BROWN));
        statsRow.add(createStatCard("Đang xử lý", lblProgressCount, UITheme.ACCENT_AMBER));
        statsRow.add(createStatCard("Đã giải quyết / Đóng", lblResolvedCount, UITheme.ACCENT_GREEN));
        content.add(statsRow, BorderLayout.NORTH);

        // 2. Card trang chua thanh cong cu + bang Ticket
        JPanel tableCard = UITheme.createCardPanel();
        tableCard.setLayout(new BorderLayout(0, 12));

        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);

        JLabel lblTableTitle = new JLabel("Danh sách yêu cầu cần hỗ trợ");
        lblTableTitle.setFont(new Font("Serif", Font.BOLD, 18));
        lblTableTitle.setForeground(UITheme.PRIMARY_DARK);
        toolbar.add(lblTableTitle, BorderLayout.WEST);

        JPanel btnGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnGroup.setOpaque(false);

        JButton btnRefresh = UITheme.secondaryButton("Làm mới");
        JButton btnChat = UITheme.brownButton("Chat với khách");
        JButton btnUpdate = UITheme.primaryButton("Cập nhật trạng thái");

        btnGroup.add(btnRefresh);
        btnGroup.add(btnChat);
        btnGroup.add(btnUpdate);
        toolbar.add(btnGroup, BorderLayout.EAST);

        tableCard.add(toolbar, BorderLayout.NORTH);

        // Bang Ticket
        model = new DefaultTableModel(
                new String[]{
                        "Mã Ticket",
                        "Khách hàng",
                        "Danh mục",
                        "Tiêu đề",
                        "Ưu tiên",
                        "Trạng thái",
                        "Ngày tạo",
                        "Ngày giải quyết"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        table = new JTable(model);
        UITheme.styleTable(table);
        table.setRowHeight(34);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        int[] colWidths = {75, 90, 120, 240, 85, 115, 145, 145};
        for (int i = 0; i < colWidths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(colWidths[i]);
        }

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(1).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(4).setCellRenderer(new PriorityCellRenderer());
        table.getColumnModel().getColumn(5).setCellRenderer(new StatusCellRenderer());

        // Nhap dup chuot de mo chat voi khach
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                    openChat();
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(new LineBorder(UITheme.BORDER_SOFT, 1));
        scrollPane.getViewport().setBackground(UITheme.CARD_WHITE);
        tableCard.add(scrollPane, BorderLayout.CENTER);

        JLabel lblHint = new JLabel("Mẹo: Nhấp đúp vào một Ticket trong bảng để mở khung chat trao đổi với khách hàng.");
        lblHint.setFont(UITheme.FONT_SMALL);
        lblHint.setForeground(UITheme.TEXT_MUTED);
        tableCard.add(lblHint, BorderLayout.SOUTH);

        content.add(tableCard, BorderLayout.CENTER);
        root.add(content, BorderLayout.CENTER);

        setContentPane(root);

        // ==================== EVENTS ====================
        btnRefresh.addActionListener(e -> loadTickets());
        btnChat.addActionListener(e -> openChat());
        btnUpdate.addActionListener(e -> updateStatus());

        loadTickets();
    }

    // ==================== STAT CARD HELPER ====================
    private JPanel createStatCard(String label, JLabel valueLabel, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout(0, 6));
        card.setBackground(UITheme.CARD_WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, accentColor),
                BorderFactory.createCompoundBorder(
                        new LineBorder(UITheme.BORDER_SOFT, 1),
                        new EmptyBorder(12, 16, 12, 16)
                )
        ));

        JLabel lblTitle = new JLabel(label);
        lblTitle.setFont(UITheme.FONT_SMALL);
        lblTitle.setForeground(UITheme.TEXT_MUTED);

        valueLabel.setFont(new Font("Serif", Font.BOLD, 24));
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
                    case "URGENT":
                        setForeground(UITheme.DANGER_RED);
                        break;
                    case "HIGH":
                        setForeground(UITheme.ACCENT_AMBER);
                        break;
                    case "MEDIUM":
                        setForeground(UITheme.PRIMARY_BROWN);
                        break;
                    default:
                        setForeground(UITheme.TEXT_MUTED);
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

    // ==================== LOAD DANH MUC ====================
    private void loadCategories() throws Exception {
        JsonArray result = SocketService.getCategories();
        categories.clear();
        for (JsonElement element : result) {
            JsonObject category = element.getAsJsonObject();
            int id = category.get("category_id").getAsInt();
            String name = category.get("category_name").getAsString();
            categories.put(id, name);
        }
    }

    // ==================== LOAD TICKET ====================
    private void loadTickets() {
        try {
            loadCategories();
            JsonArray tickets = SocketService.getTickets();
            model.setRowCount(0);

            int total = 0;
            int openCount = 0;
            int progressCount = 0;
            int resolvedCount = 0;

            for (JsonElement element : tickets) {
                JsonObject ticket = element.getAsJsonObject();
                int ticketId = ticket.get("ticket_id").getAsInt();
                int categoryId = ticket.get("category_id").getAsInt();
                String categoryName = categories.getOrDefault(categoryId, "Danh mục #" + categoryId);
                String customerId = SocketService.getText(ticket, "customer_id");
                String status = SocketService.getText(ticket, "status");
                String resolvedAt = SocketService.getText(ticket, "resolved_at");

                total++;
                String upperStatus = status.toUpperCase();
                if (upperStatus.contains("RESOLVED") || upperStatus.contains("CLOSED")) {
                    resolvedCount++;
                } else if (upperStatus.contains("PROGRESS")) {
                    progressCount++;
                } else {
                    openCount++;
                }

                model.addRow(new Object[]{
                        ticketId,
                        "KH #" + customerId,
                        categoryName,
                        SocketService.getText(ticket, "title"),
                        SocketService.getText(ticket, "priority"),
                        status,
                        SocketService.getText(ticket, "created_at"),
                        resolvedAt.isEmpty() ? "Chưa giải quyết" : resolvedAt
                });
            }

            lblTotalCount.setText(String.valueOf(total));
            lblOpenCount.setText(String.valueOf(openCount));
            lblProgressCount.setText(String.valueOf(progressCount));
            lblResolvedCount.setText(String.valueOf(resolvedCount));

        } catch (Exception e) {
            showError(e);
        }
    }

    // ==================== CHON TICKET ====================
    private int getSelectedTicketId() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một Ticket!");
            return -1;
        }
        row = table.convertRowIndexToModel(row);
        return Integer.parseInt(model.getValueAt(row, 0).toString());
    }

    // ==================== CHAT VOI KHACH HANG ====================
    private void openChat() {
        int ticketId = getSelectedTicketId();
        if (ticketId <= 0) {
            return;
        }
        try {
            new TicketChatDialog(this, ticketId, username).setVisible(true);
            loadTickets();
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
            g.gridy = 1; panel.add(makeInfoLabel("Tiêu đề: " + SocketService.getText(ticket, "title")), g);
            g.gridy = 2; panel.add(makeInfoLabel("Trạng thái hiện tại: " + currentStatus), g);
            g.gridy = 3; g.insets = new Insets(10, 2, 4, 2);
            JLabel lblNew = new JLabel("Chọn trạng thái mới:");
            lblNew.setFont(UITheme.FONT_BOLD);
            lblNew.setForeground(UITheme.PRIMARY_DARK);
            panel.add(lblNew, g);
            g.gridy = 4; g.insets = new Insets(2, 2, 4, 2); panel.add(cboStatus, g);

            int option = JOptionPane.showConfirmDialog(
                    this,
                    panel,
                    "Cập nhật Ticket #" + ticketId,
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE
            );

            if (option != JOptionPane.OK_OPTION) {
                return;
            }

            String newStatus = (String) cboStatus.getSelectedItem();
            if (currentStatus.equals(newStatus)) {
                JOptionPane.showMessageDialog(this, "Trạng thái chưa thay đổi!");
                return;
            }

            SocketService.updateStatus(ticketId, newStatus);
            JOptionPane.showMessageDialog(this, "Cập nhật trạng thái thành công!");
            loadTickets();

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

    // ==================== THONG BAO LOI ====================
    private void showError(Exception e) {
        JOptionPane.showMessageDialog(
                this,
                "Lỗi: " + e.getMessage(),
                "Thông báo",
                JOptionPane.ERROR_MESSAGE
        );
    }
}