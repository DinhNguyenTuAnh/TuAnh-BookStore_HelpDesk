package com.bookstore.helpdesk.server;

import com.bookstore.helpdesk.dao.UserDAO;
import com.bookstore.helpdesk.dao.TicketDAO;
import com.bookstore.helpdesk.dao.MessageDAO;
import com.bookstore.helpdesk.dao.StatisticsDAO;

import com.bookstore.helpdesk.model.User;
import com.bookstore.helpdesk.model.Ticket;
import com.bookstore.helpdesk.protocol.Request;
import com.bookstore.helpdesk.protocol.Response;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;

public class ClientHandler implements Runnable {

    private final Socket socket;

    private final Gson gson =
        new GsonBuilder().serializeNulls().create();

    private final UserDAO userDAO = new UserDAO();
    private final TicketDAO ticketDAO = new TicketDAO();
    private final MessageDAO messageDAO = new MessageDAO();
    private final StatisticsDAO statisticsDAO = new StatisticsDAO();

    private User currentUser;

    public ClientHandler(Socket socket) {
        this.socket = socket;
    }

    // ================= SOCKET =================

    @Override
    public void run() {

        try (
            Socket client = socket;

            BufferedReader reader = new BufferedReader(
                new InputStreamReader(
                    client.getInputStream(),
                    StandardCharsets.UTF_8
                )
            );

            PrintWriter writer = new PrintWriter(
                client.getOutputStream(),
                true,
                StandardCharsets.UTF_8
            )
        ) {

            String request;

            while ((request = reader.readLine()) != null) {

                Response response = handleRequest(request);

                writer.println(gson.toJson(response));
            }

        } catch (IOException e) {

            System.out.println("Loi Client: " + e.getMessage());

        } finally {

            System.out.println("Client da ngat ket noi");
        }
    }

    // ================= REQUEST =================

    private Response handleRequest(String json) {

        try {

            Request request = gson.fromJson(json, Request.class);

            if (request == null || request.getAction() == null) {
                return new Response(false, "Thieu action");
            }

            String action = request.getAction();
            JsonObject data = request.getData();

            System.out.println("Nhan action: " + action);

            // Cac chuc nang khong can dang nhap
            switch (action) {

                case "PING":
                    return new Response(true, "PONG");

                case "LOGIN":
                    return login(data);

                case "REGISTER":
                    return register(data);

                case "LOGOUT":
                    currentUser = null;
                    return new Response(
                        true, "Dang xuat thanh cong"
                    );
            }

            // Cac chuc nang con lai bat buoc dang nhap
            if (currentUser == null) {

                return new Response(
                    false, "Vui long dang nhap"
                );
            }

            return switch (action) {

                case "GET_CATEGORIES" ->
                    new Response(
                        true,
                        "Lay danh muc thanh cong",
                        ticketDAO.getCategories()
                    );

                case "CREATE_TICKET" ->
                    createTicket(data);

                case "GET_TICKETS" ->
                    new Response(
                        true,
                        "Lay danh sach Ticket thanh cong",
                        ticketDAO.getTickets(currentUser)
                    );

                case "GET_TICKET_DETAIL" ->
                    getTicketDetail(data);

                case "GET_STAFF" ->
                    getStaff();

                case "ASSIGN_TICKET" ->
                    assignTicket(data);

                case "UPDATE_STATUS" ->
                    updateStatus(data);

                case "SEND_MESSAGE" ->
                    sendMessage(data);

                case "GET_MESSAGES" ->
                    getMessages(data);

                case "GET_STATISTICS" ->
                    getStatistics();

                default ->
                    new Response(
                        false, "Action khong hop le"
                    );
            };

        } catch (JsonParseException e) {

            return new Response(
                false, "JSON khong hop le"
            );

        } catch (IllegalArgumentException e) {

            return new Response(
                false, e.getMessage()
            );

        } catch (SQLException e) {

            System.out.println("Loi SQL: " + e.getMessage());

            return new Response(
                false, "Loi co so du lieu"
            );

        } catch (RuntimeException e) {

            System.out.println("Loi xu ly: " + e.getMessage());

            return new Response(
                false, "Du lieu khong hop le"
            );
        }
    }

    // ================= ACCOUNT =================

    private Response login(JsonObject data)
            throws SQLException {

        currentUser = null;

        String username = getString(data, "username");
        String password = getString(data, "password");

        if (username.isBlank() || password.isBlank()) {

            return new Response(
                false, "Vui long nhap day du thong tin"
            );
        }

        User user = userDAO.login(username, password);

        if (user == null) {

            return new Response(
                false, "Sai tai khoan hoac mat khau"
            );
        }

        currentUser = user;

        System.out.println(
            "Dang nhap: " + user.getUsername()
            + " - " + user.getRole()
        );

        return new Response(
            true, "Dang nhap thanh cong", user
        );
    }

    private Response register(JsonObject data)
            throws SQLException {

        String fullName = getString(data, "full_name");
        String username = getString(data, "username");
        String password = getString(data, "password");
        String email = getString(data, "email");
        String phone = getString(data, "phone");

        if (fullName.isBlank()
                || username.isBlank()
                || password.isBlank()) {

            return new Response(
                false, "Vui long nhap day du thong tin"
            );
        }

        if (userDAO.usernameExists(username)) {

            return new Response(
                false, "Username da ton tai"
            );
        }

        boolean success = userDAO.register(
            fullName, username, password, email, phone
        );

        return new Response(
            success,
            success
                ? "Dang ky thanh cong"
                : "Dang ky that bai"
        );
    }

    // ================= TICKET =================

    private Response createTicket(JsonObject data)
            throws SQLException {

        if (!hasRole("CUSTOMER")) {
            return accessDenied();
        }

        int categoryId = getInt(data, "category_id");

        String title = getString(data, "title");
        String description = getString(data, "description");
        String priority = getString(data, "priority");

        if (title.isBlank()
                || description.isBlank()
                || priority.isBlank()) {

            return new Response(
                false, "Vui long nhap day du thong tin"
            );
        }

        boolean success = ticketDAO.createTicket(
            currentUser.getUserId(),
            categoryId,
            title,
            description,
            priority
        );

        return new Response(
            success,
            success
                ? "Tao Ticket thanh cong"
                : "Tao Ticket that bai"
        );
    }

    private Response getTicketDetail(JsonObject data)
            throws SQLException {

        int ticketId = getInt(data, "ticket_id");

        Ticket ticket = ticketDAO.getTicketDetail(
            ticketId, currentUser
        );

        if (ticket == null) {

            return new Response(
                false,
                "Ticket khong ton tai hoac khong co quyen"
            );
        }

        return new Response(
            true, "Lay chi tiet thanh cong", ticket
        );
    }

    // ================= STAFF =================

    private Response getStaff() throws SQLException {

        if (!hasRole("ADMIN")) {
            return accessDenied();
        }

        return new Response(
            true,
            "Lay danh sach nhan vien thanh cong",
            ticketDAO.getStaff()
        );
    }

    private Response assignTicket(JsonObject data)
            throws SQLException {

        if (!hasRole("ADMIN")) {
            return accessDenied();
        }

        int ticketId = getInt(data, "ticket_id");
        int staffId = getInt(data, "staff_id");

        boolean success = ticketDAO.assignTicket(
            ticketId, staffId, currentUser
        );

        return new Response(
            success,
            success
                ? "Phan cong thanh cong"
                : "Phan cong that bai"
        );
    }

    // ================= STATUS =================

    private Response updateStatus(JsonObject data)
            throws SQLException {

        if (!hasRole("STAFF") && !hasRole("ADMIN")) {
            return accessDenied();
        }

        int ticketId = getInt(data, "ticket_id");
        String status = getString(data, "status");

        boolean success = ticketDAO.updateStatus(
            ticketId, status, currentUser
        );

        return new Response(
            success,
            success
                ? "Cap nhat trang thai thanh cong"
                : "Cap nhat trang thai that bai"
        );
    }

    // ================= MESSAGE =================

    private Response sendMessage(JsonObject data)
            throws SQLException {

        int ticketId = getInt(data, "ticket_id");

        String content = getString(
            data, "message_content"
        );

        boolean success = messageDAO.sendMessage(
            ticketId, currentUser, content
        );

        return new Response(
            success,
            success
                ? "Gui tin nhan thanh cong"
                : "Khong the gui tin nhan"
        );
    }

    private Response getMessages(JsonObject data)
            throws SQLException {

        int ticketId = getInt(data, "ticket_id");

        Ticket ticket = ticketDAO.getTicketDetail(
            ticketId, currentUser
        );

        if (ticket == null) {
            return accessDenied();
        }

        return new Response(
            true,
            "Lay tin nhan thanh cong",
            messageDAO.getMessages(ticketId, currentUser)
        );
    }

    // ================= STATISTICS =================

    private Response getStatistics() throws SQLException {

        if (!hasRole("ADMIN")) {
            return accessDenied();
        }

        return new Response(
            true,
            "Lay thong ke thanh cong",
            statisticsDAO.getStatistics()
        );
    }

    // ================= UTILITIES =================

    private boolean hasRole(String role) {

        return currentUser != null
            && role.equals(currentUser.getRole());
    }

    private Response accessDenied() {

        return new Response(
            false, "Ban khong co quyen thuc hien"
        );
    }

    private String getString(JsonObject data, String key) {

        if (data == null
                || !data.has(key)
                || data.get(key).isJsonNull()) {

            return "";
        }

        if (!data.get(key).isJsonPrimitive()
                || !data.get(key)
                    .getAsJsonPrimitive().isString()) {

            throw new IllegalArgumentException(
                "Du lieu khong hop le: " + key
            );
        }

        return data.get(key).getAsString();
    }

    private int getInt(JsonObject data, String key) {

        if (data == null
                || !data.has(key)
                || data.get(key).isJsonNull()) {

            throw new IllegalArgumentException(
                "Thieu du lieu: " + key
            );
        }

        try {

            int value = Integer.parseInt(
                data.get(key).getAsString()
            );

            if (value <= 0) {
                throw new NumberFormatException();
            }

            return value;

        } catch (RuntimeException e) {

            throw new IllegalArgumentException(
                "Gia tri khong hop le: " + key
            );
        }
    }
}
