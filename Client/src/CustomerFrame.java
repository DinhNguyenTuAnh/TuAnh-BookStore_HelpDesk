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

public class CustomerFrame extends JFrame {

    private final String username;
    private final DefaultTableModel model;
    private final JTable table;

    private final JLabel lblTotalCount = new JLabel("0");
    private final JLabel lblActiveCount = new JLabel("0");
    private final JLabel lblResolvedCount = new JLabel("0");

    private final Map<Integer, String> categories = new HashMap<>();

    public CustomerFrame(String username, String fullName) {
        this.username = username;

        setTitle("Khách hàng - " + fullName + " | Bookstore Help Desk");
        setSize(1020, 620);
        setMinimumSize(new Dimension(880, 520));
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
                "Bookstore Help Desk",
                "Xin chào độc giả: " + fullName + " (" + username + ")",
                btnLogout
        );
        root.add(header, BorderLayout.NORTH);

        // ==================== MAIN CONTENT ====================
        JPanel content = new JPanel(new BorderLayout(0, 16));
        content.setBackground(UITheme.BG_CREAM);
        content.setBorder(new EmptyBorder(18, 22, 20, 22));

        // 1. 3 the thong ke nhanh (Stat Cards)
        JPanel statsRow = new JPanel(new GridLayout(1, 3, 14, 0));
        statsRow.setOpaque(false);
        statsRow.add(createStatCard("Tổng yêu cầu", lblTotalCount, UITheme.PRIMARY_BROWN));
        statsRow.add(createStatCard("Đang mở / xử lý", lblActiveCount, UITheme.ACCENT_AMBER));
        statsRow.add(createStatCard("Đã giải quyết", lblResolvedCount, UITheme.ACCENT_GREEN));
        content.add(statsRow, BorderLayout.NORTH);

        // 2. Card trang chua thanh cong cu + bang Ticket
        JPanel tableCard = UITheme.createCardPanel();
        tableCard.setLayout(new BorderLayout(0, 12));

        // Thanh cong cu tren bang
        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);

        JLabel lblTableTitle = new JLabel("Danh sách yêu cầu hỗ trợ của bạn");
        lblTableTitle.setFont(new Font("Serif", Font.BOLD, 18));
        lblTableTitle.setForeground(UITheme.PRIMARY_DARK);
        toolbar.add(lblTableTitle, BorderLayout.WEST);

        JPanel btnGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnGroup.setOpaque(false);

        JButton btnRefresh = UITheme.secondaryButton("Làm mới");
        JButton btnChat = UITheme.brownButton("Xem chi tiết / Chat");
        JButton btnCreate = UITheme.primaryButton("+ Tạo yêu cầu mới");

        btnGroup.add(btnRefresh);
        btnGroup.add(btnChat);
        btnGroup.add(btnCreate);
        toolbar.add(btnGroup, BorderLayout.EAST);

        tableCard.add(toolbar, BorderLayout.NORTH);

        // Bang Ticket
        model = new DefaultTableModel(
                new String[]{
                        "Mã Ticket",
                        "Danh mục",
                        "Tiêu đề",
                        "Ưu tiên",
                        "Trạng thái",
                        "Nhân viên",
                        "Ngày tạo"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        table = new JTable(model);
        UITheme.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(34);

        // Chinh do rong cot cho can doi
        int[] colWidths = {80, 130, 260, 95, 125, 115, 155};
        for (int i = 0; i < colWidths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(colWidths[i]);
        }

        // Can giua cot Ma Ticket & to mau nhe cho cot Uu tien / Trang thai
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(3).setCellRenderer(new PriorityCellRenderer());
        table.getColumnModel().getColumn(4).setCellRenderer(new StatusCellRenderer());

        // Nhap dup chuot vao dong de mo khung chat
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

        // Ghi chu nho duoi bang
        JLabel lblHint = new JLabel("Mẹo: Nhấp đúp vào một yêu cầu trong bảng để mở khung chat trao đổi với nhân viên.");
        lblHint.setFont(UITheme.FONT_SMALL);
        lblHint.setForeground(UITheme.TEXT_MUTED);
        tableCard.add(lblHint, BorderLayout.SOUTH);

        content.add(tableCard, BorderLayout.CENTER);
        root.add(content, BorderLayout.CENTER);

        setContentPane(root);

        // ==================== EVENTS ====================
        btnRefresh.addActionListener(e -> loadTickets());
        btnCreate.addActionListener(e -> openCreateDialog());
        btnChat.addActionListener(e -> openChat());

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
            int active = 0;
            int resolved = 0;

            for (JsonElement element : tickets) {
                JsonObject ticket = element.getAsJsonObject();
                int ticketId = ticket.get("ticket_id").getAsInt();
                int categoryId = ticket.get("category_id").getAsInt();
                String categoryName = categories.getOrDefault(categoryId, "Danh mục " + categoryId);
                String staffId = SocketService.getText(ticket, "staff_id");
                String staff = staffId.isEmpty() ? "Chưa phân công" : "NV #" + staffId;
                String status = SocketService.getText(ticket, "status");

                total++;
                String upperStatus = status.toUpperCase();
                if (upperStatus.contains("RESOLVED") || upperStatus.contains("CLOSED")) {
                    resolved++;
                } else {
                    active++;
                }

                model.addRow(new Object[]{
                        ticketId,
                        categoryName,
                        SocketService.getText(ticket, "title"),
                        SocketService.getText(ticket, "priority"),
                        status,
                        staff,
                        SocketService.getText(ticket, "created_at")
                });
            }

            lblTotalCount.setText(String.valueOf(total));
            lblActiveCount.setText(String.valueOf(active));
            lblResolvedCount.setText(String.valueOf(resolved));

        } catch (Exception e) {
            showError(e);
        }
    }

    // ==================== TAO TICKET ====================
    private void openCreateDialog() {
        try {
            loadCategories();

            JComboBox<CategoryItem> cboCategory = new JComboBox<>();
            for (Map.Entry<Integer, String> entry : categories.entrySet()) {
                cboCategory.addItem(new CategoryItem(entry.getKey(), entry.getValue()));
            }
            cboCategory.setFont(UITheme.FONT_BODY);
            cboCategory.setBackground(UITheme.CARD_WHITE);

            if (cboCategory.getItemCount() == 0) {
                JOptionPane.showMessageDialog(this, "Chưa có danh mục hỗ trợ!");
                return;
            }

            JComboBox<String> cboPriority = new JComboBox<>(new String[]{
                    "LOW", "MEDIUM", "HIGH", "URGENT"
            });
            cboPriority.setSelectedItem("MEDIUM");
            cboPriority.setFont(UITheme.FONT_BODY);
            cboPriority.setBackground(UITheme.CARD_WHITE);

            JTextField txtTitle = new JTextField();
            UITheme.styleTextField(txtTitle);

            JTextArea txtDesc = new JTextArea(5, 28);
            txtDesc.setFont(UITheme.FONT_BODY);
            txtDesc.setForeground(UITheme.TEXT_DARK);
            txtDesc.setLineWrap(true);
            txtDesc.setWrapStyleWord(true);
            txtDesc.setBorder(new EmptyBorder(6, 8, 6, 8));

            JScrollPane descScroll = new JScrollPane(txtDesc);
            descScroll.setBorder(new LineBorder(UITheme.BORDER_SOFT, 1));

            JPanel panel = new JPanel(new GridBagLayout());
            panel.setBackground(UITheme.BG_CREAM);
            panel.setBorder(new EmptyBorder(10, 12, 10, 12));

            GridBagConstraints g = new GridBagConstraints();
            g.fill = GridBagConstraints.HORIZONTAL;
            g.weightx = 1.0;
            g.insets = new Insets(4, 2, 4, 2);

            g.gridx = 0; g.gridy = 0; panel.add(makeFieldLabel("Danh mục hỗ trợ"), g);
            g.gridy = 1; panel.add(cboCategory, g);
            g.gridy = 2; panel.add(makeFieldLabel("Tiêu đề yêu cầu"), g);
            g.gridy = 3; panel.add(txtTitle, g);
            g.gridy = 4; panel.add(makeFieldLabel("Mức độ ưu tiên"), g);
            g.gridy = 5; panel.add(cboPriority, g);
            g.gridy = 6; panel.add(makeFieldLabel("Mô tả chi tiết"), g);
            g.gridy = 7; panel.add(descScroll, g);

            int option = JOptionPane.showConfirmDialog(
                    this,
                    panel,
                    "Tạo yêu cầu hỗ trợ mới",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE
            );

            if (option != JOptionPane.OK_OPTION) {
                return;
            }

            String title = txtTitle.getText().trim();
            String description = txtDesc.getText().trim();

            if (title.isEmpty() || description.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin!");
                return;
            }

            CategoryItem category = (CategoryItem) cboCategory.getSelectedItem();
            String priority = (String) cboPriority.getSelectedItem();

            SocketService.createTicket(category.id, title, description, priority);

            JOptionPane.showMessageDialog(this, "Tạo Ticket thành công!");
            loadTickets();

        } catch (Exception e) {
            showError(e);
        }
    }

    private JLabel makeFieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(UITheme.FONT_BOLD);
        lbl.setForeground(UITheme.TEXT_DARK);
        return lbl;
    }

    // ==================== MO CHAT ====================
    private void openChat() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một Ticket!");
            return;
        }
        try {
            row = table.convertRowIndexToModel(row);
            int ticketId = Integer.parseInt(model.getValueAt(row, 0).toString());
            new TicketChatDialog(this, ticketId, username).setVisible(true);
            loadTickets();
        } catch (Exception e) {
            showError(e);
        }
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

    // ==================== CATEGORY ITEM ====================
    private static class CategoryItem {
        private final int id;
        private final String name;

        public CategoryItem(int id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }
}