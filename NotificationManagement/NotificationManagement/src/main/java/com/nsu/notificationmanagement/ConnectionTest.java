package com.nsu.notificationmanagement;

import com.nsu.notificationmanagement.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class ConnectionTest {
    public static void main(String[] args) throws Exception {
        try (Connection c = DatabaseConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(
                 "SELECT notification_id, recipient, channel, status FROM notifications ORDER BY notification_id")) {

            while (rs.next()) {
                System.out.println(rs.getLong("notification_id") + " | "
                        + rs.getString("recipient") + " | "
                        + rs.getString("channel") + " | "
                        + rs.getString("status"));
            }
        }
    }
}