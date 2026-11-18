package com.nsu.notificationmanagement;

import com.nsu.notificationmanagement.dao.NotificationDAO;
import com.nsu.notificationmanagement.dao.NotificationPreferenceDAO;
import com.nsu.notificationmanagement.model.*;

import java.util.List;

public class DaoTest {
    public static void main(String[] args) {
        NotificationDAO dao = new NotificationDAO();
        NotificationPreferenceDAO prefDao = new NotificationPreferenceDAO();

        System.out.println("Status counts: " + dao.countByStatus());

        System.out.println("\nFinance notifications:");
        List<Notification> finance = dao.search(null, null, null, Category.FINANCE);
        finance.forEach(System.out::println);

        System.out.println("\nSearch 'deadline':");
        dao.search("deadline", null, null, null).forEach(System.out::println);

        System.out.println("\nPreferences for NSU123461: "
                + prefDao.find("NSU123461").map(p -> "sms=" + p.isSmsEnabled()).orElse("none"));
        System.out.println("Preferences for NOBODY: "
                + prefDao.find("NOBODY").isPresent());

        // This adds one new row to your table each time you run it.
        Notification saved = dao.insert(new Notification(
                "NSU123461", Channel.IN_APP, Category.SYSTEM,
                "DAO test", "Inserted from Java.", Status.QUEUED, false));
        System.out.println("\nInserted: " + saved + " at " + saved.getCreatedAtDisplay());

        System.out.println("Mark read worked? " + dao.markRead(saved.getId()));
        System.out.println("Mark read again (should be false)? " + dao.markRead(saved.getId()));
    }
}