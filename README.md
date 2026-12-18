\# Module 16 - Notification \& Communication Management



CSE215.11 FALL 2026 MFT - Team 16

Team members: Farin Fathmiul Alam | Iffijenia Jahan Joarder



A JavaFX desktop application backed by PostgreSQL. Administrators publish

announcements, the system stores simulated notifications that respect each

user's channel preferences, and users can browse and search notification history.



\*\*Email and SMS are simulated.\*\* Messages are stored in the database and shown in

an outbox preview. Nothing is ever really sent.



\## Tech stack



\- Java (compiled for Java 21; developed on JDK 27)

\- JavaFX 21 (UI), PostgreSQL (database), JDBC (pgJDBC 42.7.4)

\- Maven for dependencies, JUnit 5 for tests, NetBeans as the IDE



\## Features



| Screen | What it does |

|---|---|

| Dashboard | Status report: total, queued, read and skipped notifications, plus announcement count |

| Announcements | Publish a broadcast announcement (with an add/drop reminder template) and list past ones |

| Send Notification | Send an in-app, email or SMS notification; the result shows QUEUED or SKIPPED |

| Simulated Outbox | Lists simulated email/SMS messages with an email or text-message preview |

| Notification History | Search by keyword; filter by channel, status and category; mark in-app messages as read |

| Preferences | Per-user opt-in/opt-out for in-app, email and SMS |



\## Key rules



\- Defaults when a user has no preference row: in-app ON, email ON, SMS OFF.

\- If the recipient's preferences do not allow the channel, the notification is

&#x20; still stored but with status `SKIPPED`.

\- Only `QUEUED` in-app notifications can be marked `READ`.

\- Recipients do not need a user account (for example, applicants), so there is

&#x20; deliberately no foreign key to the users table.



\## Design decisions



\- \*\*Announcements\*\* have no table of their own. An announcement is a broadcast

&#x20; row in `notifications` (recipient `ALL`, channel `IN\_APP`, category `SYSTEM`,

&#x20; `is\_broadcast = true`).

\- Other modules should call `NotificationService.send(...)` instead of writing to

&#x20; the tables directly. This module owns `notifications` and `notification\_preferences`.

\- Layers: `model` (data), `dao` (SQL only), `service` (rules and validation),

&#x20; `controller` + `main.fxml` (UI), `util` (connection, validation).



\## Setup



1\. Install JDK, PostgreSQL, and NetBeans (or any Maven-capable IDE).

2\. Create a PostgreSQL database (for example `nsu\_rds`).

3\. Rename files `16_notification_data.sql` to `seed.sql` and `16_notification.sql` to `schema.sql`.

4\. In pgAdmin's Query Tool, run `database/schema.sql`, then `database/seed.sql`.

&#x20;  The seed adds 13 notifications and 7 preference rows.

5\. Copy `src/main/resources/db.properties.example` to `db.properties` in the same

&#x20;  folder and set your own URL (host, port, database name), user and password.

&#x20;  `db.properties` is ignored by Git and must not be committed.

6\. Open the Maven project in NetBeans, Reload POM, then run the launcher class.
7\. Alternatively, open Git Bash, and go to the NotificationManagement folder (type: cd "/c/Users/Sanjana/Documents/CSE215 THEORY/NSU_RDS_TEAM16/NotificationManagement/NotificationManagement") then check with ls to see if you're in the right directory.
8\. Run `mvn clean javafx:run`.



\## Tests



Run `mvn test` (or right-click the project, then Test). The unit tests do not need

a database.



\## Demo script (about 5 minutes)



1\. \*\*Dashboard:\*\* show Total 13, Queued 10, Read 2, Skipped 1, and 2 announcements.

2\. \*\*Announcements:\*\* click "Use add/drop reminder template", publish it, and show

&#x20;  the new row. Try publishing with an empty subject to show validation.

3\. \*\*Send Notification, rule demo:\*\*

&#x20;  - `NSU123461`, SMS\_SIM: QUEUED (SMS opted in).

&#x20;  - `NSU123462`, SMS\_SIM: SKIPPED (SMS off).

&#x20;  - `NEWUSER`, EMAIL\_SIM: QUEUED, and SMS\_SIM: SKIPPED (defaults apply).

4\. \*\*Simulated Outbox:\*\* click the new messages and show the email and SMS previews,

&#x20;  including the "Not delivered" note on skipped rows.

5\. \*\*Preferences:\*\* load `NEWUSER2`, tick SMS, save. Send an SMS to `NEWUSER2`:

&#x20;  QUEUED. Untick, save, send again: SKIPPED.

6\. \*\*History:\*\* search `deadline`; filter by SMS\_SIM, SKIPPED and FINANCE; select an

&#x20;  in-app QUEUED row and click "Mark selected as read".

7\. \*\*Dashboard:\*\* refresh and show the counts have changed.



\## Resetting demo data



```sql

DELETE FROM notifications WHERE notification\_id > 13;

DELETE FROM notification\_preferences WHERE username = 'NEWUSER2';

UPDATE notifications SET status = 'QUEUED', read\_at = NULL WHERE notification\_id = 3;

```



\## Known limitations / future work



\- No login: History shows all notifications, so filter by recipient with search.

\- Email and SMS are simulated only, by design.

\- Integration with other modules is through `NotificationService.send(...)`.

