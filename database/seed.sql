-- =====================================================================
-- NSU RDS 2026 - sample data for module 16 (Notification & Communication).
--
-- Canonical seed (BUILD-ALL-20-MODULES.md "Notifications (16)"): ~12
-- messages across the three channels (IN_APP / EMAIL_SIM / SMS_SIM) and
-- all five categories (REGISTRATION / GRADE / FINANCE / ADMISSION /
-- SYSTEM), plus channel preferences for several demo users.
--
-- Delivery is SIMULATED: messages are queued and stored, never actually
-- sent (course safety guidelines).
--
-- Idempotency: `notifications` has no natural unique key (IDENTITY pk),
-- so the message block is guarded by a marker-row check inside one DO
-- block (re-running never duplicates). The preferences use the natural
-- key (username) with ON CONFLICT DO NOTHING.
--
-- Cross-module consistency:
-- * add/drop deadline 2026-11-30 matches module 05's FALL2026 rule;
-- * NSU123463's 33000.00 balance and NSU123464 UNPAID match module 13;
-- * NSU123465's active HIGH hold matches module 14;
-- * APP0007 (ACCEPTED) and APP0001 (PENDING) match module 15 - both are
--   recipients WITHOUT user accounts, demonstrating the contract rule.
-- =====================================================================

-- Channel preferences (defaults when a user has no row: in-app ON, email ON, SMS OFF).
INSERT INTO notification_preferences (username, inapp_enabled, email_enabled, sms_enabled) VALUES
    ('NSU123456', true,  true,  false),   -- explicit defaults
    ('NSU123461', true,  true,  true),    -- SMS opted-in (seeded SMS reminder below)
    ('NSU123462', true,  true,  false),   -- SMS off (seeded SKIPPED demo below)
    ('NSU123464', true,  true,  false),
    ('FAC001',    true,  true,  false),
    ('STF001',    true,  false, false),   -- email opt-out demo
    ('admin',     true,  true,  false)
ON CONFLICT (username) DO NOTHING;

-- 13 canonical messages: 8 IN_APP / 3 EMAIL_SIM / 2 SMS_SIM across the five
-- categories; 2 READ history rows, 10 QUEUED, 1 SKIPPED (SMS default-off demo).
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM notifications
                   WHERE subject = 'FALL2026 add/drop window closes 2026-11-30') THEN
        INSERT INTO notifications
            (recipient, channel, category, subject, body, status, is_broadcast,
             created_at, read_at)
        VALUES
            ('NSU123456', 'IN_APP', 'REGISTRATION',
             'Registration confirmed: CSE215-02 (FALL2026)',
             'You are registered for CSE215-02 in FALL2026 (3.0 credits).',
             'READ', false, '2026-11-02 09:15:00+06', '2026-11-02 10:02:00+06'),

            ('NSU123461', 'SMS_SIM', 'REGISTRATION',
             'Add/drop deadline reminder',
             'The FALL2026 add/drop window closes on 2026-11-30.',
             'QUEUED', false, '2026-11-06 09:00:00+06', NULL),

            ('NSU123463', 'IN_APP', 'FINANCE',
             'Outstanding balance: BDT 33000.00',
             'Your FALL2026 invoice is partially paid; BDT 33000.00 remains due.',
             'QUEUED', false, '2026-11-05 10:30:00+06', NULL),

            ('NSU123464', 'EMAIL_SIM', 'FINANCE',
             'FALL2026 invoice generated',
             'Your FALL2026 invoice has been generated and is currently unpaid.',
             'QUEUED', false, '2026-11-04 09:05:00+06', NULL),

            ('NSU123465', 'IN_APP', 'FINANCE',
             'Financial hold active (HIGH)',
             'A HIGH financial hold is active on your account; registration is blocked until it is released.',
             'QUEUED', false, '2026-11-05 11:00:00+06', NULL),

            ('NSU123460', 'IN_APP', 'GRADE',
             'Spring 2026 grades approved',
             'All your SPRING2026 final grades have been approved and published.',
             'READ', false, '2026-07-02 10:00:00+06', '2026-07-02 18:20:00+06'),

            ('NSU123468', 'EMAIL_SIM', 'GRADE',
             'Grade correction processed',
             'A grade correction was processed on your SPRING2026 record; the corrected letter is now official.',
             'QUEUED', false, '2026-07-10 09:30:00+06', NULL),

            ('APP0007', 'IN_APP', 'ADMISSION',
             'Application accepted - welcome to NSU',
             'Your SPRING2027 application was accepted. Visit the admission office to complete enrollment.',
             'QUEUED', false, '2026-11-08 15:45:00+06', NULL),

            ('APP0001', 'EMAIL_SIM', 'ADMISSION',
             'Application received (APP0001)',
             'We received your SPRING2027 application and will review it shortly.',
             'QUEUED', false, '2026-10-28 09:10:00+06', NULL),

            ('ALL', 'IN_APP', 'SYSTEM',
             'FALL2026 add/drop window closes 2026-11-30',
             'Reminder: the FALL2026 add/drop window closes on 2026-11-30 (module 05 rules).',
             'QUEUED', true, '2026-11-06 08:00:00+06', NULL),

            ('ALL', 'IN_APP', 'SYSTEM',
             'Scheduled maintenance notice (simulated)',
             'The portal will be briefly unavailable during the next scheduled maintenance window.',
             'QUEUED', true, '2026-11-10 08:00:00+06', NULL),

            ('FAC001', 'IN_APP', 'SYSTEM',
             'Marks entry window open (FALL2026)',
             'Marks entry is open for your FALL2026 sections.',
             'QUEUED', false, '2026-11-09 09:00:00+06', NULL),

            ('NSU123462', 'SMS_SIM', 'FINANCE',
             'SMS not enabled (demo)',
             'This message was stored but SKIPPED because SMS is not enabled for this recipient.',
             'SKIPPED', false, '2026-11-05 10:35:00+06', NULL);
    END IF;
END $$;
