import javax.swing.*;
import java.awt.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;

public class TicketChatDialog extends JDialog {
    private final String[] ticket;
    private final String currentUser;
    private final JTextArea chatArea = new JTextArea();

    public TicketChatDialog(JFrame parent, String[] ticket, String currentUser) {
        super(parent, "Chi tiết & Trao đổi - " + ticket[0], true);
        this.ticket = ticket;
        this.currentUser = currentUser;

        setSize(560, 480);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(8, 8));

        JTextArea info = new JTextArea(
                "Mã Ticket: " + ticket[0] + "   |   Trạng thái: " + ticket[6] + "\n" +
                "Danh mục: " + ticket[3] + "\n" +
                "Tiêu đề: " + ticket[4] + "\n" +
                "Mô tả: " + ticket[5] + "\n" +
                "Kết quả giải quyết: " + (ticket[7].isEmpty() ? "(Chưa có)" : ticket[7])
        );
        info.setEditable(false);
        info.setBackground(new Color(245, 247, 250));
        info.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        add(info, BorderLayout.NORTH);

        chatArea.setEditable(false);
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);
        add(new JScrollPane(chatArea), BorderLayout.CENTER);

        JPanel inputPanel = new JPanel(new BorderLayout(6, 6));
        JTextField txtMsg = new JTextField();
        JButton btnSend = new JButton("Gửi");
        inputPanel.setBorder(BorderFactory.createEmptyBorder(6, 8, 8, 8));
        inputPanel.add(txtMsg, BorderLayout.CENTER);
        inputPanel.add(btnSend, BorderLayout.EAST);
        add(inputPanel, BorderLayout.SOUTH);

        Runnable sendAction = () -> {
            String msg = txtMsg.getText().trim();
            if (msg.isEmpty()) return;
            String now = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
            SocketService.MOCK_MESSAGES
                    .computeIfAbsent(ticket[0], k -> new ArrayList<>())
                    .add(new String[]{currentUser, msg, now});
            txtMsg.setText("");
            refreshMessages();
        };

        btnSend.addActionListener(e -> sendAction.run());
        txtMsg.addActionListener(e -> sendAction.run());

        refreshMessages();
    }

    private void refreshMessages() {
        List<String[]> msgs = SocketService.MOCK_MESSAGES.getOrDefault(ticket[0], Collections.emptyList());
        StringBuilder sb = new StringBuilder();
        for (String[] m : msgs) {
            sb.append("[").append(m[2]).append("] ").append(m[0]).append(": ").append(m[1]).append("\n\n");
        }
        chatArea.setText(sb.toString());
    }
}