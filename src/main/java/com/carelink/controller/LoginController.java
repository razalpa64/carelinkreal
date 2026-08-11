package com.carelink.controller;

import com.carelink.database.DatabaseConnection;
import com.carelink.service.AuthService;
import com.carelink.service.ReminderService;
import com.carelink.util.AlertUtil;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;
    @FXML private CheckBox rememberMeCheck;

    @FXML
    public void initialize() {
        if (errorLabel != null) {
            errorLabel.setVisible(false);
        }
    }

    @FXML
    private void handleLogin(ActionEvent event) {
        String username = usernameField.getText();
        String password = passwordField.getText();

        try {
            boolean success = AuthService.getInstance().login(username, password);
            if (success) {
                if (rememberMeCheck != null && rememberMeCheck.isSelected()) {
                    com.carelink.util.SessionManager.saveSession(username);
                } else {
                    com.carelink.util.SessionManager.clearSession();
                }
                // Initialize background reminder engine upon successful login
                ReminderService.getInstance().startReminderEngine();
                navigateToDashboard(event);
            }
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        } catch (Exception ex) {
            showError(DatabaseConnection.getFormattedErrorMessage(ex));
        }
    }

    @FXML
    private void handleGoToRegister(ActionEvent event) {
        try {
            Parent registerRoot = FXMLLoader.load(getClass().getResource("/fxml/register.fxml"));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(registerRoot, 950, 650));
            stage.centerOnScreen();
        } catch (IOException e) {
            AlertUtil.showError("Navigation Error", "Could not load registration screen: " + e.getMessage());
        }
    }

    private void navigateToDashboard(ActionEvent event) {
        try {
            Parent dashboardRoot = FXMLLoader.load(getClass().getResource("/fxml/dashboard.fxml"));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(dashboardRoot, 1100, 720));
            stage.centerOnScreen();
        } catch (IOException e) {
            AlertUtil.showError("Navigation Error", "Could not load dashboard screen: " + e.getMessage());
        }
    }

    private void showError(String msg) {
        if (errorLabel != null) {
            errorLabel.setText(msg);
            errorLabel.setVisible(true);
        } else {
            AlertUtil.showError("Login Failed", msg);
        }
    }
}
