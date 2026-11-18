-- =====================================================================
-- NSU RDS 2026 - schema for module 16 (Notification & Communication).
--
-- Module 16 - table owner: module 16.
-- Tables: notifications, notification_preferences.
--
-- CONVENTIONS (INTEGRATION.md §4) - kept:
-- * Idempotent: CREATE TABLE IF NOT EXISTS / CREATE INDEX IF NOT EXISTS,
--   so setup-db.py can be re-run safely.
-- * This module OWNS these tables; other modules never write them
--   (consumers 08/10/13/15/20 go through the shared NotificationService
--   contract instead).
-- * Timestamps: TIMESTAMPTZ - synthetic data only.
--
-- DELIBERATE DESIGN (INTEGRATION.md §3): `notifications.recipient` has NO
-- foreign key to module 01's `users` - the shared contract requires that
-- send() stores messages even for recipients WITHOUT accounts (e.g.
-- applicants). `notification_preferences.username` follows the same rule.
--
-- Delivery of email/SMS is SIMULATED: messages are queued and stored,
-- never actually sent (course safety guidelines). status:
--   QUEUED  - stored and (for in-app) visible to the recipient
--   READ    - the recipient has read it (read_at set)
--   SKIPPED - stored but skipped: the recipient's channel preferences
--             (or the documented defaults: in-app ON, email ON, SMS OFF)
--             do not allow that channel
-- =====================================================================

CREATE TABLE IF NOT EXISTS notifications (
    notification_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    recipient       VARCHAR(40)  NOT NULL,
    channel         VARCHAR(10)  NOT NULL
                    CHECK (channel IN ('IN_APP', 'EMAIL_SIM', 'SMS_SIM')),
    category        VARCHAR(20)  NOT NULL
                    CHECK (category IN ('REGISTRATION', 'GRADE', 'FINANCE',
                                        'ADMISSION', 'SYSTEM')),
    subject         VARCHAR(120) NOT NULL,
    body            VARCHAR(500) NOT NULL,
    status          VARCHAR(10)  NOT NULL DEFAULT 'QUEUED'
                    CHECK (status IN ('QUEUED', 'READ', 'SKIPPED')),
    is_broadcast    BOOLEAN      NOT NULL DEFAULT false,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    read_at         TIMESTAMPTZ  NULL
);

CREATE INDEX IF NOT EXISTS idx_notifications_recipient ON notifications (recipient);
CREATE INDEX IF NOT EXISTS idx_notifications_status    ON notifications (status);
CREATE INDEX IF NOT EXISTS idx_notifications_category  ON notifications (category);

-- Per-username channel opt-ins. Defaults when no row exists:
-- in-app ON, email ON, SMS OFF (enforced in the service layer).
CREATE TABLE IF NOT EXISTS notification_preferences (
    username      VARCHAR(40) NOT NULL PRIMARY KEY,
    inapp_enabled BOOLEAN     NOT NULL DEFAULT true,
    email_enabled BOOLEAN     NOT NULL DEFAULT true,
    sms_enabled   BOOLEAN     NOT NULL DEFAULT false,
    updated_at    TIMESTAMPTZ NOT NULL DEFAULT now()
);
