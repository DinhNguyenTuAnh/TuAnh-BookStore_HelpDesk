import java.io.*;
import java.net.*;
import java.util.*;

public class SocketService {
    // Đổi thành false khi bạn A hoàn thành Java Socket Server
    public static final boolean USE_MOCK = true;
    public static final String HOST = "localhost";
    public static final int PORT = 5000;

    // Dữ liệu giả lập để test giao diện ngay
    public static final List<String[]> MOCK_USERS = new ArrayList<>(Arrays.asList(
            new String[]{"1", "khach", "123", "Nguyễn Văn Khách", "CUSTOMER"},
            new String[]{"2", "nhanvien", "123", "Trần Hỗ Trợ", "STAFF"},
            new String[]{"3", "admin", "123", "Lê Quản Trị", "ADMIN"}
    ));

    public static final List<String> MOCK_CATEGORIES = new ArrayList<>(Arrays.asList(
            "Tư vấn sách",
            "Hỗ trợ đơn hàng",
            "Hỗ trợ thanh toán",
            "Hỗ trợ giao hàng",
            "Đổi trả và khiếu nại"
    ));

    // {id, customerUsername, staffUsername, category, title, description, status, resolution, createdAt}
    public static final List<String[]> MOCK_TICKETS = new ArrayList<>(Arrays.asList(
            new String[]{"T001", "khach", "nhanvien", "Đổi trả và khiếu nại",
                    "Sách bị rách bìa", "Cuốn Lập Trình Java giao đến bị rách góc bìa trước.",
                    "IN_PROGRESS", "", "2026-12-27 09:30"},
            new String[]{"T002", "khach", "", "Tư vấn sách",
                    "Hỏi sách mạng máy tính", "Nhờ shop tư vấn giáo trình Mạng Máy Tính phù hợp cho năm 3.",
                    "OPEN", "", "2026-12-27 14:15"}
    ));

    // ticketId -> list of {sender, content, time}
    public static final Map<String, List<String[]>> MOCK_MESSAGES = new HashMap<>();

    static {
        MOCK_MESSAGES.put("T001", new ArrayList<>(Arrays.asList(
                new String[]{"khach", "Shop ơi sách em nhận bị rách bìa, em muốn đổi cuốn mới ạ.", "09:32"},
                new String[]{"nhanvien", "Chào bạn, bạn chụp giúp shop ảnh mã đơn hàng để shop hỗ trợ đổi nhé.", "09:40"}
        )));
    }

    /**
     * Gửi 1 dòng lệnh tới Server Java Socket và nhận về 1 dòng phản hồi.
     */
    public static String sendRequest(String payload) throws IOException {
        try (Socket socket = new Socket(HOST, PORT);
             PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), "UTF-8"))) {
            out.println(payload);
            return in.readLine();
        }
    }

    public static String[] login(String username, String password) {
        if (USE_MOCK) {
            for (String[] u : MOCK_USERS) {
                if (u[1].equalsIgnoreCase(username) && u[2].equals(password)) {
                    return u;
                }
            }
            return null;
        }
        try {
            String resp = sendRequest("LOGIN|" + username + "|" + password);
            if (resp != null && resp.startsWith("OK|")) {
                return resp.substring(3).split("\\|");
            }
        } catch (IOException ignored) {
        }
        return null;
    }

    public static boolean registerCustomer(String username, String password, String fullName) {
        if (USE_MOCK) {
            for (String[] u : MOCK_USERS) {
                if (u[1].equalsIgnoreCase(username)) return false;
            }
            String id = String.valueOf(MOCK_USERS.size() + 1);
            MOCK_USERS.add(new String[]{id, username, password, fullName, "CUSTOMER"});
            return true;
        }
        try {
            String resp = sendRequest("REGISTER|" + username + "|" + password + "|" + fullName);
            return resp != null && resp.startsWith("OK");
        } catch (IOException ignored) {
            return false;
        }
    }
}