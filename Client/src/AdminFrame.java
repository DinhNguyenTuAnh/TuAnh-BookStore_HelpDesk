import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.*;

public class AdminFrame extends JFrame {
    private DefaultTableModel ticketModel, userModel, catModel;
    private JLabel lblStats;

    public AdminFrame(String username, String fullName) {
        setTitle("Admin - " + fullName + " | Bookstore Help Desk");
        setSize(960, 560);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel top = new JPanel(new BorderLayout());
        top.setBorder(BorderFactory.createEmptyBorder(8, 12, 4, 12));
        top.add(new JLabel("Quản trị viên: " + fullName), BorderLayout.WEST);
        JButton btnLogout = new JButton("Đăng xuất");
        btnLogout.addActionListener(e -> { dispose(); new LoginRegisterFrame().setVisible(true); });
        top.add(btnLogout, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Toàn bộ Ticket & Phân công", buildTicketsTab());
        tabs.addTab("Quản lý Tài khoản", buildUsersTab());
        tabs.addTab("Quản lý Danh mục", buildCategoriesTab());
        tabs.addTab("Thống kê", buildStatsTab());
        tabs.addChangeListener(e -> refreshStats());
        add(tabs, BorderLayout.CENTER);

        loadTickets(); loadUsers(); loadCategories(); refreshStats();
    }

    private JPanel buildTicketsTab() {
        JPanel p = new JPanel(new BorderLayout());
        ticketModel = new DefaultTableModel(new String[]{"Mã", "Khách", "Nhân viên", "Danh mục", "Tiêu đề", "Trạng thái"}, 0);
        JTable tbl = new JTable(ticketModel);
        p.add(new JScrollPane(tbl), BorderLayout.CENTER);

        JButton btnAssign = new JButton("Phân công cho Staff");
        btnAssign.addActionListener(e -> {
            int r = tbl.getSelectedRow();
            if (r < 0) return;
            String id = (String) ticketModel.getValueAt(r, 0);
            String staff = JOptionPane.showInputDialog(this, "Nhập username Staff (ví dụ: nhanvien):", "nhanvien");
            if (staff != null && !staff.trim().isEmpty()) {
                for (String[] t : SocketService.MOCK_TICKETS) {
                    if (t[0].equals(id)) { t[2] = staff.trim(); if ("OPEN".equals(t[6])) t[6] = "IN_PROGRESS"; }
                }
                loadTickets(); refreshStats();
            }
        });
        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        south.add(btnAssign);
        p.add(south, BorderLayout.SOUTH);
        return p;
    }

    private JPanel buildUsersTab() {
        JPanel p = new JPanel(new BorderLayout());
        userModel = new DefaultTableModel(new String[]{"ID", "Username", "Họ tên", "Vai trò"}, 0);
        p.add(new JScrollPane(new JTable(userModel)), BorderLayout.CENTER);

        JButton btnAdd = new JButton("Thêm tài khoản");
        btnAdd.addActionListener(e -> {
            JTextField u = new JTextField(), n = new JTextField(), pw = new JTextField("123");
            JComboBox<String> r = new JComboBox<>(new String[]{"CUSTOMER", "STAFF", "ADMIN"});
            JPanel fp = new JPanel(new GridLayout(0, 1));
            fp.add(new JLabel("Username:")); fp.add(u);
            fp.add(new JLabel("Họ tên:")); fp.add(n);
            fp.add(new JLabel("Mật khẩu:")); fp.add(pw);
            fp.add(new JLabel("Vai trò:")); fp.add(r);
            if (JOptionPane.showConfirmDialog(this, fp, "Thêm User", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                SocketService.MOCK_USERS.add(new String[]{
                        String.valueOf(SocketService.MOCK_USERS.size() + 1),
                        u.getText().trim(), pw.getText().trim(), n.getText().trim(), (String) r.getSelectedItem()
                });
                loadUsers();
            }
        });
        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        south.add(btnAdd);
        p.add(south, BorderLayout.SOUTH);
        return p;
    }

    private JPanel buildCategoriesTab() {
        JPanel p = new JPanel(new BorderLayout());
        catModel = new DefaultTableModel(new String[]{"STT", "Tên danh mục hỗ trợ"}, 0);
        p.add(new JScrollPane(new JTable(catModel)), BorderLayout.CENTER);

        JButton btnAdd = new JButton("Thêm danh mục");
        btnAdd.addActionListener(e -> {
            String name = JOptionPane.showInputDialog(this, "Tên danh mục mới:");
            if (name != null && !name.trim().isEmpty()) {
                SocketService.MOCK_CATEGORIES.add(name.trim());
                loadCategories();
            }
        });
        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        south.add(btnAdd);
        p.add(south, BorderLayout.SOUTH);
        return p;
    }

    private JPanel buildStatsTab() {
        JPanel p = new JPanel(new BorderLayout());
        lblStats = new JLabel("", SwingConstants.CENTER);
        lblStats.setFont(new Font("SansSerif", Font.PLAIN, 16));
        p.add(lblStats, BorderLayout.CENTER);
        return p;
    }

    private void loadTickets() {
        ticketModel.setRowCount(0);
        for (String[] t : SocketService.MOCK_TICKETS) {
            ticketModel.addRow(new Object[]{t[0], t[1], t[2].isEmpty() ? "Chưa phân công" : t[2], t[3], t[4], t[6]});
        }
    }

    private void loadUsers() {
        userModel.setRowCount(0);
        for (String[] u : SocketService.MOCK_USERS) {
            userModel.addRow(new Object[]{u[0], u[1], u[3], u[4]});
        }
    }

    private void loadCategories() {
        catModel.setRowCount(0);
        int i = 1;
        for (String c : SocketService.MOCK_CATEGORIES) catModel.addRow(new Object[]{i++, c});
    }

    private void refreshStats() {
        int total = SocketService.MOCK_TICKETS.size();
        Map<String, Integer> byStatus = new LinkedHashMap<>();
        for (String[] t : SocketService.MOCK_TICKETS) byStatus.merge(t[6], 1, Integer::sum);
        StringBuilder sb = new StringBuilder("<html><div style='text-align:center;'><h2>Thống kê hệ thống</h2>");
        sb.append("<p>Tổng số Ticket: <b>").append(total).append("</b></p>");
        byStatus.forEach((k, v) -> sb.append("<p>").append(k).append(": <b>").append(v).append("</b></p>"));
        sb.append("</div></html>");
        lblStats.setText(sb.toString());
    }
}