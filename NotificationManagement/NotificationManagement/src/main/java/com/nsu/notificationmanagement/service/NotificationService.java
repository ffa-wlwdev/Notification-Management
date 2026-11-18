package com.nsu.notificationmanagement.service;

import com.nsu.notificationmanagement.dao.NotificationDAO;
import com.nsu.notificationmanagement.dao.NotificationPreferenceDAO;
import com.nsu.notificationmanagement.model.Category;
import com.nsu.notificationmanagement.model.Channel;
import com.nsu.notificationmanagement.model.Notification;
import com.nsu.notificationmanagement.model.NotificationPreference;
import com.nsu.notificationmanagement.model.Status;
import com.nsu.notificationmanagement.util.Validator;

import java.util.List;
import java.util.Map;

public class NotificationService {

    public static final int MAX_RECIPIENT = 40;
    public static final int MAX_SUBJECT = 120;
    public static final int MAX_BODY = 500;

    private final NotificationDAO notificationDAO = new NotificationDAO();
    private final NotificationPreferenceDAO preferenceDAO = new NotificationPreferenceDAO();

    // Stores a SIMULATED notification. Nothing is really sent.
    // If the recipient's preferences block the channel, it is stored as SKIPPED.
    public Notification send(String recipient, Channel channel, Category category,
                             String subject, String body) {
        String r = Validator.requireText("Recipient", recipient, MAX_RECIPIENT);
        String s = Validator.requireText("Subject", subject, MAX_SUBJECT);
        String b = Validator.requireText("Message", body, MAX_BODY);
        if (channel == null) {
            throw new IllegalArgumentException("Channel must be selected.");
        }
        if (category == null) {
            throw new IllegalArgumentException("Category must be selected.");
        }

        NotificationPreference prefs = loadPreferences(r);
        Status status = resolveStatus(channel, prefs);
        return notificationDAO.insert(new Notification(r, channel, category, s, b, status, false));
    }

    // The key rule: channel enabled -> QUEUED, otherwise SKIPPED
    public static Status resolveStatus(Channel channel, NotificationPreference prefs) {
        return prefs.isEnabled(channel) ? Status.QUEUED : Status.SKIPPED;
    }

    // true if marked; false if it was not a QUEUED in-app notification
    public boolean markAsRead(long notificationId) {
        return notificationDAO.markRead(notificationId);
    }

    public List<Notification> search(String keyword, Channel channel,
                                     Status status, Category category) {
        return notificationDAO.search(keyword, channel, status, category);
    }

    public Map<Status, Integer> statusSummary() {
        return notificationDAO.countByStatus();
    }

    // Saved preferences, or the defaults (in-app ON, email ON, SMS OFF) if none exist
    public NotificationPreference loadPreferences(String username) {
        return preferenceDAO.find(username)
                .orElseGet(() -> NotificationPreference.defaults(username));
    }

    public void savePreferences(String username, boolean inApp, boolean email, boolean sms) {
        String u = Validator.requireText("Username", username, MAX_RECIPIENT);
        preferenceDAO.save(u, inApp, email, sms);
    }
    
        // Simulated email/SMS messages; channel = null means both
    public List<Notification> outbox(Channel channel) {
        return notificationDAO.findOutbox(channel);
    }
}