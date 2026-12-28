import javax.swing.*;
import java.awt.*;

public class LoginRegisterFrame extends JFrame {
    public LoginRegisterFrame() {
        setTitle("Bookstore Help Desk - Đăng nhập / Đăng ký");
        setSize(440, 340);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Đăng nhập", buildLoginPanel());
        tabs.addTab("Đăng ký (Customer)", buildRegisterPanel());

        add(tabs);
    }

    private JPanel buildLoginPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 6, 6, 6);
        g.fill = GridBagConstraints.HORIZONTAL;

        JTextField txtUser = new JTextField(18);
        JPasswordField txtPass = new JPasswordField(18);
        JButton btnLogin = new JButton("Đăng nhập");
        JLabel lblHint = new JLabel( "Test: customer01 / staff01 / admin01 (pass: 123)",SwingConstants.CENTER);
        lblHint.setForeground(Color.GRAY);

        g.gridx = 0; g.gridy = 0; p.add(new JLabel("Tài khoản:"), g);
        g.gridx = 1; p.add(txtUser, g);
        g.gridx = 0; g.gridy = 1; p.add(new JLabel("Mật khẩu:"), g);
        g.gridx = 1; p.add(txtPass, g);
        g.gridx = 0; g.gridy = 2; g.gridwidth = 2; p.add(btnLogin, g);
        g.gridy = 3; p.add(lblHint, g);

        btnLogin.addActionListener(e -> {
            String u = txtUser.getText().trim();
            String pw = new String(txtPass.getPassword()).trim();
            String[] user = SocketService.login(u, pw);
            if (user == null) {
                JOptionPane.showMessageDialog(this, "Sai tài khoản hoặc mật khẩu!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
            dispose();
            String role = user[4];
            if ("CUSTOMER".equalsIgnoreCase(role)) {
                new CustomerFrame(user[1], user[3]).setVisible(true);
            } else if ("STAFF".equalsIgnoreCase(role)) {
                new StaffFrame(user[1], user[3]).setVisible(true);
            } else {
                new AdminFrame(user[1], user[3]).setVisible(true);
            }
        });

        return p;
    }

    private JPanel buildRegisterPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 6, 6, 6);
        g.fill = GridBagConstraints.HORIZONTAL;

        JTextField txtName = new JTextField(18);
        JTextField txtUser = new JTextField(18);
        JPasswordField txtPass = new JPasswordField(18);
        JButton btnReg = new JButton("Tạo tài khoản khách hàng");

        g.gridx = 0; g.gridy = 0; p.add(new JLabel("Họ và tên:"), g);
        g.gridx = 1; p.add(txtName, g);
        g.gridx = 0; g.gridy = 1; p.add(new JLabel("Tài khoản:"), g);
        g.gridx = 1; p.add(txtUser, g);
        g.gridx = 0; g.gridy = 2; p.add(new JLabel("Mật khẩu:"), g);
        g.gridx = 1; p.add(txtPass, g);
        g.gridx = 0; g.gridy = 3; g.gridwidth = 2; p.add(btnReg, g);

        btnReg.addActionListener(e -> {
            String name = txtName.getText().trim();
            String u = txtUser.getText().trim();
            String pw = new String(txtPass.getPassword()).trim();
            if (name.isEmpty() || u.isEmpty() || pw.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin!");
                return;
            }
            if (SocketService.registerCustomer(u, pw, name)) {
                JOptionPane.showMessageDialog(this, "Đăng ký thành công! Bạn có thể đăng nhập ngay.");
                txtName.setText(""); txtUser.setText(""); txtPass.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "Đăng ký thất bại!", "Lỗi", JOptionPane.WARNING_MESSAGE);
            }
        });

        return p;
    }
}