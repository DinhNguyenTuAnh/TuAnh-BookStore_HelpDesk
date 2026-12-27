import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class CustomerFrame extends JFrame {
    private final String username;
    private final DefaultTableModel model;
    private final JTable table;

    public CustomerFrame(String username, String fullName) {
        this.username = username;
        setTitle("Khách hàng - " + fullName + " | Bookstore Help Desk");
        setSize(860, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        JPanel top = new JPanel(new BorderLayout());
        top.setBorder(BorderFactory.createEmptyBorder(8, 12, 4, 12));
        top.add(new JLabel("Xin chào khách hàng: " + fullName), BorderLayout.WEST);
        JButton btnLogout = new JButton("Đăng xuất");
        btnLogout.addActionListener(e -> { dispose(); new LoginRegisterFrame().setVisible(true); });
        top.add(btnLogout, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        model = new DefaultTableModel(new String[]{"Mã Ticket", "Danh mục", "Tiêu đề", "Trạng thái", "Nhân viên", "Kết quả"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnCreate = new JButton("Tạo yêu cầu mới");
        JButton btnChat = new JButton("Xem chi tiết / Chat");
        JButton btnRefresh = new JButton("Làm mới");
        bottom.add(btnRefresh);
        bottom.add(btnChat);
        bottom.add(btnCreate);
        add(bottom, BorderLayout.SOUTH);

        btnRefresh.addActionListener(e -> loadTickets());
        btnCreate.addActionListener(e -> openCreateDialog());
        btnChat.addActionListener(e -> openChat());

        loadTickets();
    }

    private void loadTickets() {
        model.setRowCount(0);
        for (String[] t : SocketService.MOCK_TICKETS) {
            if (t[1].equalsIgnoreCase(username)) {
                model.addRow(new Object[]{t[0], t[3], t[4], t[6], t[2].isEmpty() ? "Chưa phân công" : t[2], t[7]});
            }
        }
    }

    private void openCreateDialog() {
        JComboBox<String> cboCat = new JComboBox<>(SocketService.MOCK_CATEGORIES.toArray(new String[0]));
        JTextField txtTitle = new JTextField();
        JTextArea txtDesc = new JTextArea(4, 24);

        JPanel p = new JPanel(new GridLayout(0, 1, 4, 4));
        p.add(new JLabel("Danh mục hỗ trợ:"));
        p.add(cboCat);
        p.add(new JLabel("Tiêu đề:"));
        p.add(txtTitle);
        p.add(new JLabel("Mô tả chi tiết:"));
        p.add(new JScrollPane(txtDesc));

        int ok = JOptionPane.showConfirmDialog(this, p, "Tạo Ticket hỗ trợ", JOptionPane.OK_CANCEL_OPTION);
        if (ok == JOptionPane.OK_OPTION && !txtTitle.getText().trim().isEmpty()) {
            String id = String.format("T%03d", SocketService.MOCK_TICKETS.size() + 1);
            String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
            SocketService.MOCK_TICKETS.add(new String[]{
                    id, username, "", (String) cboCat.getSelectedItem(),
                    txtTitle.getText().trim(), txtDesc.getText().trim(), "OPEN", "", now
            });
            loadTickets();
        }
    }

    private void openChat() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn 1 Ticket!");
            return;
        }
        String id = (String) model.getValueAt(row, 0);
        for (String[] t : SocketService.MOCK_TICKETS) {
            if (t[0].equals(id)) {
                new TicketChatDialog(this, t, username).setVisible(true);
                loadTickets();
                return;
            }
        }
    }
}