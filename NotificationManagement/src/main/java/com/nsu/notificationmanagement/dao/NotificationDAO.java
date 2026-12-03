package com.nsu.notificationmanagement.dao;

import com.nsu.notificationmanagement.model.Category;
import com.nsu.notificationmanagement.model.Channel;
import com.nsu.notificationmanagement.model.Notification;
import com.nsu.notificationmanagement.model.Status;
import com.nsu.notificationmanagement.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class NotificationDAO {

    private static final String COLS =
            "notification_id, recipient, channel, category, subject, body, "
            + "status, is_broadcast, created_at, read_at";

    // Saves a notification and returns the stored row (with its new id and timestamps)
    public Notification insert(Notification n) {
        String sql = "INSERT INTO notifications "
                + "(recipient, channel, category, subject, body, status, is_broadcast) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?) RETURNING " + COLS;
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, n.getRecipient());
            ps.setString(2, n.getChannel().name());
            ps.setString(3, n.getCategory().name());
            ps.setString(4, n.getSubject());
            ps.setString(5, n.getBody());
            ps.setString(6, n.getStatus().name());
            ps.setBoolean(7, n.isBroadcast());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return map(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not save the notification.", e);
        }
    }

    // Search/filter. Pass null (or a blank keyword) for "no filter".
    public List<Notification> search(String keyword, Channel channel,
                                     Status status, Category category) {
        StringBuilder sql = new StringBuilder(
                "SELECT " + COLS + " FROM notifications WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND (recipient ILIKE ? OR subject ILIKE ? OR body ILIKE ?)");
            String like = "%" + keyword.trim() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (channel != null) {
            sql.append(" AND channel = ?");
            params.add(channel.name());
        }
        if (status != null) {
            sql.append(" AND status = ?");
            params.add(status.name());
        }
        if (category != null) {
            sql.append(" AND category = ?");
            params.add(category.name());
        }
        sql.append(" ORDER BY created_at DESC, notification_id DESC");
        return query(sql.toString(), params);
    }

    // Announcements = broadcast rows, newest first
    public List<Notification> findBroadcasts() {
        return query("SELECT " + COLS + " FROM notifications WHERE is_broadcast "
                + "ORDER BY created_at DESC, notification_id DESC", new ArrayList<>());
    }

    // Marks a QUEUED in-app notification as READ. Returns true if a row was changed.
    public boolean markRead(long id) {
        String sql = "UPDATE notifications SET status = 'READ', read_at = now() "
                + "WHERE notification_id = ? AND channel = 'IN_APP' AND status = 'QUEUED'";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Could not mark the notification as read.", e);
        }
    }

    // For the dashboard report: how many notifications per status
    public Map<Status, Integer> countByStatus() {
        Map<Status, Integer> result = new EnumMap<>(Status.class);
        for (Status s : Status.values()) {
            result.put(s, 0);
        }
        String sql = "SELECT status, COUNT(*) FROM notifications GROUP BY status";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.put(Status.valueOf(rs.getString(1)), rs.getInt(2));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not load the status report.", e);
        }
        return result;
    }

    private List<Notification> query(String sql, List<Object> params) {
        List<Notification> list = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not load notifications.", e);
        }
        return list;
    }

    // Turns one database row into a Notification object
    private Notification map(ResultSet rs) throws SQLException {
        return new Notification(
                rs.getLong("notification_id"),
                rs.getString("recipient"),
                Channel.valueOf(rs.getString("channel")),
                Category.valueOf(rs.getString("category")),
                rs.getString("subject"),
                rs.getString("body"),
                Status.valueOf(rs.getString("status")),
                rs.getBoolean("is_broadcast"),
                rs.getObject("created_at", OffsetDateTime.class),
                rs.getObject("read_at", OffsetDateTime.class));
    }
    
        // Simulated email/SMS messages (the "outbox"). Pass null to get both kinds.
    public List<Notification> findOutbox(Channel channel) {
        StringBuilder sql = new StringBuilder("SELECT " + COLS
                + " FROM notifications WHERE channel IN ('EMAIL_SIM', 'SMS_SIM')");
        List<Object> params = new ArrayList<>();
        if (channel != null) {
            sql.append(" AND channel = ?");
            params.add(channel.name());
        }
        sql.append(" ORDER BY created_at DESC, notification_id DESC");
        return query(sql.toString(), params);
    }
}