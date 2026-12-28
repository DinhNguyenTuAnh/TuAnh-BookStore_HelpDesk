import javax.swing.*;
import java.awt.*;

import com.google.gson.*;

public class TicketChatDialog extends JDialog {

    private final int ticketId;

    private final JTextArea infoArea = new JTextArea();

    private final JTextArea chatArea = new JTextArea();

    private final JTextField txtMsg = new JTextField();

    private final JButton btnSend = new JButton("Gửi");

    
    // ==================== CONSTRUCTOR ====================

    public TicketChatDialog(
            JFrame parent,
            int ticketId,
            String currentUser) {

        super(
                parent,
                "Chi tiết & Trao đổi - Ticket #" + ticketId,
                true
        );

        this.ticketId = ticketId;

        setSize(620, 520);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        // ==================== THONG TIN TICKET ====================

        infoArea.setEditable(false);
        infoArea.setLineWrap(true);
        infoArea.setWrapStyleWord(true);
        infoArea.setRows(8);

        infoArea.setBackground(new Color(245, 247, 250));

        infoArea.setBorder(
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        );

        add(new JScrollPane(infoArea), BorderLayout.NORTH);

        // ==================== KHUNG CHAT ====================

        chatArea.setEditable(false);
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);

        add(new JScrollPane(chatArea), BorderLayout.CENTER);

        // ==================== NHAP TIN NHAN ====================

        JPanel inputPanel = new JPanel(
                new BorderLayout(6, 6)
        );

        JButton btnRefresh = new JButton("Làm mới");

        JPanel buttons = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 4, 0)
        );

        buttons.add(btnRefresh);
        buttons.add(btnSend);

        inputPanel.setBorder(
                BorderFactory.createEmptyBorder(6, 8, 8, 8)
        );

        inputPanel.add(txtMsg, BorderLayout.CENTER);

        inputPanel.add(buttons, BorderLayout.EAST);

        add(inputPanel, BorderLayout.SOUTH);

        btnSend.addActionListener(e -> sendMessage());

        txtMsg.addActionListener(e -> sendMessage());

        btnRefresh.addActionListener(e -> {

            loadTicketDetail();

            refreshMessages();
        });

        if (ticketId <= 0) {

    infoArea.setText("Mã Ticket không hợp lệ!");

    btnSend.setEnabled(false);
    btnRefresh.setEnabled(false);
    txtMsg.setEnabled(false);

    return;
}

        loadTicketDetail();

        refreshMessages();
    }

    // ==================== LOAD CHI TIET ====================

    private void loadTicketDetail() {

        try {

            JsonObject ticket =
                    SocketService.getTicketDetail(ticketId);

            String status =
                    SocketService.getText(ticket, "status");

            String resolvedAt =
                    SocketService.getText(ticket, "resolved_at");

            String categoryId =
                    SocketService.getText(ticket, "category_id");

            String categoryName = "Danh mục #" + categoryId;

            JsonArray categories =
                    SocketService.getCategories();

            for (JsonElement element : categories) {

                JsonObject category = element.getAsJsonObject();

                if (SocketService.getText(
                        category, "category_id"
                ).equals(categoryId)) {

                    categoryName = SocketService.getText(
                            category, "category_name"
                    );

                    break;
                }
            }

            infoArea.setText(

                    "Mã Ticket: " + ticketId

                    + "\nDanh mục: " + categoryName

                    + "\nTiêu đề: "
                    + SocketService.getText(ticket, "title")

                    + "\nMô tả: "
                    + SocketService.getText(ticket, "description")

                    + "\nMức độ ưu tiên: "
                    + SocketService.getText(ticket, "priority")

                    + "\nTrạng thái: " + status

                    + "\nNgày tạo: "
                    + SocketService.getText(ticket, "created_at")

                    + "\nThời gian giải quyết: "
                    + (resolvedAt.isEmpty()
                        ? "Chưa giải quyết"
                        : resolvedAt)
            );

            boolean closed = "CLOSED".equalsIgnoreCase(status);

            btnSend.setEnabled(!closed);

            txtMsg.setEnabled(!closed);

            infoArea.setCaretPosition(0);

        } catch (Exception e) {

            btnSend.setEnabled(false);
            txtMsg.setEnabled(false);

            showError(e);
        }
    }

    // ==================== GUI TIN NHAN ====================

    private void sendMessage() {

        String message = txtMsg.getText().trim();

        if (message.isEmpty()) {
            return;
        }

        try {

            SocketService.sendMessage(ticketId, message);

            txtMsg.setText("");

            refreshMessages();

        } catch (Exception e) {

            showError(e);
        }
    }

    // ==================== LOAD TIN NHAN ====================

    private void refreshMessages() {

        try {

            JsonArray messages =
                    SocketService.getMessages(ticketId);

            StringBuilder sb = new StringBuilder();

            for (JsonElement element : messages) {

                JsonObject message =
                        element.getAsJsonObject();

                String senderId =
                        SocketService.getText(
                                message, "sender_id"
                        );

                String content =
                        SocketService.getText(
                                message, "message_content"
                        );

                String time =
                        SocketService.getText(
                                message, "sent_at"
                        );

                sb.append("[")
                        .append(time)
                        .append("] Người dùng #")
                        .append(senderId)
                        .append(":\n")
                        .append(content)
                        .append("\n\n");
            }

            chatArea.setText(sb.toString());

            chatArea.setCaretPosition(
                    chatArea.getDocument().getLength()
            );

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
