package com.carelink.controller;

import com.carelink.model.Appointment;
import com.carelink.model.Medicine;
import com.carelink.model.Patient;
import com.carelink.service.AppointmentService;
import com.carelink.service.AuthService;
import com.carelink.service.MedicalRecordService;
import com.carelink.service.MedicineService;
import com.carelink.service.ReminderService;
import com.carelink.util.AlertUtil;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

public class DashboardController {

    @FXML private Label welcomeLabel;
    @FXML private Label medicinesCountLabel;
    @FXML private Label checkupsCountLabel;
    @FXML private Label recordsCountLabel;
    @FXML private Label adherenceLabel;
    @FXML private Label nextMedicineName;
    @FXML private Label nextMedicineTime;
    @FXML private Label nextDoctorName;
    @FXML private Label nextAppointmentDetails;
    @FXML private VBox lowStockBanner;
    @FXML private Label lowStockDetails;
    @FXML private Label dailyTipLabel;
 
    private static final String[] HEALTH_TIPS = {
        "Stay hydrated: Drink at least 8-10 glasses of water daily to maintain kidney health.",
        "A healthy diet consists of 50% fruits and vegetables, 25% whole grains, and 25% protein.",
        "Regular checkups: Screenings for BP, sugar, and cholesterol are vital for early diagnosis.",
        "Dose adherence: Take your medications at the same time every day to keep drug levels stable.",
        "Sleep health: Aim for 7-8 hours of restful sleep tonight to allow cellular repair.",
        "Daily walks: Just 30 minutes of moderate exercise reduces cardiovascular risk by 30%."
    };

    @FXML private Button navDashboard;
    @FXML private Button navProfile;
    @FXML private Button navMedicines;
    @FXML private Button navCheckups;
    @FXML private Button navRecords;
    @FXML private Button navHospitals;
    @FXML private Button navEmergency;
    @FXML private Button navQR;
    @FXML private Button navSettings;

    private final MedicineService medicineService = new MedicineService();
    private final AppointmentService appointmentService = new AppointmentService();
    private final MedicalRecordService recordService = new MedicalRecordService();

    @FXML private BorderPane rootPane;
    private Node originalCenter;

    @FXML
    public void initialize() {
        if (rootPane != null) {
            originalCenter = rootPane.getCenter();
        }
        loadDashboardData();
 
        if (dailyTipLabel != null) {
            int tipIndex = (int) (Math.random() * HEALTH_TIPS.length);
            dailyTipLabel.setText(HEALTH_TIPS[tipIndex]);
        }
    }

    public void loadDashboardData() {
        Patient currentPatient = AuthService.getInstance().getCurrentPatient();
        if (currentPatient == null) return;

        welcomeLabel.setText("Welcome, " + currentPatient.getFullName());

        try {
            int patientId = currentPatient.getId();
            List<Medicine> medicines = medicineService.getMedicinesByPatient(patientId);
            List<Appointment> upcomingAppointments = appointmentService.getUpcomingAppointments(patientId);
            var records = recordService.getRecordsByPatient(patientId);

            medicinesCountLabel.setText(String.valueOf(medicines.size()));
            checkupsCountLabel.setText(String.valueOf(upcomingAppointments.size()));
            recordsCountLabel.setText(String.valueOf(records.size()));

            double adherence = medicineService.calculateAdherencePercentage(patientId, LocalDate.now());
            adherenceLabel.setText(String.format("%.0f%%", adherence));

            // Populate Next Medicine
            if (!medicines.isEmpty()) {
                Medicine first = medicines.get(0);
                nextMedicineName.setText(first.getName() + " (" + (first.getDosage() != null ? first.getDosage() : "N/A") + ")");
                if (!first.getSchedules().isEmpty()) {
                    nextMedicineTime.setText("Next scheduled dose: " + first.getSchedules().get(0).getReminderTime());
                } else {
                    nextMedicineTime.setText("Dosing instructions: " + first.getInstructions());
                }
            } else {
                nextMedicineName.setText("No active medicines registered");
                nextMedicineTime.setText("Click 'Medicines' in sidebar to add your prescriptions.");
            }

            // Populate Next Appointment
            if (!upcomingAppointments.isEmpty()) {
                Appointment nextApp = upcomingAppointments.get(0);
                nextDoctorName.setText(nextApp.getDoctorName() + " (" + nextApp.getAppointmentType() + ")");
                nextAppointmentDetails.setText(nextApp.getAppointmentDate() + " at " + nextApp.getAppointmentTime() + " - " + nextApp.getHospitalName());
            } else {
                nextDoctorName.setText("No upcoming checkups scheduled");
                nextAppointmentDetails.setText("Click 'Checkups' in sidebar to schedule a checkup.");
            }

            // Low Stock Check
            List<Medicine> lowStock = medicineService.getLowStockMedicines(patientId);
            if (!lowStock.isEmpty()) {
                lowStockBanner.setVisible(true);
                StringBuilder sb = new StringBuilder();
                for (Medicine m : lowStock) {
                    sb.append("• ").append(m.getName()).append(" (Remaining: ").append(m.getQuantity()).append(" doses)\n");
                }
                lowStockDetails.setText(sb.toString().trim());
            } else {
                lowStockBanner.setVisible(false);
            }

        } catch (Exception e) {
            System.err.println("Failed to load dashboard metrics: " + e.getMessage());
        }
    }

    @FXML
    private void showDashboard(ActionEvent event) {
        if (rootPane != null && originalCenter != null) {
            rootPane.setCenter(originalCenter);
            updateActiveSidebarButton(navDashboard);
            loadDashboardData();
        }
    }
    @FXML private void showProfile(ActionEvent event) { setCenterView("/fxml/profile.fxml", navProfile); }
    @FXML private void showMedicines(ActionEvent event) { setCenterView("/fxml/medicines.fxml", navMedicines); }
    @FXML private void showCheckups(ActionEvent event) { setCenterView("/fxml/appointments.fxml", navCheckups); }
    @FXML private void showRecords(ActionEvent event) { setCenterView("/fxml/medical-records.fxml", navRecords); }
    @FXML private void showHospitals(ActionEvent event) { setCenterView("/fxml/hospitals.fxml", navHospitals); }
    @FXML private void showEmergency(ActionEvent event) { setCenterView("/fxml/emergency.fxml", navEmergency); }
    @FXML private void showQR(ActionEvent event) { setCenterView("/fxml/qr-profile.fxml", navQR); }
    @FXML private void showSettings(ActionEvent event) { setCenterView("/fxml/settings.fxml", navSettings); }
 
    @FXML
    private void handleQuickLogVitals(ActionEvent event) {
        showProfile(null);
    }
 
    @FXML
    private void handleQuickAddMedicine(ActionEvent event) {
        showMedicines(null);
    }
 
    @FXML
    private void handleQuickScheduleCheckup(ActionEvent event) {
        showCheckups(null);
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        if (AlertUtil.showConfirmation("Logout Confirmation", "Are you sure you want to log out of CareLink?")) {
            com.carelink.util.SessionManager.clearSession();
            ReminderService.getInstance().stopReminderEngine();
            AuthService.getInstance().logout();
            try {
                Parent loginRoot = FXMLLoader.load(getClass().getResource("/fxml/login.fxml"));
                Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
                stage.setScene(new Scene(loginRoot, 950, 650));
                stage.centerOnScreen();
            } catch (IOException e) {
                AlertUtil.showError("Logout Error", "Could not return to login screen: " + e.getMessage());
            }
        }
    }

    private void setCenterView(String fxmlPath, Button activeButton) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource(fxmlPath));
            
            // Wrap the loaded view inside a ScrollPane dynamically
            ScrollPane scrollPane = new ScrollPane(root);
            scrollPane.setFitToWidth(true);
            scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
            scrollPane.setStyle("-fx-background-color: #F8FAFC; -fx-background: #F8FAFC;");
            
            // Programmatic mouse wheel scroll support
            root.setOnScroll(event -> {
                double deltaY = event.getDeltaY();
                double height = root.getBoundsInLocal().getHeight();
                if (height > 0) {
                    double vValue = scrollPane.getVvalue();
                    scrollPane.setVvalue(vValue - (deltaY * 3.0) / height);
                }
            });
            
            Node source = activeButton;
            Stage stage = (Stage) source.getScene().getWindow();
            BorderPane borderPane = (BorderPane) stage.getScene().getRoot();
            borderPane.setCenter(scrollPane);

            updateActiveSidebarButton(activeButton);
        } catch (IOException e) {
            AlertUtil.showError("Navigation Error", "Could not load view " + fxmlPath + ": " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void updateActiveSidebarButton(Button active) {
        Button[] navButtons = {navDashboard, navProfile, navMedicines, navCheckups, navRecords, navEmergency, navQR, navSettings};
        for (Button btn : navButtons) {
            if (btn != null) {
                btn.getStyleClass().remove("active");
            }
        }
        if (active != null && !active.getStyleClass().contains("sidebar-button-emergency")) {
            active.getStyleClass().add("active");
        }
    }
}
