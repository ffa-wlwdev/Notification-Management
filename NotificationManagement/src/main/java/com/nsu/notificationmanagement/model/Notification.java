package com.nsu.notificationmanagement.model;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class Notification {

    private static final DateTimeFormatter DISPLAY =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final long id;
    private final String recipient;
    private final Channel channel;
    private final Category category;
    private final String subject;
    private final String body;
    private final Status status;
    private final boolean broadcast;
    private final OffsetDateTime createdAt;
    private final OffsetDateTime readAt;

    // For a NEW notification (the database fills in id and timestamps)
    public Notification(String recipient, Channel channel, Category category,
                        String subject, String body, Status status, boolean broadcast) {
        this(0, recipient, channel, category, subject, body, status, broadcast, null, null);
    }

    // For a notification LOADED from the database
    public Notification(long id, String recipient, Channel channel, Category category,
                        String subject, String body, Status status, boolean broadcast,
                        OffsetDateTime createdAt, OffsetDateTime readAt) {
        this.id = id;
        this.recipient = recipient;
        this.channel = channel;
        this.category = category;
        this.subject = subject;
        this.body = body;
        this.status = status;
        this.broadcast = broadcast;
        this.createdAt = createdAt;
        this.readAt = readAt;
    }

    public long getId() { return id; }
    public String getRecipient() { return recipient; }
    public Channel getChannel() { return channel; }
    public Category getCategory() { return category; }
    public String getSubject() { return subject; }
    public String getBody() { return body; }
    public Status getStatus() { return status; }
    public boolean isBroadcast() { return broadcast; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public OffsetDateTime getReadAt() { return readAt; }

    // Nicely formatted time for showing in tables later
    public String getCreatedAtDisplay() {
        return createdAt == null ? ""
                : createdAt.atZoneSameInstant(ZoneId.systemDefault()).format(DISPLAY);
    }

    @Override
    public String toString() {
        return "Notification{" + id + ", " + recipient + ", " + channel + ", " + status + "}";
    }
}