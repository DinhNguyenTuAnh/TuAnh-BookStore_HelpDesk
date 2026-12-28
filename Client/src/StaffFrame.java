import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

import com.google.gson.*;

public class StaffFrame extends JFrame {

    private final String username;
    private final DefaultTableModel model;
    private final JTable table;

    private final Map<Integer, String> categories =
            new HashMap<>();

    public StaffFrame(String username, String fullName) {

        this.username = username;

        setTitle("Nhân viên hỗ trợ - " + fullName
                + " | Bookstore Help Desk");

        setSize(1000, 520);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        // ==================== HEADER ====================

        JPanel top = new JPanel(new BorderLayout());

        top.setBorder(
                BorderFactory.createEmptyBorder(8, 12, 4, 12)
        );

        top.add(
                new JLabel("Nhân viên: " + fullName),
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

        table.setRowHeight(25);

        table.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        add(new JScrollPane(table), BorderLayout.CENTER);

        // ==================== BUTTON ====================

        JPanel bottom = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        JButton btnRefresh = new JButton("Làm mới");

        JButton btnChat = new JButton("Chat với khách");

        JButton btnUpdate = new JButton("Cập nhật trạng thái");

        bottom.add(btnRefresh);
        bottom.add(btnChat);
        bottom.add(btnUpdate);

        add(bottom, BorderLayout.SOUTH);

        btnRefresh.addActionListener(e -> loadTickets());

        btnChat.addActionListener(e -> openChat());

        btnUpdate.addActionListener(e -> updateStatus());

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
                                "Danh mục #" + categoryId
                        );

                String customerId =
                        SocketService.getText(
                                ticket, "customer_id"
                        );

                String resolvedAt =
                        SocketService.getText(
                                ticket, "resolved_at"
                        );

                model.addRow(new Object[]{

                        ticketId,

                        "KH #" + customerId,

                        categoryName,

                        SocketService.getText(ticket, "title"),

                        SocketService.getText(ticket, "priority"),

                        SocketService.getText(ticket, "status"),

                        SocketService.getText(ticket, "created_at"),

                        resolvedAt.isEmpty()
                                ? "Chưa giải quyết"
                                : resolvedAt
                });
            }

        } catch (Exception e) {

            showError(e);
        }
    }

    // ==================== CHON TICKET ====================

    private int getSelectedTicketId() {

        int row = table.getSelectedRow();

        if (row < 0) {

            JOptionPane.showMessageDialog(
                    this,
                    "Vui lòng chọn một Ticket!"
            );

            return -1;
        }

        row = table.convertRowIndexToModel(row);

        return Integer.parseInt(
                model.getValueAt(row, 0).toString()
        );
    }

    // ==================== CHAT VOI KHACH HANG ====================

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
                            "Tiêu đề: "
                            + SocketService.getText(ticket, "title")
                    )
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
                    "Cập nhật Ticket #" + ticketId,
                    JOptionPane.OK_CANCEL_OPTION
            );

            if (option != JOptionPane.OK_OPTION) {
                return;
            }

            String newStatus =
                    (String) cboStatus.getSelectedItem();

            if (currentStatus.equals(newStatus)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Trạng thái chưa thay đổi!"
                );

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
}
