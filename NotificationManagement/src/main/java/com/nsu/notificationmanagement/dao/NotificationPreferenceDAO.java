package com.nsu.notificationmanagement.dao;

import com.nsu.notificationmanagement.model.NotificationPreference;
import com.nsu.notificationmanagement.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.Optional;

public class NotificationPreferenceDAO {

    // Empty if the user has no saved row (the service will then use the defaults)
    public Optional<NotificationPreference> find(String username) {
        String sql = "SELECT username, inapp_enabled, email_enabled, sms_enabled, updated_at "
                + "FROM notification_preferences WHERE username = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new NotificationPreference(
                            rs.getString("username"),
                            rs.getBoolean("inapp_enabled"),
                            rs.getBoolean("email_enabled"),
                            rs.getBoolean("sms_enabled"),
                            rs.getObject("updated_at", OffsetDateTime.class)));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not load preferences.", e);
        }
    }

    // Insert a new row, or update it if the username already exists
    public void save(String username, boolean inApp, boolean email, boolean sms) {
        String sql = "INSERT INTO notification_preferences "
                + "(username, inapp_enabled, email_enabled, sms_enabled) VALUES (?, ?, ?, ?) "
                + "ON CONFLICT (username) DO UPDATE SET "
                + "inapp_enabled = EXCLUDED.inapp_enabled, "
                + "email_enabled = EXCLUDED.email_enabled, "
                + "sms_enabled = EXCLUDED.sms_enabled, "
                + "updated_at = now()";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setBoolean(2, inApp);
            ps.setBoolean(3, email);
            ps.setBoolean(4, sms);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not save preferences.", e);
        }
    }
}