package com.bookstore.helpdesk.dao;

import com.bookstore.helpdesk.database.DatabaseConnection;

import java.sql.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class StatisticsDAO {

    public Map<String, Object> getStatistics()
            throws SQLException {

        Map<String, Object> statistics = new LinkedHashMap<>();

        String sql = """
            SELECT
                COUNT(*) AS total_tickets,

                COUNT(CASE
                    WHEN status = 'OPEN' THEN 1
                END) AS open_tickets,

                COUNT(CASE
                    WHEN status = 'IN_PROGRESS' THEN 1
                END) AS in_progress_tickets,

                COUNT(CASE
                    WHEN status = 'RESOLVED' THEN 1
                END) AS resolved_tickets,

                COUNT(CASE
                    WHEN status = 'CLOSED' THEN 1
                END) AS closed_tickets,

                AVG(CASE
                    WHEN resolved_at IS NOT NULL
                    THEN CAST(
                        DATEDIFF(SECOND, created_at, resolved_at)
                        AS FLOAT
                    ) / 60.0
                END) AS avg_resolution_minutes

            FROM Tickets
            """;

        try (Connection conn = DatabaseConnection.getConnection()) {

            if (conn == null) {
                throw new SQLException(
                    "Khong the ket noi database"
                );
            }

            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    statistics.put(
                        "total_tickets",
                        rs.getInt("total_tickets")
                    );

                    statistics.put(
                        "open_tickets",
                        rs.getInt("open_tickets")
                    );

                    statistics.put(
                        "in_progress_tickets",
                        rs.getInt("in_progress_tickets")
                    );

                    statistics.put(
                        "resolved_tickets",
                        rs.getInt("resolved_tickets")
                    );

                    statistics.put(
                        "closed_tickets",
                        rs.getInt("closed_tickets")
                    );

                    statistics.put(
                        "avg_resolution_minutes",
                        rs.getObject("avg_resolution_minutes")
                    );
                }
            }
        }

        return statistics;
    }
}
