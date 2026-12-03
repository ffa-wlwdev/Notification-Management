package com.nsu.notificationmanagement;


import com.nsu.notificationmanagement.util.DatabaseConnection;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.sql.Connection;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        // Stop early with a clear message if the database cannot be reached
        try (Connection ignored = DatabaseConnection.getConnection()) {
            // connection OK
        } catch (Exception e) {
            Alert alert = new Alert(Alert.AlertType.ERROR,
                    "Could not connect to PostgreSQL.\nCheck db.properties.\n\n" + e.getMessage());
            alert.setHeaderText("Database connection failed");
            alert.showAndWait();
            return;
        }

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/main.fxml"));
        Scene scene = new Scene(loader.load(), 1000, 650);
        scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());

        stage.setTitle("NSU RDS - Notification & Communication Management");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}