package com.bookstore.helpdesk.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class Server {

    private static final int PORT = 5000;

    public void start() { 

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {

            System.out.println("Bookstore Help Desk Server");
            System.out.println("Server dang chay tai port: " + PORT);
            System.out.println("Dang cho Client ket noi...");

            while (true) {

                Socket clientSocket = serverSocket.accept();

                System.out.println("Client da ket noi: "
                        + clientSocket.getInetAddress().getHostAddress());

                ClientHandler clientHandler = new ClientHandler(clientSocket);

                Thread thread = new Thread(clientHandler);
                thread.start();
            }

        } catch (IOException e) {
            System.out.println("Loi Server: " + e.getMessage());
        }
    }
}
