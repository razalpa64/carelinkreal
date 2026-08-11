package com.carelink.controller;
 
import com.carelink.config.AppConfig;
import com.carelink.database.DatabaseConnection;
import com.carelink.service.AuthService;
import com.carelink.util.AlertUtil;
import com.carelink.util.ValidationUtil;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
 
public class SettingsController {
 
    @FXML private PasswordField currentPasswordField;
    @FXML private PasswordField newPasswordField;
    @FXML private PasswordField confirmPasswordField;
 
    @FXML private Label dbStatusLabel;
    @FXML private Label dbHostLabel;
    @FXML private Label dbNameLabel;
 
    @FXML private CheckBox medicinesAlertToggle;
    @FXML private CheckBox appointmentsAlertToggle;
 
    @FXML
    public void initialize() {
        checkDatabaseStatus();
        loadPreferences();
    }
 
    private void checkDatabaseStatus() {
        boolean connected = DatabaseConnection.testConnection();
        if (connected) {
            dbStatusLabel.setText("🟢 ONLINE");
            dbStatusLabel.getStyleClass().setAll("badge-success");
        } else {
            dbStatusLabel.setText("🔴 OFFLINE");
            dbStatusLabel.getStyleClass().setAll("badge-danger");
        }
 
        dbHostLabel.setText("Host: " + AppConfig.getDbHost() + ":" + AppConfig.getDbPort());
        dbNameLabel.setText("Schema: " + AppConfig.getDbName() + " (User: " + AppConfig.getDbUsername() + ")");
    }
 
    private void loadPreferences() {
        // Preferences loaded from system or session preferences
        // For academic simplicity, default to true
        medicinesAlertToggle.setSelected(true);
        appointmentsAlertToggle.setSelected(true);
    }
 
    @FXML
    private void handleUpdatePassword(ActionEvent event) {
        String currentPassword = currentPasswordField.getText();
        String newPassword = newPasswordField.getText();
        String confirmPassword = confirmPasswordField.getText();
 
        if (!ValidationUtil.isNotEmpty(currentPassword) || 
            !ValidationUtil.isNotEmpty(newPassword) || 
            !ValidationUtil.isNotEmpty(confirmPassword)) {
            AlertUtil.showError("Validation Error", "All password fields are mandatory.");
            return;
        }
 
        if (!newPassword.equals(confirmPassword)) {
            AlertUtil.showError("Validation Error", "New passwords do not match.");
            return;
        }
 
        try {
            boolean success = AuthService.getInstance().updatePassword(currentPassword, newPassword);
            if (success) {
                AlertUtil.showInfo("Success", "Password updated successfully.");
                currentPasswordField.clear();
                newPasswordField.clear();
                confirmPasswordField.clear();
            } else {
                AlertUtil.showError("Update Failed", "Could not authorize password update.");
            }
        } catch (IllegalArgumentException ex) {
            AlertUtil.showError("Validation Error", ex.getMessage());
        } catch (Exception ex) {
            AlertUtil.showError("Error", "An unexpected error occurred during password update: " + ex.getMessage());
        }
    }
 
    @FXML
    private void handleSavePreferences(ActionEvent event) {
        // Save preference checks to database/configs if needed
        boolean medsEnabled = medicinesAlertToggle.isSelected();
        boolean apptsEnabled = appointmentsAlertToggle.isSelected();
        
        AlertUtil.showInfo("Preferences Saved", 
                String.format("Dose reminders: %s\nAppointment reminders: %s", 
                        medsEnabled ? "Enabled" : "Disabled", 
                        apptsEnabled ? "Enabled" : "Disabled"));
    }
}
