package com.nsu.notificationmanagement.service;

import com.nsu.notificationmanagement.model.Category;
import com.nsu.notificationmanagement.model.Channel;
import com.nsu.notificationmanagement.model.NotificationPreference;
import com.nsu.notificationmanagement.model.Status;
import com.nsu.notificationmanagement.util.Validator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// These tests do not need a database.
class NotificationServiceTest {

    @Test
    void defaultsAreInAppOnEmailOnSmsOff() {
        NotificationPreference p = NotificationPreference.defaults("NSU999");
        assertTrue(p.isEnabled(Channel.IN_APP));
        assertTrue(p.isEnabled(Channel.EMAIL_SIM));
        assertFalse(p.isEnabled(Channel.SMS_SIM));
    }

    @Test
    void disabledSmsIsSkipped() {
        NotificationPreference p = NotificationPreference.defaults("NSU999");
        assertEquals(Status.SKIPPED, NotificationService.resolveStatus(Channel.SMS_SIM, p));
    }

    @Test
    void enabledChannelsAreQueued() {
        NotificationPreference p = NotificationPreference.defaults("NSU999");
        assertEquals(Status.QUEUED, NotificationService.resolveStatus(Channel.IN_APP, p));
        assertEquals(Status.QUEUED, NotificationService.resolveStatus(Channel.EMAIL_SIM, p));
    }

    @Test
    void explicitSmsOptInIsQueued() {
        NotificationPreference p = new NotificationPreference("NSU123461", true, true, true, null);
        assertEquals(Status.QUEUED, NotificationService.resolveStatus(Channel.SMS_SIM, p));
    }

    @Test
    void emailOptOutIsSkipped() {
        NotificationPreference p = new NotificationPreference("STF001", true, false, false, null);
        assertEquals(Status.SKIPPED, NotificationService.resolveStatus(Channel.EMAIL_SIM, p));
    }

    @Test
    void emptySubjectIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> Validator.requireText("Subject", "   ", NotificationService.MAX_SUBJECT));
        assertThrows(IllegalArgumentException.class,
                () -> Validator.requireText("Subject", null, NotificationService.MAX_SUBJECT));
    }

    @Test
    void tooLongTextIsRejected() {
        String tooLong = "x".repeat(NotificationService.MAX_SUBJECT + 1);
        assertThrows(IllegalArgumentException.class,
                () -> Validator.requireText("Subject", tooLong, NotificationService.MAX_SUBJECT));
    }

    @Test
    void textIsTrimmed() {
        assertEquals("hello", Validator.requireText("Subject", "  hello  ", 10));
    }

    // send() validates before it touches the database, so these never reach PostgreSQL
    @Test
    void sendRejectsEmptySubject() {
        NotificationService service = new NotificationService();
        assertThrows(IllegalArgumentException.class, () ->
                service.send("NSU123461", Channel.IN_APP, Category.SYSTEM, "  ", "Body"));
    }

    @Test
    void sendRejectsMissingChannel() {
        NotificationService service = new NotificationService();
        assertThrows(IllegalArgumentException.class, () ->
                service.send("NSU123461", null, Category.SYSTEM, "Subject", "Body"));
    }
}