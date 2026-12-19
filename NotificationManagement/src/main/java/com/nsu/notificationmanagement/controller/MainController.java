package com.nsu.notificationmanagement.controller;

import com.nsu.notificationmanagement.dao.DataAccessException;
import com.nsu.notificationmanagement.model.Category;
import com.nsu.notificationmanagement.model.Channel;
import com.nsu.notificationmanagement.model.Notification;
import com.nsu.notificationmanagement.model.Status;
import com.nsu.notificationmanagement.service.AnnouncementService;
import com.nsu.notificationmanagement.service.NotificationService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Button;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import com.nsu.notificationmanagement.model.NotificationPreference;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Tab;
import java.util.List;
import java.util.Map;

public class MainController {

    private final NotificationService notificationService = new NotificationService();
    private final AnnouncementService announcementService = new AnnouncementService();

    @FXML private TabPane tabPane;

    // Dashboard
    @FXML private Label totalLabel, queuedLabel, readLabel, skippedLabel, announcementCountLabel;

    // Announcements
    @FXML private TextField annSubjectField;
    @FXML private TextArea annBodyArea;
    @FXML private TableView<Notification> annTable;
    @FXML private TableColumn<Notification, String> annDateCol, annSubjectCol, annBodyCol;
    @FXML private Tab announcementsTab;
    @FXML private VBox latestBox;
    @FXML private Label latestSubjectLabel, latestBodyLabel, latestDateLabel;
    
    // Send Notification
    @FXML private TextField sendRecipientField, sendSubjectField;
    @FXML private TextArea sendBodyArea;
    @FXML private ComboBox<Category> sendCategoryCombo;
    @FXML private ComboBox<Channel> sendChannelCombo;
    @FXML private Label sendResultLabel;

    // Simulated Outbox
    @FXML private ComboBox<String> outboxFilterCombo;
    @FXML private TableView<Notification> outboxTable;
    @FXML private TableColumn<Notification, String> oIdCol, oTypeCol, oToCol,
            oSubjectCol, oStatusCol, oDateCol;
    @FXML private VBox previewBox;
    @FXML private Label previewHeaderLabel, previewBodyLabel, previewStatusLabel;

    // History
    @FXML private TextField historyKeywordField;
    @FXML private ComboBox<String> historyChannelCombo, historyStatusCombo, historyCategoryCombo;
    @FXML private TableView<Notification> historyTable;
    @FXML private TableColumn<Notification, String> hIdCol, hRecipientCol, hChannelCol,
            hCategoryCol, hSubjectCol, hStatusCol, hDateCol;
    @FXML private Label historyCountLabel;
    
        // Preferences
    @FXML private TextField prefUsernameField;
    @FXML private CheckBox prefInAppCheck, prefEmailCheck, prefSmsCheck;
    @FXML private Label prefResultLabel;
    
        // Sidebar
    @FXML private Button navDashboard, navWrite, navAnnouncements, navSend,
            navOutbox, navHistory, navPrefs;
    private List<Button> navButtons;

    private static final String FILTER_ALL = "All simulated";
    private static final String FILTER_EMAIL = "Email only";
    private static final String FILTER_SMS = "SMS only";
    private static final String ALL = "All";

    // Runs automatically when the window loads
    @FXML
    private void initialize() {
        // Announcement table
        annDateCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCreatedAtDisplay()));
        annSubjectCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSubject()));
        annBodyCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getBody()));
        annTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        // Send tab dropdowns
        sendCategoryCombo.setItems(FXCollections.observableArrayList(Category.values()));
        sendCategoryCombo.setValue(Category.SYSTEM);
        sendChannelCombo.setItems(FXCollections.observableArrayList(Channel.values()));
        sendChannelCombo.setValue(Channel.IN_APP);

        // Outbox table
        oIdCol.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getId())));
        oTypeCol.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getChannel() == Channel.EMAIL_SIM ? "Email" : "SMS"));
        oToCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRecipient()));
        oSubjectCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSubject()));
        oStatusCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus().name()));
        oDateCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCreatedAtDisplay()));
        outboxTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        outboxFilterCombo.setItems(FXCollections.observableArrayList(
                FILTER_ALL, FILTER_EMAIL, FILTER_SMS));
        outboxFilterCombo.setValue(FILTER_ALL);

        outboxTable.getSelectionModel().selectedItemProperty()
                .addListener((obs, oldRow, newRow) -> showPreview(newRow));
        showPreview(null);

        // History table
        hIdCol.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getId())));
        hRecipientCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRecipient()));
        hChannelCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getChannel().name()));
        hCategoryCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCategory().name()));
        hSubjectCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSubject()));
        hStatusCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus().name()));
        hDateCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCreatedAtDisplay()));
        historyTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        // History filter dropdowns: "All" plus every enum value
        historyChannelCombo.setItems(withAll(Channel.values()));
        historyStatusCombo.setItems(withAll(Status.values()));
        historyCategoryCombo.setItems(withAll(Category.values()));
        historyChannelCombo.setValue(ALL);
        historyStatusCombo.setValue(ALL);
        historyCategoryCombo.setValue(ALL);
                // Search as you type in the keyword box
        historyKeywordField.textProperty()
                .addListener((obs, oldText, newText) -> safely(this::runSearch));

        // Refresh the data whenever the user switches tab
        tabPane.getSelectionModel().selectedIndexProperty()
                .addListener((obs, oldIndex, newIndex) -> refreshAll());
        
                // Highlight the sidebar button that matches the visible screen
        navButtons = List.of(navDashboard, navWrite, navAnnouncements, navSend,
                navOutbox, navHistory, navPrefs);
        tabPane.getSelectionModel().selectedIndexProperty()
                .addListener((obs, oldIndex, newIndex) -> highlightNav(newIndex.intValue()));
        highlightNav(0);

        refreshAll();
    }

    private void refreshAll() {
        safely(() -> {
            refreshDashboard();
            refreshAnnouncements();
            refreshOutbox();
            runSearch();
        });
    }

    // ---------------------------------------------------------------- Dashboard

    @FXML
    private void onRefreshDashboard() {
        safely(() -> {
            refreshDashboard();
            refreshAnnouncements();
        });
    }

    private void refreshDashboard() {
        Map<Status, Integer> counts = notificationService.statusSummary();
        int queued = counts.get(Status.QUEUED);
        int read = counts.get(Status.READ);
        int skipped = counts.get(Status.SKIPPED);

        totalLabel.setText(String.valueOf(queued + read + skipped));
        queuedLabel.setText(String.valueOf(queued));
        readLabel.setText(String.valueOf(read));
        skippedLabel.setText(String.valueOf(skipped));
        announcementCountLabel.setText(
                "Announcements published: " + announcementService.list().size());
    }

    // ------------------------------------------------------------ Announcements

    @FXML
    private void onPublishAnnouncement() {
        safely(() -> {
            announcementService.publish(annSubjectField.getText(), annBodyArea.getText());
            annSubjectField.clear();
            annBodyArea.clear();
            refreshAnnouncements();
            refreshDashboard();
            new Alert(Alert.AlertType.INFORMATION, "Announcement published.").showAndWait();
        });
        
        
    }
    
        // Fills the announcement form with the registration deadline reminder
    @FXML
    private void onUseDeadlineTemplate() {
        annSubjectField.setText("Reminder: add/drop window closes 2026-11-30");
        annBodyArea.setText("The FALL2026 add/drop window closes on 2026-11-30. "
                + "Please finalise any course changes before then.");
    }

    private void refreshAnnouncements() {
        List<Notification> all = announcementService.list();   // newest first
        boolean hasAny = !all.isEmpty();

        // Latest announcement card (on the Dashboard); hidden if there are none
        latestBox.setVisible(hasAny);
        latestBox.setManaged(hasAny);
        if (hasAny) {
            Notification latest = all.get(0);
            latestSubjectLabel.setText(latest.getSubject());
            latestBodyLabel.setText(latest.getBody());
            latestDateLabel.setText("Published " + latest.getCreatedAtDisplay());
        }

        // The log shows every announcement
        annTable.setItems(FXCollections.observableArrayList(all));
    }

    // --------------------------------------------------------------------- Send

    @FXML
    private void onSend() {
        safely(() -> {
            Notification n = notificationService.send(
                    sendRecipientField.getText(),
                    sendChannelCombo.getValue(),
                    sendCategoryCombo.getValue(),
                    sendSubjectField.getText(),
                    sendBodyArea.getText());

            if (n.getStatus() == Status.SKIPPED) {
                showResult("warn", "Stored as SKIPPED (#" + n.getId() + "): "
                        + n.getRecipient() + " has " + n.getChannel() + " disabled.");
            } else {
                showResult("ok", "Stored as QUEUED (#" + n.getId() + ") for "
                        + n.getRecipient() + " via " + n.getChannel()
                        + ". (Simulated - nothing was really sent.)");
            }
            sendSubjectField.clear();
            sendBodyArea.clear();
            refreshDashboard();
            refreshOutbox();
            runSearch();
        });
    }

    @FXML
    private void onClearSend() {
        sendRecipientField.clear();
        sendSubjectField.clear();
        sendBodyArea.clear();
        sendResultLabel.setText("");
    }

    private void showResult(String styleClass, String text) {
        sendResultLabel.getStyleClass().removeAll("ok", "warn");
        sendResultLabel.getStyleClass().add(styleClass);
        sendResultLabel.setText(text);
    }

    // ------------------------------------------------------------------- Outbox

    @FXML
    private void onOutboxFilterChanged() {
        safely(this::refreshOutbox);
    }

    private void refreshOutbox() {
        String choice = outboxFilterCombo.getValue();
        Channel channel = null;
        if (FILTER_EMAIL.equals(choice)) {
            channel = Channel.EMAIL_SIM;
        } else if (FILTER_SMS.equals(choice)) {
            channel = Channel.SMS_SIM;
        }
        List<Notification> rows = notificationService.outbox(channel);
        outboxTable.setItems(FXCollections.observableArrayList(rows));
    }

    // Draws the selected message like a real email or text message
    private void showPreview(Notification n) {
        if (n == null) {
            setPreviewStyle("email-preview");
            previewHeaderLabel.setText("Select a message above to preview it.");
            previewBodyLabel.setText("");
            previewStatusLabel.setText("");
            return;
        }

        if (n.getChannel() == Channel.SMS_SIM) {
            setPreviewStyle("sms-preview");
            previewHeaderLabel.setText("SMS to " + n.getRecipient());
            previewBodyLabel.setText(n.getBody());
        } else {
            setPreviewStyle("email-preview");
            previewHeaderLabel.setText("To: " + n.getRecipient() + "\nSubject: " + n.getSubject());
            previewBodyLabel.setText(n.getBody());
        }

        if (n.getStatus() == Status.SKIPPED) {
            previewStatusLabel.setText("Not delivered: the recipient's preferences do not allow this channel.");
        } else {
            previewStatusLabel.setText("Simulated delivery: queued on " + n.getCreatedAtDisplay()
                    + " (nothing was really sent).");
        }
    }

    private void setPreviewStyle(String styleClass) {
        previewBox.getStyleClass().removeAll("email-preview", "sms-preview");
        previewBox.getStyleClass().add(styleClass);
    }

    // ------------------------------------------------------------------ History

    @FXML
    private void onSearch() {
        safely(this::runSearch);
    }

    @FXML
    private void onClearSearch() {
        historyKeywordField.clear();
        historyChannelCombo.setValue(ALL);
        historyStatusCombo.setValue(ALL);
        historyCategoryCombo.setValue(ALL);
        safely(this::runSearch);
    }

    // Reads the search box and the three dropdowns, then asks the service
    // Reads the search box and the three dropdowns, then asks the service
    private void runSearch() {
        Channel channel = isAll(historyChannelCombo.getValue()) ? null
                : Channel.valueOf(historyChannelCombo.getValue());
        Status status = isAll(historyStatusCombo.getValue()) ? null
                : Status.valueOf(historyStatusCombo.getValue());
        Category category = isAll(historyCategoryCombo.getValue()) ? null
                : Category.valueOf(historyCategoryCombo.getValue());

        List<Notification> rows = notificationService.search(
                historyKeywordField.getText(), channel, status, category);
        historyTable.setItems(FXCollections.observableArrayList(rows));
        historyCountLabel.setText(rows.size() + " notification(s)");
    }

    // A dropdown that is empty or set to "All" means no filter
    private static boolean isAll(String value) {
        return value == null || ALL.equals(value);
    }

    @FXML
    private void onMarkRead() {
        Notification selected = historyTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            new Alert(Alert.AlertType.WARNING, "Select a notification in the table first.").showAndWait();
            return;
        }
        safely(() -> {
            if (notificationService.markAsRead(selected.getId())) {
                runSearch();
                refreshDashboard();
            } else {
                new Alert(Alert.AlertType.WARNING,
                        "Only QUEUED in-app notifications can be marked as read.").showAndWait();
            }
        });
    }
    
        // -------------------------------------------------------------- Preferences

    @FXML
    private void onLoadPreferences() {
        safely(() -> {
            String username = prefUsernameField.getText() == null
                    ? "" : prefUsernameField.getText().trim();
            if (username.isEmpty()) {
                throw new IllegalArgumentException("Enter a username first.");
            }
            NotificationPreference p = notificationService.loadPreferences(username);
            prefInAppCheck.setSelected(p.isInAppEnabled());
            prefEmailCheck.setSelected(p.isEmailEnabled());
            prefSmsCheck.setSelected(p.isSmsEnabled());

            // updatedAt is null when the user has no saved row (so these are the defaults)
            if (p.getUpdatedAt() == null) {
                showPrefResult("warn", "No saved row for " + username + " - showing the defaults.");
            } else {
                showPrefResult("ok", "Loaded saved preferences for " + username + ".");
            }
        });
    }

    @FXML
    private void onSavePreferences() {
        safely(() -> {
            notificationService.savePreferences(
                    prefUsernameField.getText(),
                    prefInAppCheck.isSelected(),
                    prefEmailCheck.isSelected(),
                    prefSmsCheck.isSelected());
            showPrefResult("ok", "Preferences saved for "
                    + prefUsernameField.getText().trim() + ".");
        });
    }

    private void showPrefResult(String styleClass, String text) {
        prefResultLabel.getStyleClass().removeAll("ok", "warn");
        prefResultLabel.getStyleClass().add(styleClass);
        prefResultLabel.setText(text);
    }

        // ------------------------------------------------------------------ Sidebar

    @FXML private void onNavDashboard()     { tabPane.getSelectionModel().select(0); }
    @FXML private void onNavWrite()         { tabPane.getSelectionModel().select(1); }
    @FXML private void onNavAnnouncements() { tabPane.getSelectionModel().select(2); }
    @FXML private void onNavSend()          { tabPane.getSelectionModel().select(3); }
    @FXML private void onNavOutbox()        { tabPane.getSelectionModel().select(4); }
    @FXML private void onNavHistory()       { tabPane.getSelectionModel().select(5); }
    @FXML private void onNavPrefs()         { tabPane.getSelectionModel().select(6); }

    private void highlightNav(int index) {
        for (int i = 0; i < navButtons.size(); i++) {
            navButtons.get(i).getStyleClass().remove("nav-active");
            if (i == index) {
                navButtons.get(i).getStyleClass().add("nav-active");
            }
        }
    }
    
    // ------------------------------------------------------------------ Helpers

    // Builds the list "All", then every value of an enum
    private static <E extends Enum<E>> ObservableList<String> withAll(E[] values) {
        ObservableList<String> list = FXCollections.observableArrayList(ALL);
        for (E v : values) {
            list.add(v.name());
        }
        return list;
    }

    // Shows a pop-up instead of crashing if something goes wrong
    private void safely(Runnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException e) {
            new Alert(Alert.AlertType.WARNING, e.getMessage()).showAndWait();
        } catch (DataAccessException e) {
            Throwable cause = e.getCause();
            new Alert(Alert.AlertType.ERROR,
                    e.getMessage() + (cause == null ? "" : "\n\n" + cause.getMessage())).showAndWait();
        }
    }
}