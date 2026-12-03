package com.nsu.notificationmanagement;

import com.nsu.notificationmanagement.model.*;
import com.nsu.notificationmanagement.service.AnnouncementService;
import com.nsu.notificationmanagement.service.NotificationService;

public class ServiceTest {
    public static void main(String[] args) {
        NotificationService service = new NotificationService();
        AnnouncementService announcements = new AnnouncementService();

        // SMS disabled for this user -> SKIPPED
        show("NSU123462 SMS (opted out)", service.send("NSU123462", Channel.SMS_SIM,
                Category.FINANCE, "Test", "SMS should be skipped."));

        // SMS enabled for this user -> QUEUED
        show("NSU123461 SMS (opted in)", service.send("NSU123461", Channel.SMS_SIM,
                Category.REGISTRATION, "Test", "SMS should be queued."));

        // Unknown user -> defaults: SMS OFF, email ON
        show("NEWUSER SMS (defaults)", service.send("NEWUSER", Channel.SMS_SIM,
                Category.SYSTEM, "Test", "Default: SMS off."));
        show("NEWUSER email (defaults)", service.send("NEWUSER", Channel.EMAIL_SIM,
                Category.SYSTEM, "Test", "Default: email on."));

        // STF001 has email turned off
        show("STF001 email (opted out)", service.send("STF001", Channel.EMAIL_SIM,
                Category.SYSTEM, "Test", "Email should be skipped."));

        // Validation: empty subject must be rejected
        try {
            service.send("NSU123461", Channel.IN_APP, Category.SYSTEM, "   ", "Body");
            System.out.println("ERROR: empty subject was accepted!");
        } catch (IllegalArgumentException e) {
            System.out.println("\nRejected as expected: " + e.getMessage());
        }

        // Announcement
        announcements.publish("Service test announcement", "Hello everyone.");
        System.out.println("\nAnnouncements stored: " + announcements.list().size());

        System.out.println("Status counts: " + service.statusSummary());
    }

    private static void show(String label, Notification n) {
        System.out.println(label + " -> " + n.getStatus());
    }
}