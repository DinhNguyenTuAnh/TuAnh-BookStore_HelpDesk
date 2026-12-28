import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

import com.google.gson.*;

public class CustomerFrame extends JFrame {

    private final String username;
    private final DefaultTableModel model;
    private final JTable table;

    private final Map<Integer, String> categories =
            new HashMap<>();

    public CustomerFrame(String username, String fullName) {

        this.username = username;

        setTitle("Khách hàng - " + fullName
                + " | Bookstore Help Desk");

        setSize(960, 520);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        // ==================== HEADER ====================

        JPanel top = new JPanel(new BorderLayout());

        top.setBorder(
                BorderFactory.createEmptyBorder(8, 12, 4, 12)
        );

        top.add(
                new JLabel("Xin chào khách hàng: " + fullName),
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

        // ==================== BANG TICKET ====================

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

        table.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        table.setRowHeight(25);

        add(new JScrollPane(table), BorderLayout.CENTER);

        // ==================== BUTTON ====================

        JPanel bottom =
                new JPanel(new FlowLayout(FlowLayout.RIGHT));

        JButton btnCreate =
                new JButton("Tạo yêu cầu mới");

        JButton btnChat =
                new JButton("Xem chi tiết / Chat");

        JButton btnRefresh =
                new JButton("Làm mới");

        bottom.add(btnRefresh);
        bottom.add(btnChat);
        bottom.add(btnCreate);

        add(bottom, BorderLayout.SOUTH);

        btnRefresh.addActionListener(e -> loadTickets());

        btnCreate.addActionListener(e -> openCreateDialog());

        btnChat.addActionListener(e -> openChat());

        loadTickets();
    }

    // ==================== LOAD DANH MUC ====================

    private void loadCategories() throws Exception {

        JsonArray result = SocketService.getCategories();

        categories.clear();

        for (JsonElement element : result) {

            JsonObject category = element.getAsJsonObject();

            int id = category.get("category_id").getAsInt();

            String name =
                    category.get("category_name").getAsString();

            categories.put(id, name);
        }
    }

    // ==================== LOAD TICKET ====================

    private void loadTickets() {

        try {

            loadCategories();

            JsonArray tickets = SocketService.getTickets();

            model.setRowCount(0);

            for (JsonElement element : tickets) {

                JsonObject ticket = element.getAsJsonObject();

                int ticketId =
                        ticket.get("ticket_id").getAsInt();

                int categoryId =
                        ticket.get("category_id").getAsInt();

                String categoryName =
                        categories.getOrDefault(
                                categoryId,
                                "Danh mục " + categoryId
                        );

                String staffId =
                        SocketService.getText(ticket, "staff_id");

                String staff = staffId.isEmpty()
                        ? "Chưa phân công"
                        : "NV #" + staffId;

                model.addRow(new Object[]{

                        ticketId,

                        categoryName,

                        SocketService.getText(ticket, "title"),

                        SocketService.getText(ticket, "priority"),

                        SocketService.getText(ticket, "status"),

                        staff,

                        SocketService.getText(ticket, "created_at")
                });
            }

        } catch (Exception e) {

            showError(e);
        }
    }

    // ==================== TAO TICKET ====================

    private void openCreateDialog() {

        try {

            loadCategories();

            JComboBox<CategoryItem> cboCategory =
                    new JComboBox<>();

            for (Map.Entry<Integer, String> entry
                    : categories.entrySet()) {

                cboCategory.addItem(
                        new CategoryItem(
                                entry.getKey(),
                                entry.getValue()
                        )
                );
            }

            if (cboCategory.getItemCount() == 0) {

                JOptionPane.showMessageDialog(
                        this, "Chưa có danh mục hỗ trợ!"
                );

                return;
            }

            JComboBox<String> cboPriority =
                    new JComboBox<>(new String[]{
                            "LOW",
                            "MEDIUM",
                            "HIGH",
                            "URGENT"
                    });

            cboPriority.setSelectedItem("MEDIUM");

            JTextField txtTitle = new JTextField();

            JTextArea txtDesc = new JTextArea(5, 24);

            txtDesc.setLineWrap(true);
            txtDesc.setWrapStyleWord(true);

            JPanel panel =
                    new JPanel(new GridLayout(0, 1, 4, 4));

            panel.add(new JLabel("Danh mục hỗ trợ:"));
            panel.add(cboCategory);

            panel.add(new JLabel("Tiêu đề:"));
            panel.add(txtTitle);

            panel.add(new JLabel("Mức độ ưu tiên:"));
            panel.add(cboPriority);

            panel.add(new JLabel("Mô tả chi tiết:"));
            panel.add(new JScrollPane(txtDesc));

            int option = JOptionPane.showConfirmDialog(
                    this,
                    panel,
                    "Tạo Ticket hỗ trợ",
                    JOptionPane.OK_CANCEL_OPTION
            );

            if (option != JOptionPane.OK_OPTION) {
                return;
            }

            String title = txtTitle.getText().trim();

            String description = txtDesc.getText().trim();

            if (title.isEmpty() || description.isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Vui lòng nhập đầy đủ thông tin!"
                );

                return;
            }

            CategoryItem category =
                    (CategoryItem) cboCategory.getSelectedItem();

            String priority =
                    (String) cboPriority.getSelectedItem();

            SocketService.createTicket(
                    category.id,
                    title,
                    description,
                    priority
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Tạo Ticket thành công!"
            );

            loadTickets();

        } catch (Exception e) {

            showError(e);
        }
    }

    // ==================== MO CHAT ====================

    private void openChat() {

        int row = table.getSelectedRow();

        if (row < 0) {

            JOptionPane.showMessageDialog(
                    this,
                    "Vui lòng chọn một Ticket!"
            );

            return;
        }

        try {

            row = table.convertRowIndexToModel(row);

            int ticketId = Integer.parseInt(
                    model.getValueAt(row, 0).toString()
            );

            new TicketChatDialog(
                    this,
                    ticketId,
                    username
            ).setVisible(true);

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
