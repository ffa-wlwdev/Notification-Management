package com.nsu.notificationmanagement.model;

import java.time.OffsetDateTime;

public class NotificationPreference {

    private final String username;
    private final boolean inAppEnabled;
    private final boolean emailEnabled;
    private final boolean smsEnabled;
    private final OffsetDateTime updatedAt;

    public NotificationPreference(String username, boolean inAppEnabled,
                                  boolean emailEnabled, boolean smsEnabled,
                                  OffsetDateTime updatedAt) {
        this.username = username;
        this.inAppEnabled = inAppEnabled;
        this.emailEnabled = emailEnabled;
        this.smsEnabled = smsEnabled;
        this.updatedAt = updatedAt;
    }

    // Used when a user has no saved row: in-app ON, email ON, SMS OFF
    public static NotificationPreference defaults(String username) {
        return new NotificationPreference(username, true, true, false, null);
    }

    // Is this channel allowed for this user?
    public boolean isEnabled(Channel channel) {
        switch (channel) {
            case IN_APP:    return inAppEnabled;
            case EMAIL_SIM: return emailEnabled;
            case SMS_SIM:   return smsEnabled;
            default:        return false;
        }
    }

    public String getUsername() { return username; }
    public boolean isInAppEnabled() { return inAppEnabled; }
    public boolean isEmailEnabled() { return emailEnabled; }
    public boolean isSmsEnabled() { return smsEnabled; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; }
}