package com.bookstore.helpdesk;

import com.bookstore.helpdesk.server.Server;

public class App {

    public static void main(String[] args) {

        Server server = new Server();
        server.start();
    }
}
