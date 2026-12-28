import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

import com.google.gson.*;

public class SocketService {

    // ==================== CAU HINH SERVER ====================

    public static final String HOST = "localhost";
    public static final int PORT = 5000;

    private static Socket socket;
    private static PrintWriter out;
    private static BufferedReader in;

    private static final Gson gson = new Gson();

    // ==================== KET NOI TCP ====================

    public static synchronized void connect() throws IOException {

        if (socket != null
                && socket.isConnected()
                && !socket.isClosed()) {
            return;
        }

        socket = new Socket();

        try {
            socket.connect(
                    new InetSocketAddress(HOST, PORT), 5000
            );

            socket.setSoTimeout(10000);

            out = new PrintWriter(
                    new OutputStreamWriter(
                            socket.getOutputStream(),
                            StandardCharsets.UTF_8
                    ), true
            );

            in = new BufferedReader(
                    new InputStreamReader(
                            socket.getInputStream(),
                            StandardCharsets.UTF_8
                    )
            );

            System.out.println("Da ket noi voi Server!");
            System.out.println("Host: " + HOST);
            System.out.println("Port: " + PORT);

        } catch (IOException e) {
            disconnect();
            throw e;
        }
    }

    // ==================== GUI VA NHAN DU LIEU ====================

    public static synchronized String sendRequest(String payload)
            throws IOException {

        try {
            connect();

            out.println(payload);

            if (out.checkError()) {
                throw new IOException("Khong the gui du lieu");
            }

            String response = in.readLine();

            if (response == null) {
                throw new IOException("Server da ngat ket noi");
            }

            return response;

        } catch (IOException e) {
            disconnect();
            throw e;
        }
    }

    // ==================== XU LY JSON ====================

    public static synchronized JsonObject request(
            String action, JsonObject data) throws IOException {

        JsonObject request = new JsonObject();

        request.addProperty("action", action);

        request.add(
                "data",
                data == null ? new JsonObject() : data
        );

        String response = sendRequest(gson.toJson(request));

        return JsonParser.parseString(response)
                .getAsJsonObject();
    }

    private static JsonElement getResponseData(
            String action, JsonObject data) throws IOException {

        JsonObject response = request(action, data);

        if (!response.get("success").getAsBoolean()) {

            throw new IOException(
                    response.get("message").getAsString()
            );
        }

        return response.get("data");
    }

    // Doc gia tri JSON va xu ly null
    public static String getText(
            JsonObject object, String key) {

        JsonElement value = object.get(key);

        if (value == null || value.isJsonNull()) {
            return "";
        }

        return value.getAsString();
    }

    // ==================== KIEM TRA SERVER ====================

    public static boolean ping() {

        try {
            JsonObject response = request(
                    "PING", new JsonObject()
            );

            return response.get("success").getAsBoolean();

        } catch (IOException | RuntimeException e) {

            System.out.println("Loi PING: " + e.getMessage());

            return false;
        }
    }

    // ==================== DANG NHAP ====================

    public static String[] login(
            String username, String password) {

        try {
            JsonObject data = new JsonObject();

            data.addProperty("username", username);
            data.addProperty("password", password);

            JsonObject response = request("LOGIN", data);

            System.out.println(
                    response.get("message").getAsString()
            );

            if (!response.get("success").getAsBoolean()) {
                return null;
            }

            JsonObject user = response.getAsJsonObject("data");

            return new String[]{
                    user.get("user_id").getAsString(),
                    user.get("username").getAsString(),
                    "",
                    user.get("full_name").getAsString(),
                    user.get("role").getAsString()
            };

        } catch (IOException | RuntimeException e) {

            System.out.println(
                    "Loi dang nhap: " + e.getMessage()
            );

            return null;
        }
    }

    // ==================== DANG KY ====================

    public static boolean registerCustomer(
            String username,
            String password,
            String fullName) {

        try {
            JsonObject data = new JsonObject();

            data.addProperty("username", username);
            data.addProperty("password", password);
            data.addProperty("full_name", fullName);

            JsonObject response = request("REGISTER", data);

            System.out.println(
                    response.get("message").getAsString()
            );

            return response.get("success").getAsBoolean();

        } catch (IOException | RuntimeException e) {

            System.out.println(
                    "Loi dang ky: " + e.getMessage()
            );

            return false;
        }
    }

    // ==================== DANG XUAT ====================

    public static synchronized void logout() {

        try {
            if (socket != null && !socket.isClosed()) {
                request("LOGOUT", new JsonObject());
            }

        } catch (IOException | RuntimeException e) {

            System.out.println(
                    "Loi dang xuat: " + e.getMessage()
            );

        } finally {
            disconnect();
        }
    }

    // ==================== DANH MUC ====================

    public static JsonArray getCategories()
            throws IOException {

        return getResponseData(
                "GET_CATEGORIES", new JsonObject()
        ).getAsJsonArray();
    }

    // ==================== QUAN LY TICKET ====================

    // Lay danh sach Ticket
    public static JsonArray getTickets()
            throws IOException {

        return getResponseData(
                "GET_TICKETS", new JsonObject()
        ).getAsJsonArray();
    }

    // Lay chi tiet Ticket
    public static JsonObject getTicketDetail(int ticketId)
            throws IOException {

        JsonObject data = new JsonObject();

        data.addProperty("ticket_id", ticketId);

        return getResponseData(
                "GET_TICKET_DETAIL", data
        ).getAsJsonObject();
    }

    // Tao Ticket
    public static void createTicket(
            int categoryId,
            String title,
            String description,
            String priority) throws IOException {

        JsonObject data = new JsonObject();

        data.addProperty("category_id", categoryId);
        data.addProperty("title", title);
        data.addProperty("description", description);
        data.addProperty("priority", priority);

        getResponseData("CREATE_TICKET", data);
    }

    // Cap nhat trang thai Ticket
    public static void updateStatus(
            int ticketId, String status) throws IOException {

        JsonObject data = new JsonObject();

        data.addProperty("ticket_id", ticketId);
        data.addProperty("status", status);

        getResponseData("UPDATE_STATUS", data);
    }

    // ==================== TIN NHAN ====================

    // Lay danh sach tin nhan
    public static JsonArray getMessages(int ticketId)
            throws IOException {

        JsonObject data = new JsonObject();

        data.addProperty("ticket_id", ticketId);

        return getResponseData(
                "GET_MESSAGES", data
        ).getAsJsonArray();
    }

    // Gui tin nhan
    public static void sendMessage(
            int ticketId, String content) throws IOException {

        JsonObject data = new JsonObject();

        data.addProperty("ticket_id", ticketId);
        data.addProperty("message_content", content);

        getResponseData("SEND_MESSAGE", data);
    }

    // ==================== CHUC NANG ADMIN ====================

    // Lay danh sach nhan vien
    public static JsonArray getStaff()
            throws IOException {

        return getResponseData(
                "GET_STAFF", new JsonObject()
        ).getAsJsonArray();
    }

    // Phan cong Ticket cho nhan vien
    public static void assignTicket(
            int ticketId, int staffId) throws IOException {

        JsonObject data = new JsonObject();

        data.addProperty("ticket_id", ticketId);
        data.addProperty("staff_id", staffId);

        getResponseData("ASSIGN_TICKET", data);
    }

    // Lay thong ke he thong
    public static JsonObject getStatistics()
            throws IOException {

        return getResponseData(
                "GET_STATISTICS", new JsonObject()
        ).getAsJsonObject();
    }

    // ==================== NGAT KET NOI ====================

    public static synchronized void disconnect() {

        try {
            if (socket != null) {
                socket.close();
            }

        } catch (IOException e) {

            System.out.println(
                    "Loi ngat ket noi: " + e.getMessage()
            );

        } finally {

            socket = null;
            out = null;
            in = null;
        }
    }
}
