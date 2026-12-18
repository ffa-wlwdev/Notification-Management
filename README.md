# Module 16 – Notification & Communication Management

**CSE215.11 FALL 2026 MFT – Team 16**

**Team members:** Farin Fathmiul Alam | Iffijenia Jahan Joarder

A JavaFX desktop application backed by PostgreSQL. Administrators can publish announcements, send simulated notifications, manage channel preferences, and browse notification history.

**Important:** Email and SMS are simulated. Messages are stored in PostgreSQL and displayed in an outbox preview. Nothing is actually sent.

---

## 1. Technology Stack

- Java 21
- JavaFX 21.0.5
- PostgreSQL
- JDBC (PostgreSQL driver 42.7.4)
- Maven
- JUnit 5
- NetBeans IDE

## 2. Features

| Screen                 | Functionality                                                                      |
|------------------------|------------------------------------------------------------------------------------|
| Dashboard              | Displays total, queued, read and skipped notifications, plus announcement count.   |
| Announcements          | Publish and view broadcast announcements.                                          |
| Send Notification      | Send simulated in-app, email or SMS notifications.                                 |
| Simulated Outbox       | View simulated email/SMS messages and previews.                                    |
| Notification History   | Search and filter notifications by keyword, channel, status and category.          |
| Preferences            | Manage individual users' in-app, email and SMS preferences.                        |

## 3. Business Rules

- Default preferences for users without a saved preference row:
  - In-app: ON
  - Email: ON
  - SMS: OFF
- If a recipient has disabled a particular channel, the notification is still stored but receives the status `SKIPPED`.
- Only `QUEUED` in-app notifications can be marked as `READ`.
- Recipients do not require an existing user account. This allows applicants and other external recipients to receive notifications.
- Email and SMS delivery are simulated.

## 4. Project Structure

```
Notification-Management/
│
├── README.md
├── .gitignore
│
├── database/
│   ├── schema.sql
│   └── seed.sql
│
└── NotificationManagement/
    ├── pom.xml
    ├── README.md
    │
    └── src/
        ├── main/
        │   ├── java/com/nsu/notificationmanagement/
        │   │   ├── controller/
        │   │   ├── dao/
        │   │   ├── model/
        │   │   ├── service/
        │   │   ├── util/
        │   │   ├── MainApp.java
        │   │   └── Launcher.java
        │   │
        │   └── resources/
        │       ├── main.fxml
        │       ├── styles.css
        │       └── db.properties.example
        │
        └── test/
            └── java/
```

### Architecture

The project follows a layered architecture:

- **Model:** Represents notification data, preferences, categories, channels and statuses.
- **DAO:** Handles PostgreSQL database operations.
- **Service:** Implements business logic, validation and notification rules.
- **Controller:** Handles JavaFX UI interactions.
- **Util:** Contains database connection and validation utilities.

## 5. Database Setup

### Requirements

Install PostgreSQL and ensure the PostgreSQL server is running, then create a database. For example:

```
CREATE DATABASE nsu_rds;
```

The default configuration example uses:

- Host: `localhost`
- Port: `1989`
- Database: `nsu_rds`

Change these values if your PostgreSQL installation uses a different port or database name.


### Creating the tables

Open pgAdmin, select your database, and open Query Tool. Then, execute the following files in this order:

1. `database/schema.sql`
2. `database/seed.sql`

The schema creates two tables:

- `notifications`
- `notification_preferences`

The seed file inserts 13 sample notifications and 7 preference records for demonstration.

The schema uses `CREATE TABLE IF NOT EXISTS`, and the seed script includes safeguards against duplicating its sample records when rerun.

### Database configuration

In file explorer, navigate to:

```
NotificationManagement/src/main/resources/
```

Copy:

```
db.properties.example
```

Create a new file named:

```
db.properties
```

Edit the configuration:

```
db.url=jdbc:postgresql://localhost:1989/nsu_rds
db.user=postgres
db.password=YOUR_POSTGRES_PASSWORD
```

Where you'll edit the username, password, port and database name with your own PostgreSQL configuration.

**IMPORTANT:** Never upload `db.properties` to GitHub. It contains local database credentials and is already excluded through `.gitignore`.


The application loads this file from the classpath resources directory.



## 6. Running the Application (Git Bash)

### Step 1: Open Git Bash

Navigate to the project directory.

The following is the original directory used during development:

```
cd "/c/Users/Sanjana/Documents/CSE215 THEORY/NSU_RDS_TEAM16/NotificationManagement/NotificationManagement"
```

If the project is stored somewhere else, replace the directory with your actual project location.


### Step 2: Verify the directory

Run:

```
ls
```

You should see:

```
pom.xml
src/
nbactions.xml
```

Make sure you are inside the `NotificationManagement` folder, not the outer repository folder.


### Step 3: Run the application

In Git Bash, execute:

```
mvn clean javafx:run
```

Maven will clean the previous build, resolve dependencies and launch the JavaFX application.

**Alternative:** Open the `NotificationManagement` folder as a Maven project in NetBeans, reload the POM, and run `MainApp`.

### Running the tests

To execute the JUnit tests:

```
mvn test
```

The existing unit tests do not require a running database.


## 7. Integration with Other Modules

Notification Management is designed to function as an independent module within the larger NSU RDS project.

Other modules should communicate with this module through its service layer rather than directly inserting or modifying records in its database tables.

### Main integration point: NotificationService

The primary service class is:

```
com.nsu.notificationmanagement.service.NotificationService
```

Other modules can use:

```
NotificationService.send(
    String recipient,
    Channel channel,
    Category category,
    String subject,
    String body
)
```

The method validates the input, checks the recipient's preferences, determines the notification status and stores the notification in PostgreSQL.



### Step 1: Make the module available to other projects

From the `NotificationManagement` directory, run:

```
mvn clean install
```

This builds the project and installs its Maven artifact into your local Maven repository.

The project coordinates are:

```
<groupId>com.nsu</groupId>
<artifactId>notification-management</artifactId>
<version>1.0-SNAPSHOT</version>
```

### Step 2: Add the dependency to another module

In the other module's `pom.xml`, add:

```
<dependency>
    <groupId>com.nsu</groupId>
    <artifactId>notification-management</artifactId>
    <version>1.0-SNAPSHOT</version>
</dependency>
```

Maven can then resolve the notification module from the local repository, provided it has been installed there.


### Step 3: Import the service and models


Example imports:

```
import com.nsu.notificationmanagement.service.NotificationService;
import com.nsu.notificationmanagement.model.Notification;
import com.nsu.notificationmanagement.model.Channel;
import com.nsu.notificationmanagement.model.Category;
import com.nsu.notificationmanagement.model.Status;
```

### Step 4: Use the notification service


Example: Finance module notifying a student about a generated invoice.

```
NotificationService notificationService =
        new NotificationService();

Notification notification = notificationService.send(
        "NSU123461",
        Channel.IN_APP,
        Category.FINANCE,
        "Invoice Generated",
        "Your tuition invoice has been generated."
);

System.out.println(notification.getStatus());
```


The service automatically checks the recipient's preferences.

### Possible statuses:

- `QUEUED`: The recipient has enabled the selected channel.
- `SKIPPED`: The recipient has disabled the selected channel.

### Available channels

```
Channel.IN_APP
Channel.EMAIL_SIM
Channel.SMS_SIM
```

### Available categories

```
Category.REGISTRATION
Category.GRADE
Category.FINANCE
Category.ADMISSION
Category.SYSTEM
```

### Other available service methods

```
// Search notifications
notificationService.search(keyword, channel, status, category);

// Load a user's notification preferences
notificationService.loadPreferences(username);

// Save a user's notification preferences
notificationService.savePreferences(username, inApp, email, sms);

// Mark a notification as read
notificationService.markAsRead(notificationId);

// Get notification counts by status
notificationService.statusSummary();

// Retrieve simulated email/SMS messages
notificationService.outbox(channel);
```


### Important integration requirements

For integration with the larger project:

1. The consuming module must have access to the notification module's Maven artifact.
2. The modules must connect to the agreed shared PostgreSQL database, or otherwise use a coordinated database configuration.
3. The notification module's `schema.sql` must be executed in the target database.
4. The consuming application must provide a classpath `db.properties` configuration for the notification module's database connection.
5. Other modules should call `NotificationService` rather than directly modifying `notifications` or `notification_preferences`.

**Note:** `mvn install` makes the module available locally. It does not automatically connect separate computers or GitHub repositories. For team-wide integration, the group will need to agree on a shared repository/build arrangement or distribute the Maven artifact through a shared repository.

The final integration structure should follow the overall project architecture agreed upon by the team and faculty.


## 8. Demo Instructions

Suggested demonstration sequence:

### 1. Dashboard
Show the initial seeded notification counts:

- Total: 13
- Queued: 10
- Read: 2
- Skipped: 1
- Announcements: 2

### 2. Announcements
- Click the add/drop reminder template.
- Publish the announcement.
- Demonstrate validation by attempting to publish with an empty subject.

### 3. Send Notification

Demonstrate the preference rules:

| Recipient | Channel   | Expected result |
|-----------|-----------|-----------------|
| NSU123461 | SMS_SIM   | QUEUED          |
| NSU123462 | SMS_SIM   | SKIPPED         |
| NEWUSER   | EMAIL_SIM | QUEUED          |
| NEWUSER   | SMS_SIM   | SKIPPED         |

### 4. Simulated Outbox
Select newly created messages and show their previews.

Demonstrate the skipped notification explanation.

### 5. Preferences
- Load `NEWUSER2`.
- Enable SMS and save.
- Send an SMS to `NEWUSER2`: QUEUED.
- Disable SMS and save.
- Send another SMS: SKIPPED.

### 6. Notification History
- Search for `deadline`.
- Filter by SMS_SIM.
- Filter by SKIPPED.
- Filter by FINANCE.
- Select a queued in-app notification and mark it as read.

### 7. Dashboard
Refresh the dashboard and demonstrate the updated counts.

## 9. Resetting PostgreSQL Demo Data

The following SQL commands are used to reset the application to its initial demonstration state.

Open pgAdmin, select `nsu_rds`, and execute:

```sql
-- Remove notifications created after the original seed records
DELETE FROM notifications
WHERE notification_id > 13;

-- Remove the preference changes made during the demonstration
DELETE FROM notification_preferences
WHERE username = 'NEWUSER2';

-- Restore the original status of notification ID 3
UPDATE notifications
SET status = 'QUEUED',
    read_at = NULL
WHERE notification_id = 3;
```

### Important notes about modifying the reset commands

These commands assume the original seeded notification records have IDs 1–13 and that notification ID 3 is the record you want to restore.

PostgreSQL identity IDs can differ if the database has been populated, reset or modified previously.

Before running the commands, check the existing records:

```
SELECT notification_id, recipient, subject, status
FROM notifications
ORDER BY notification_id;
```

If you have additional records that you want to preserve:

- Change `notification_id > 13` to the appropriate cutoff, or use a more specific deletion condition.
- Change `NEWUSER2` to the username whose preferences you want to reset.
- Change notification ID `3` to the actual notification ID you want to restore.
- Check the affected records before executing any DELETE statement.

**Warning:** The DELETE statement permanently removes matching rows. It should not be used on a shared group database without coordinating with the other modules.


### Complete database reset (optional)

If you want to completely recreate the database for a fresh demonstration, you can drop and recreate the two module-owned tables, then execute `schema.sql` and `seed.sql` again.

Only do this in your own demonstration database, not in a shared database containing other modules' data.


## 10. Known Limitations / Future Work

- No login system is implemented yet.
- Notification history currently displays all notifications.
- Email and SMS delivery are simulated.
- Integration with other modules is through `NotificationService`.
- User authentication and recipient-specific access control can be incorporated when the larger project is integrated.

--- END OF FILE. ---
