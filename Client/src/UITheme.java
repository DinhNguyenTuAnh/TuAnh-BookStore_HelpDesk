import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;

public class UITheme {
    // Bang mau phong cach Bookstore Online (am ap, de doc)
    public static final Color BG_CREAM = new Color(250, 246, 240);       // Nen giay kem
    public static final Color CARD_WHITE = new Color(255, 255, 255);     // Nen card trang
    public static final Color PRIMARY_BROWN = new Color(92, 58, 33);     // Nau bia sach
    public static final Color PRIMARY_DARK = new Color(62, 39, 22);      // Nau dam (header)
    public static final Color ACCENT_AMBER = new Color(196, 109, 59);    // Cam dat / terracotta
    public static final Color ACCENT_GREEN = new Color(46, 125, 91);     // Xanh la (Resolved/Success)
    public static final Color DANGER_RED = new Color(185, 58, 50);       // Do gach (Logout/Delete)
    public static final Color TEXT_DARK = new Color(45, 36, 30);         // Chu chinh
    public static final Color TEXT_MUTED = new Color(120, 104, 92);      // Chu phu
    public static final Color BORDER_SOFT = new Color(224, 214, 200);    // Vien nhe

    // Font chu
    public static final Font FONT_TITLE = new Font("Serif", Font.BOLD, 24);
    public static final Font FONT_SUBTITLE = new Font("SansSerif", Font.BOLD, 15);
    public static final Font FONT_BODY = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_BOLD = new Font("SansSerif", Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font("SansSerif", Font.PLAIN, 12);

    // Kieu nut bam chinh (co mau nen, hover nhe)
    public static JButton primaryButton(String text) {
        return styledButton(text, ACCENT_AMBER, Color.WHITE);
    }

    public static JButton brownButton(String text) {
        return styledButton(text, PRIMARY_BROWN, Color.WHITE);
    }

    public static JButton successButton(String text) {
        return styledButton(text, ACCENT_GREEN, Color.WHITE);
    }

    public static JButton dangerButton(String text) {
        return styledButton(text, DANGER_RED, Color.WHITE);
    }

    public static JButton secondaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BOLD);
        btn.setBackground(CARD_WHITE);
        btn.setForeground(PRIMARY_BROWN);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(PRIMARY_BROWN, 1, true),
                new EmptyBorder(8, 16, 8, 16)
        ));
        return btn;
    }

    private static JButton styledButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BOLD);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(9, 18, 9, 18));
        return btn;
    }

    // O nhap lieu co vien kem/nau nhe va padding
    public static void styleTextField(JTextField field) {
        field.setFont(FONT_BODY);
        field.setForeground(TEXT_DARK);
        field.setBackground(CARD_WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_SOFT, 1, true),
                new EmptyBorder(7, 10, 7, 10)
        ));
    }

    // Khung card trang co vien nhe
    public static JPanel createCardPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(CARD_WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_SOFT, 1, true),
                new EmptyBorder(16, 18, 16, 18)
        ));
        return panel;
    }

    // Header bar tren cung giong navbar trang bookstore
    public static JPanel createHeaderBar(String title, String subtitle, JComponent rightComponent) {
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setBackground(PRIMARY_DARK);
        header.setBorder(new EmptyBorder(14, 20, 14, 20));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Serif", Font.BOLD, 20));
        lblTitle.setForeground(new Color(255, 248, 236));
        left.add(lblTitle);

        if (subtitle != null && !subtitle.isEmpty()) {
            JLabel lblSub = new JLabel(subtitle);
            lblSub.setFont(FONT_SMALL);
            lblSub.setForeground(new Color(214, 198, 180));
            left.add(Box.createVerticalStrut(2));
            left.add(lblSub);
        }

        header.add(left, BorderLayout.WEST);
        if (rightComponent != null) {
            header.add(rightComponent, BorderLayout.EAST);
        }
        return header;
    }

    // Lam dep JTable
    public static void styleTable(JTable table) {
        table.setFont(FONT_BODY);
        table.setForeground(TEXT_DARK);
        table.setBackground(CARD_WHITE);
        table.setRowHeight(30);
        table.setGridColor(BORDER_SOFT);
        table.setSelectionBackground(new Color(242, 226, 209));
        table.setSelectionForeground(PRIMARY_DARK);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_BOLD);
        header.setBackground(PRIMARY_BROWN);
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 34));

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer();
        cellRenderer.setBorder(new EmptyBorder(0, 8, 0, 8));
        table.setDefaultRenderer(Object.class, cellRenderer);
    }
}