package com.bookstore.helpdesk.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String HOST = "localhost";
    private static final int PORT = 14330;
    private static final String DATABASE = "BookstoreHelpDesk";

    private static final String URL =
            "jdbc:sqlserver://" + HOST + ":" + PORT +
            ";databaseName=" + DATABASE +
            ";integratedSecurity=true" +
            ";encrypt=true" +
            ";trustServerCertificate=true";

    public static Connection getConnection() {
        try {
            Connection connection = DriverManager.getConnection(URL);
            System.out.println("Ket noi SQL Server thanh cong!");
            return connection;
        } catch (SQLException e) {
            System.out.println("Ket noi SQL Server that bai!");
            e.printStackTrace();
            return null;
        }
    }

    public static void main(String[] args) {
        try (Connection connection = getConnection()) {
            if (connection != null) {
                System.out.println("Kiem tra ket noi thanh cong!");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
