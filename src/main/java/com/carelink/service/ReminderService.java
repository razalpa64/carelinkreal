package com.carelink.service;

import com.carelink.dao.AppointmentDAO;
import com.carelink.dao.MedicineDAO;
import com.carelink.model.Appointment;
import com.carelink.model.Medicine;
import com.carelink.model.MedicineSchedule;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ReminderService {
    private static final Logger LOGGER = Logger.getLogger(ReminderService.class.getName());
    private static ReminderService instance;

    private ScheduledExecutorService scheduler;
    private final MedicineDAO medicineDAO;
    private final AppointmentDAO appointmentDAO;
    private final MedicineService medicineService;
    private final Set<String> triggeredReminders = new HashSet<>();

    private ReminderService() {
        this.medicineDAO = new MedicineDAO();
        this.appointmentDAO = new AppointmentDAO();
        this.medicineService = new MedicineService();
    }

    public static synchronized ReminderService getInstance() {
        if (instance == null) {
            instance = new ReminderService();
        }
        return instance;
    }

    public void startReminderEngine() {
        if (scheduler != null && !scheduler.isShutdown()) return;

        scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread thread = new Thread(r, "CareLink-Reminder-Thread");
            thread.setDaemon(true);
            return thread;
        });

        // Run check every 30 seconds
        scheduler.scheduleAtFixedRate(this::checkReminders, 5, 30, TimeUnit.SECONDS);
        LOGGER.info("CareLink Reminder Engine started successfully.");
    }

    public void stopReminderEngine() {
        if (scheduler != null && !scheduler.isShutdown()) {
            scheduler.shutdown();
            LOGGER.info("CareLink Reminder Engine stopped cleanly.");
        }
    }

    private void checkReminders() {
        if (!AuthService.getInstance().isLoggedIn()) return;
        int patientId = AuthService.getInstance().getCurrentPatient().getId();

        try {
            checkMedicineReminders(patientId);
            checkAppointmentReminders(patientId);
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Error during reminder check: " + e.getMessage(), e);
        }
    }

    private void checkMedicineReminders(int patientId) throws SQLException {
        List<Medicine> medicines = medicineDAO.findByPatientId(patientId);
        LocalTime now = LocalTime.now();
        LocalDate today = LocalDate.now();

        for (Medicine med : medicines) {
            if (!med.isReminderEnabled() || med.isExpired()) continue;

            for (MedicineSchedule sched : med.getSchedules()) {
                LocalTime targetTime = sched.getReminderTime();

                // Trigger window: within 2 minutes of scheduled time
                long diffSeconds = Math.abs(now.toSecondOfDay() - targetTime.toSecondOfDay());
                String key = "MED_" + med.getId() + "_" + today + "_" + targetTime;

                if (diffSeconds <= 120 && !triggeredReminders.contains(key)) {
                    triggeredReminders.add(key);
                    Platform.runLater(() -> showMedicineReminderPopup(med, targetTime));
                }
            }
        }
    }

    private void checkAppointmentReminders(int patientId) throws SQLException {
        List<Appointment> appointments = appointmentDAO.findUpcomingByPatientId(patientId);
        LocalDateTime now = LocalDateTime.now();

        for (Appointment app : appointments) {
            if (!app.isReminderEnabled()) continue;

            LocalDateTime appTime = app.getAppointmentDateTime();
            if (appTime == null) continue;

            LocalDateTime reminderTime = appTime.minusMinutes(app.getReminderAdvanceMinutes());
            String key = "APP_" + app.getId() + "_" + app.getAppointmentDate();

            if (now.isAfter(reminderTime) && now.isBefore(appTime) && !triggeredReminders.contains(key)) {
                triggeredReminders.add(key);
                Platform.runLater(() -> showAppointmentReminderPopup(app));
            }
        }
    }

    private void showMedicineReminderPopup(Medicine medicine, LocalTime scheduledTime) {
        Stage popup = new Stage();
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.setTitle("💊 Medicine Reminder - CareLink");

        Label iconLabel = new Label("💊 Medicine Reminder");
        iconLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2563EB;");

        Label nameLabel = new Label(medicine.getName());
        nameLabel.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");

        Label dosageLabel = new Label("Dosage: " + (medicine.getDosage() != null ? medicine.getDosage() : "N/A"));
        dosageLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #475569;");

        Label timeLabel = new Label("Scheduled for: " + scheduledTime);
        timeLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: 600; -fx-text-fill: #059669;");

        Label instrLabel = new Label("Instructions: " + (medicine.getInstructions() != null ? medicine.getInstructions() : "None"));
        instrLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #64748B;");

        Button btnTaken = new Button("MARK AS TAKEN");
        btnTaken.getStyleClass().add("btn-success");
        btnTaken.setOnAction(e -> {
            try {
                medicineService.logMedicineAction(medicine.getId(), LocalDateTime.of(LocalDate.now(), scheduledTime), "TAKEN");
            } catch (Exception ex) {
                LOGGER.log(Level.SEVERE, "Failed to log taken action", ex);
            }
            popup.close();
        });

        Button btnSkip = new Button("SKIP");
        btnSkip.getStyleClass().add("btn-danger");
        btnSkip.setOnAction(e -> {
            try {
                medicineService.logMedicineAction(medicine.getId(), LocalDateTime.of(LocalDate.now(), scheduledTime), "SKIPPED");
            } catch (Exception ex) {
                LOGGER.log(Level.SEVERE, "Failed to log skip action", ex);
            }
            popup.close();
        });

        Button btnSnooze = new Button("REMIND ME LATER");
        btnSnooze.getStyleClass().add("btn-secondary");
        btnSnooze.setOnAction(e -> popup.close());

        HBox btnBox = new HBox(12, btnTaken, btnSkip, btnSnooze);
        btnBox.setAlignment(Pos.CENTER);

        VBox layout = new VBox(16, iconLabel, nameLabel, dosageLabel, timeLabel, instrLabel, btnBox);
        layout.setAlignment(Pos.CENTER);
        layout.setStyle("-fx-padding: 30px; -fx-background-color: #FFFFFF; -fx-background-radius: 12px;");

        Scene scene = new Scene(layout, 460, 320);
        try {
            scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());
        } catch (Exception ignored) {}

        popup.setScene(scene);
        popup.show();
    }

    private void showAppointmentReminderPopup(Appointment app) {
        Stage popup = new Stage();
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.setTitle("🩺 Upcoming Checkup - CareLink");

        Label iconLabel = new Label("🩺 Upcoming Checkup");
        iconLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2563EB;");

        Label doctorLabel = new Label(app.getDoctorName());
        doctorLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");

        Label typeLabel = new Label(app.getAppointmentType() + " at " + app.getHospitalName());
        typeLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #475569;");

        Label timeLabel = new Label("Date: " + app.getAppointmentDate() + " at " + app.getAppointmentTime());
        timeLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: 600; -fx-text-fill: #D97706;");

        Button btnDismiss = new Button("DISMISS");
        btnDismiss.getStyleClass().add("btn-primary");
        btnDismiss.setOnAction(e -> popup.close());

        VBox layout = new VBox(16, iconLabel, doctorLabel, typeLabel, timeLabel, btnDismiss);
        layout.setAlignment(Pos.CENTER);
        layout.setStyle("-fx-padding: 30px; -fx-background-color: #FFFFFF;");

        Scene scene = new Scene(layout, 420, 260);
        try {
            scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());
        } catch (Exception ignored) {}

        popup.setScene(scene);
        popup.show();
    }
}
