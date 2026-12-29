package com.bookstore.helpdesk.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String DATABASE = "BookstoreHelpDesk";

    // Cau hinh mac dinh cua ben A (giu nguyen 100% de ben A khong bi anh huong)
    private static final String URL_MEMBER_A =
            "jdbc:sqlserver://localhost:14330" +
            ";databaseName=" + DATABASE +
            ";integratedSecurity=true" +
            ";encrypt=true" +
            ";trustServerCertificate=true";

    // Cau hinh du phong cho may ban (SQLEXPRESS / port 1433)
    private static final String URL_MEMBER_B_INTEGRATED =
            "jdbc:sqlserver://localhost;instanceName=SQLEXPRESS" +
            ";databaseName=" + DATABASE +
            ";integratedSecurity=true" +
            ";encrypt=true" +
            ";trustServerCertificate=true";

    private static final String URL_MEMBER_B_SQL_AUTH =
            "jdbc:sqlserver://localhost:1433" +
            ";databaseName=" + DATABASE +
            ";encrypt=true" +
            ";trustServerCertificate=true";

    // Tai khoan SQL Authentication tren may ban
    private static final String LOCAL_USER = "sa";
    private static final String LOCAL_PASSWORD = "123456";

    public static Connection getConnection() {
        // 1. Thu cau hinh goc cua ben A truoc
        Connection connection = tryConnect(URL_MEMBER_A, null, null);
        if (connection != null) {
            return connection;
        }

        // 2. Neu khong duoc, thu SQLEXPRESS (Windows Authentication)
        connection = tryConnect(URL_MEMBER_B_INTEGRATED, null, null);
        if (connection != null) {
            return connection;
        }

        // 3. Cuoi cung, thu localhost:1433 (SQL Authentication - tai khoan sa)
        connection = tryConnect(URL_MEMBER_B_SQL_AUTH, LOCAL_USER, LOCAL_PASSWORD);
        if (connection != null) {
            return connection;
        }

        System.out.println("Ket noi SQL Server that bai o tat ca cau hinh!");
        return null;
    }

    private static Connection tryConnect(String url, String user, String password) {
        try {
            Connection conn = (user == null)
                    ? DriverManager.getConnection(url)
                    : DriverManager.getConnection(url, user, password);
            System.out.println("Ket noi SQL Server thanh cong! (" + url + ")");
            return conn;
        } catch (SQLException e) {
            System.out.println("Loi voi URL [" + url + "]: " + e.getMessage());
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