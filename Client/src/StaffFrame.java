import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class StaffFrame extends JFrame {
    private final String username;
    private final DefaultTableModel model;
    private final JTable table;

    public StaffFrame(String username, String fullName) {
        this.username = username;
        setTitle("Nhân viên hỗ trợ - " + fullName + " | Bookstore Help Desk");
        setSize(900, 520);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        JPanel top = new JPanel(new BorderLayout());
        top.setBorder(BorderFactory.createEmptyBorder(8, 12, 4, 12));
        top.add(new JLabel("Nhân viên: " + fullName), BorderLayout.WEST);
        JButton btnLogout = new JButton("Đăng xuất");
        btnLogout.addActionListener(e -> { dispose(); new LoginRegisterFrame().setVisible(true); });
        top.add(btnLogout, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        model = new DefaultTableModel(new String[]{"Mã Ticket", "Khách hàng", "Danh mục", "Tiêu đề", "Trạng thái", "Kết quả"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnRefresh = new JButton("Làm mới");
        JButton btnChat = new JButton("Chat với khách");
        JButton btnUpdate = new JButton("Cập nhật trạng thái / Kết quả");
        bottom.add(btnRefresh);
        bottom.add(btnChat);
        bottom.add(btnUpdate);
        add(bottom, BorderLayout.SOUTH);

        btnRefresh.addActionListener(e -> loadTickets());
        btnChat.addActionListener(e -> openChat());
        btnUpdate.addActionListener(e -> updateStatus());

        loadTickets();
    }

    private void loadTickets() {
        model.setRowCount(0);
        for (String[] t : SocketService.MOCK_TICKETS) {
            if (t[2].equalsIgnoreCase(username)) {
                model.addRow(new Object[]{t[0], t[1], t[3], t[4], t[6], t[7]});
            }
        }
    }

    private String[] getSelectedTicket() {
        int row = table.getSelectedRow();
        if (row < 0) return null;
        String id = (String) model.getValueAt(row, 0);
        for (String[] t : SocketService.MOCK_TICKETS) {
            if (t[0].equals(id)) return t;
        }
        return null;
    }

    private void openChat() {
        String[] t = getSelectedTicket();
        if (t == null) { JOptionPane.showMessageDialog(this, "Chọn 1 Ticket!"); return; }
        new TicketChatDialog(this, t, username).setVisible(true);
    }

    private void updateStatus() {
        String[] t = getSelectedTicket();
        if (t == null) { JOptionPane.showMessageDialog(this, "Chọn 1 Ticket!"); return; }

        JComboBox<String> cboStatus = new JComboBox<>(new String[]{"OPEN", "IN_PROGRESS", "PENDING", "RESOLVED", "CLOSED"});
        cboStatus.setSelectedItem(t[6]);
        JTextArea txtRes = new JTextArea(t[7], 3, 22);

        JPanel p = new JPanel(new GridLayout(0, 1, 4, 4));
        p.add(new JLabel("Trạng thái xử lý:"));
        p.add(cboStatus);
        p.add(new JLabel("Kết quả giải quyết:"));
        p.add(new JScrollPane(txtRes));

        if (JOptionPane.showConfirmDialog(this, p, "Cập nhật " + t[0], JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            t[6] = (String) cboStatus.getSelectedItem();
            t[7] = txtRes.getText().trim();
            loadTickets();
        }
    }
}