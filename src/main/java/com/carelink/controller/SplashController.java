package com.carelink.controller;
 
import com.carelink.database.DatabaseConnection;
import com.carelink.service.AuthService;
import com.carelink.service.ReminderService;
import com.carelink.util.SessionManager;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.stage.Stage;
 
public class SplashController {
 
    @FXML private ProgressBar progressBar;
    @FXML private Label statusLabel;
 
    @FXML
    public void initialize() {
        // Create a JavaFX Task to handle startup loading in a background thread
        Task<Boolean> loadTask = new Task<>() {
            @Override
            protected Boolean call() throws Exception {
                // Step 1: Initialize Database
                updateMessage("Initializing database connection...");
                updateProgress(20, 100);
                Thread.sleep(800); // Small pause for smooth visual effect
                
                try {
                    DatabaseConnection.initializeDatabase();
                } catch (Exception e) {
                    System.err.println("Database auto-initialization failed: " + e.getMessage());
                }
                updateProgress(50, 100);
 
                // Step 2: Session Check
                updateMessage("Scanning for saved user sessions...");
                updateProgress(70, 100);
                Thread.sleep(600);
 
                String rememberedUser = SessionManager.getRememberedUser();
                if (rememberedUser != null) {
                    updateMessage("Logging in as " + rememberedUser + "...");
                    updateProgress(90, 100);
                    Thread.sleep(600);
                    
                    try {
                        if (AuthService.getInstance().autoLogin(rememberedUser)) {
                            // Start reminder services
                            ReminderService.getInstance().startReminderEngine();
                            updateProgress(100, 100);
                            return true; // Auto-login succeeded!
                        }
                    } catch (Exception e) {
                        System.err.println("Auto-login failed: " + e.getMessage());
                    }
                }
                
                updateProgress(100, 100);
                return false; // Show login screen
            }
        };
 
        // Bind UI elements to Task properties
        progressBar.progressProperty().bind(loadTask.progressProperty());
        statusLabel.textProperty().bind(loadTask.messageProperty());
 
        // Handle task completion
        loadTask.setOnSucceeded(event -> {
            boolean autoLoginSuccess = loadTask.getValue();
            transitionToNextScreen(autoLoginSuccess);
        });
 
        loadTask.setOnFailed(event -> {
            System.err.println("Splash loading failed.");
            transitionToNextScreen(false); // Fallback to login
        });
 
        // Start background thread
        new Thread(loadTask).start();
    }
 
    private void transitionToNextScreen(boolean autoLoginSuccess) {
        try {
            Stage stage = (Stage) progressBar.getScene().getWindow();
            Parent root;
            Scene scene;
            
            if (autoLoginSuccess) {
                root = FXMLLoader.load(getClass().getResource("/fxml/dashboard.fxml"));
                stage.setTitle("CareLink - Dashboard");
                scene = new Scene(root, 1100, 720);
            } else {
                root = FXMLLoader.load(getClass().getResource("/fxml/login.fxml"));
                stage.setTitle("CareLink - Healthcare Management System");
                scene = new Scene(root, 950, 650);
            }
            
            stage.setScene(scene);
            stage.centerOnScreen();
        } catch (Exception e) {
            System.err.println("Error transitioning screen: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
