import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginRegisterFrame extends JFrame {
    public LoginRegisterFrame() {
        setTitle("Bookstore Help Desk - Đăng nhập / Đăng ký");
        setSize(820, 480);
        setMinimumSize(new Dimension(760, 450));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Layout chia 2 cot: trai la banner Bookstore, phai la form
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_CREAM);

        root.add(buildBrandPanel(), BorderLayout.WEST);
        root.add(buildFormPanel(), BorderLayout.CENTER);

        setContentPane(root);
    }

    private JPanel buildBrandPanel() {
        JPanel brand = new JPanel();
        brand.setPreferredSize(new Dimension(320, 0));
        brand.setBackground(UITheme.PRIMARY_DARK);
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        brand.setBorder(new EmptyBorder(50, 32, 40, 32));

        JLabel lblBadge = new JLabel("BOOKSTORE HELP DESK");
        lblBadge.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblBadge.setForeground(new Color(235, 179, 128));
        lblBadge.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblTitle = new JLabel("<html>Hỗ trợ độc giả<br>mọi lúc, mọi nơi.</html>");
        lblTitle.setFont(new Font("Serif", Font.BOLD, 28));
        lblTitle.setForeground(new Color(255, 248, 236));
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblDesc = new JLabel(
                "<html>Tra cứu đơn hàng, tư vấn chọn sách và gửi yêu cầu hỗ trợ nhanh chóng đến đội ngũ chăm sóc khách hàng.</html>"
        );
        lblDesc.setFont(UITheme.FONT_BODY);
        lblDesc.setForeground(new Color(214, 198, 180));
        lblDesc.setAlignmentX(Component.LEFT_ALIGNMENT);

        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(80, 2));
        sep.setForeground(UITheme.ACCENT_AMBER);
        sep.setBackground(UITheme.ACCENT_AMBER);
        sep.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblFooter = new JLabel("<html><i>• Tư vấn sách &nbsp;&nbsp;• Đơn hàng &nbsp;&nbsp;• Khiếu nại</i></html>");
        lblFooter.setFont(UITheme.FONT_SMALL);
        lblFooter.setForeground(new Color(195, 176, 156));
        lblFooter.setAlignmentX(Component.LEFT_ALIGNMENT);

        brand.add(lblBadge);
        brand.add(Box.createVerticalStrut(14));
        brand.add(lblTitle);
        brand.add(Box.createVerticalStrut(18));
        brand.add(sep);
        brand.add(Box.createVerticalStrut(18));
        brand.add(lblDesc);
        brand.add(Box.createVerticalGlue());
        brand.add(lblFooter);

        return brand;
    }

    private JPanel buildFormPanel() {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(UITheme.BG_CREAM);
        wrapper.setBorder(new EmptyBorder(24, 32, 24, 32));

        JPanel card = UITheme.createCardPanel();
        card.setLayout(new BorderLayout(0, 12));
        card.setPreferredSize(new Dimension(410, 380));

        JLabel lblWelcome = new JLabel("Chào mừng bạn trở lại");
        lblWelcome.setFont(new Font("Serif", Font.BOLD, 20));
        lblWelcome.setForeground(UITheme.PRIMARY_DARK);
        lblWelcome.setHorizontalAlignment(SwingConstants.CENTER);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(UITheme.FONT_BOLD);
        tabs.setBackground(UITheme.CARD_WHITE);
        tabs.setForeground(UITheme.PRIMARY_BROWN);
        tabs.addTab("Đăng nhập", buildLoginPanel());
        tabs.addTab("Đăng ký (Customer)", buildRegisterPanel());

        card.add(lblWelcome, BorderLayout.NORTH);
        card.add(tabs, BorderLayout.CENTER);

        wrapper.add(card);
        return wrapper;
    }

    private JPanel buildLoginPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(UITheme.CARD_WHITE);
        p.setBorder(new EmptyBorder(16, 12, 8, 12));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 4, 6, 4);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1.0;

        JLabel lblUser = new JLabel("Tài khoản");
        lblUser.setFont(UITheme.FONT_BOLD);
        lblUser.setForeground(UITheme.TEXT_DARK);

        JTextField txtUser = new JTextField(18);
        UITheme.styleTextField(txtUser);

        JLabel lblPass = new JLabel("Mật khẩu");
        lblPass.setFont(UITheme.FONT_BOLD);
        lblPass.setForeground(UITheme.TEXT_DARK);

        JPasswordField txtPass = new JPasswordField(18);
        UITheme.styleTextField(txtPass);

        JButton btnLogin = UITheme.primaryButton("Đăng nhập");
        JLabel lblHint = new JLabel("Test: customer01 / staff01 / admin01 (pass: 123)", SwingConstants.CENTER);
        lblHint.setFont(UITheme.FONT_SMALL);
        lblHint.setForeground(UITheme.TEXT_MUTED);

        g.gridx = 0; g.gridy = 0; p.add(lblUser, g);
        g.gridy = 1; p.add(txtUser, g);
        g.gridy = 2; p.add(lblPass, g);
        g.gridy = 3; p.add(txtPass, g);
        g.gridy = 4; g.insets = new Insets(16, 4, 6, 4); p.add(btnLogin, g);
        g.gridy = 5; g.insets = new Insets(8, 4, 4, 4); p.add(lblHint, g);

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

        // Cho phep nhan Enter de dang nhap
        txtPass.addActionListener(e -> btnLogin.doClick());

        return p;
    }

    private JPanel buildRegisterPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(UITheme.CARD_WHITE);
        p.setBorder(new EmptyBorder(12, 12, 8, 12));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1.0;

        JLabel lblName = new JLabel("Họ và tên");
        lblName.setFont(UITheme.FONT_BOLD);
        lblName.setForeground(UITheme.TEXT_DARK);
        JTextField txtName = new JTextField(18);
        UITheme.styleTextField(txtName);

        JLabel lblUser = new JLabel("Tài khoản");
        lblUser.setFont(UITheme.FONT_BOLD);
        lblUser.setForeground(UITheme.TEXT_DARK);
        JTextField txtUser = new JTextField(18);
        UITheme.styleTextField(txtUser);

        JLabel lblPass = new JLabel("Mật khẩu");
        lblPass.setFont(UITheme.FONT_BOLD);
        lblPass.setForeground(UITheme.TEXT_DARK);
        JPasswordField txtPass = new JPasswordField(18);
        UITheme.styleTextField(txtPass);

        JButton btnReg = UITheme.brownButton("Tạo tài khoản khách hàng");

        g.gridx = 0; g.gridy = 0; p.add(lblName, g);
        g.gridy = 1; p.add(txtName, g);
        g.gridy = 2; p.add(lblUser, g);
        g.gridy = 3; p.add(txtUser, g);
        g.gridy = 4; p.add(lblPass, g);
        g.gridy = 5; p.add(txtPass, g);
        g.gridy = 6; g.insets = new Insets(14, 4, 4, 4); p.add(btnReg, g);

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