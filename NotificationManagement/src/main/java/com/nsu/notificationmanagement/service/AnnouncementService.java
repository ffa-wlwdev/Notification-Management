package com.nsu.notificationmanagement.service;

import com.nsu.notificationmanagement.dao.NotificationDAO;
import com.nsu.notificationmanagement.model.Category;
import com.nsu.notificationmanagement.model.Channel;
import com.nsu.notificationmanagement.model.Notification;
import com.nsu.notificationmanagement.model.Status;
import com.nsu.notificationmanagement.util.Validator;

import java.util.List;

public class AnnouncementService {

    public static final String BROADCAST_RECIPIENT = "ALL";

    private final NotificationDAO notificationDAO = new NotificationDAO();

    public Notification publish(String subject, String body) {
        String s = Validator.requireText("Subject", subject, NotificationService.MAX_SUBJECT);
        String b = Validator.requireText("Message", body, NotificationService.MAX_BODY);
        return notificationDAO.insert(new Notification(
                BROADCAST_RECIPIENT, Channel.IN_APP, Category.SYSTEM, s, b, Status.QUEUED, true));
    }

    public List<Notification> list() {
        return notificationDAO.findBroadcasts();
    }
}