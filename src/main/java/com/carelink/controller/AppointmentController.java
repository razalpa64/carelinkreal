package com.carelink.controller;
 
import com.carelink.model.Appointment;
import com.carelink.model.Patient;
import com.carelink.service.AuthService;
import com.carelink.service.AppointmentService;
import com.carelink.util.AlertUtil;
import com.carelink.util.ValidationUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
 
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
 
public class AppointmentController {
 
    @FXML private TextField searchField;
    @FXML private ComboBox<String> filterCombo;
 
    @FXML private TableView<Appointment> appointmentTable;
    @FXML private TableColumn<Appointment, String> colDoctor;
    @FXML private TableColumn<Appointment, String> colHospital;
    @FXML private TableColumn<Appointment, String> colDate;
    @FXML private TableColumn<Appointment, String> colTime;
    @FXML private TableColumn<Appointment, String> colType;
    @FXML private TableColumn<Appointment, String> colStatus;
    @FXML private TableColumn<Appointment, String> colReminder;
 
    @FXML private VBox formCard;
    @FXML private Label formTitle;
    @FXML private TextField doctorField;
    @FXML private TextField hospitalField;
    @FXML private ComboBox<String> typeCombo;
    @FXML private DatePicker datePicker;
    @FXML private TextField timeField;
    @FXML private ComboBox<String> advanceCombo;
    @FXML private TextField reasonField;
    @FXML private TextField notesField;
    @FXML private CheckBox reminderCheckBox;
    @FXML private Button saveButton;
 
    private final AppointmentService appointmentService = new AppointmentService();
    private final ObservableList<Appointment> masterList = FXCollections.observableArrayList();
    private final ObservableList<Appointment> filteredList = FXCollections.observableArrayList();
    private Appointment editingAppointment = null;
    private Patient currentPatient;
 
    @FXML
    public void initialize() {
        currentPatient = AuthService.getInstance().getCurrentPatient();
 
        typeCombo.setItems(FXCollections.observableArrayList(
                "General Checkup", "Consultation", "Specialist Check", "Vaccination", "Lab Test", "Scan/Imaging", "Other"
        ));
        typeCombo.setValue("General Checkup");
 
        filterCombo.setItems(FXCollections.observableArrayList(
                "All Statuses", "Upcoming Only", "Completed Only", "Cancelled Only"
        ));
        filterCombo.setValue("All Statuses");
        filterCombo.setOnAction(e -> applyFilter());
 
        advanceCombo.setItems(FXCollections.observableArrayList(
                "10 Minutes", "1 Hour", "2 Hours", "1 Day (24h)"
        ));
        advanceCombo.setValue("1 Day (24h)");
 
        searchField.textProperty().addListener((obs, oldVal, newVal) -> applyFilter());
 
        setupTable();
        loadAppointments();
 
        appointmentTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                populateForm(newSelection);
            }
        });
    }
 
    private void setupTable() {
        colDoctor.setCellValueFactory(new PropertyValueFactory<>("doctorName"));
        colHospital.setCellValueFactory(new PropertyValueFactory<>("hospitalName"));
        colDate.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getAppointmentDate() != null ? cellData.getValue().getAppointmentDate().toString() : ""));
        colTime.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getAppointmentTime() != null ? cellData.getValue().getAppointmentTime().toString() : ""));
        colType.setCellValueFactory(new PropertyValueFactory<>("appointmentType"));
        colStatus.setCellValueFactory(cellData -> {
            String status = cellData.getValue().getStatus();
            if ("UPCOMING".equalsIgnoreCase(status)) return new SimpleStringProperty("🟡 UPCOMING");
            if ("COMPLETED".equalsIgnoreCase(status)) return new SimpleStringProperty("🟢 COMPLETED");
            return new SimpleStringProperty("🔴 CANCELLED");
        });
        colReminder.setCellValueFactory(cellData -> {
            Appointment app = cellData.getValue();
            if (app.isReminderEnabled()) {
                return new SimpleStringProperty("🔔 Enabled (" + getAdvanceLabel(app.getReminderAdvanceMinutes()) + ")");
            }
            return new SimpleStringProperty("🔕 Disabled");
        });
 
        appointmentTable.setItems(filteredList);
    }
 
    private void loadAppointments() {
        if (currentPatient == null) return;
        try {
            List<Appointment> list = appointmentService.getAppointmentsForPatient(currentPatient.getId());
            masterList.setAll(list);
            applyFilter();
        } catch (Exception e) {
            AlertUtil.showError("Error", "Failed to load appointments: " + e.getMessage());
        }
    }
 
    private void applyFilter() {
        String filter = filterCombo.getValue();
        String search = searchField.getText() != null ? searchField.getText().toLowerCase().trim() : "";
 
        List<Appointment> result = new ArrayList<>();
        for (Appointment a : masterList) {
            boolean matchesSearch = search.isEmpty() ||
                    a.getDoctorName().toLowerCase().contains(search) ||
                    (a.getHospitalName() != null && a.getHospitalName().toLowerCase().contains(search)) ||
                    (a.getReason() != null && a.getReason().toLowerCase().contains(search));
 
            if (!matchesSearch) continue;
 
            if ("Upcoming Only".equals(filter) && !"UPCOMING".equalsIgnoreCase(a.getStatus())) continue;
            if ("Completed Only".equals(filter) && !"COMPLETED".equalsIgnoreCase(a.getStatus())) continue;
            if ("Cancelled Only".equals(filter) && !"CANCELLED".equalsIgnoreCase(a.getStatus())) continue;
 
            result.add(a);
        }
        filteredList.setAll(result);
    }
 
    @FXML
    private void handleNewAppointment(ActionEvent event) {
        editingAppointment = null;
        formTitle.setText("Schedule New Appointment");
        doctorField.clear();
        hospitalField.clear();
        typeCombo.setValue("General Checkup");
        datePicker.setValue(LocalDate.now());
        timeField.clear();
        advanceCombo.setValue("1 Day (24h)");
        reasonField.clear();
        notesField.clear();
        reminderCheckBox.setSelected(true);
        appointmentTable.getSelectionModel().clearSelection();
    }
 
    private void populateForm(Appointment a) {
        editingAppointment = a;
        formTitle.setText("Edit Appointment - " + a.getDoctorName());
        doctorField.setText(a.getDoctorName());
        hospitalField.setText(a.getHospitalName());
        typeCombo.setValue(a.getAppointmentType());
        datePicker.setValue(a.getAppointmentDate());
        timeField.setText(a.getAppointmentTime() != null ? a.getAppointmentTime().toString() : "");
        advanceCombo.setValue(getAdvanceLabel(a.getReminderAdvanceMinutes()));
        reasonField.setText(a.getReason());
        notesField.setText(a.getNotes());
        reminderCheckBox.setSelected(a.isReminderEnabled());
    }
 
    @FXML
    private void handleSaveAppointment(ActionEvent event) {
        String doctor = doctorField.getText();
        String hospital = hospitalField.getText();
        String type = typeCombo.getValue();
        LocalDate date = datePicker.getValue();
        String timeStr = timeField.getText();
        String reason = reasonField.getText();
        String notes = notesField.getText();
        boolean reminder = reminderCheckBox.isSelected();
        int advanceMins = getAdvanceMinutes(advanceCombo.getValue());
 
        if (!ValidationUtil.isNotEmpty(doctor)) {
            AlertUtil.showError("Validation Error", "Doctor name is required.");
            return;
        }
        if (date == null) {
            AlertUtil.showError("Validation Error", "Appointment date is required.");
            return;
        }
        if (!ValidationUtil.isNotEmpty(timeStr)) {
            AlertUtil.showError("Validation Error", "Appointment time is required.");
            return;
        }
 
        LocalTime time;
        try {
            // Support formats like "HH:mm" (14:30) or "HH:mm:ss" (14:30:00)
            String t = timeStr.trim();
            if (t.length() == 5) t += ":00";
            time = LocalTime.parse(t, DateTimeFormatter.ofPattern("HH:mm:ss"));
        } catch (DateTimeParseException e) {
            AlertUtil.showError("Validation Error", "Please enter time in HH:mm format (e.g. 14:30).");
            return;
        }
 
        try {
            if (editingAppointment == null) {
                Appointment newApp = new Appointment(0, currentPatient.getId(), doctor.trim(), hospital != null ? hospital.trim() : "",
                        date, time, type, reason, notes, "UPCOMING", reminder);
                newApp.setReminderAdvanceMinutes(advanceMins);
                appointmentService.scheduleAppointment(newApp);
                AlertUtil.showInfo("Success", "Appointment scheduled successfully.");
            } else {
                editingAppointment.setDoctorName(doctor.trim());
                editingAppointment.setHospitalName(hospital != null ? hospital.trim() : "");
                editingAppointment.setAppointmentType(type);
                editingAppointment.setAppointmentDate(date);
                editingAppointment.setAppointmentTime(time);
                editingAppointment.setReason(reason);
                editingAppointment.setNotes(notes);
                editingAppointment.setReminderEnabled(reminder);
                editingAppointment.setReminderAdvanceMinutes(advanceMins);
 
                appointmentService.updateAppointment(editingAppointment);
                AlertUtil.showInfo("Success", "Appointment updated successfully.");
            }
            loadAppointments();
            handleNewAppointment(null);
        } catch (Exception e) {
            AlertUtil.showError("Error", "Could not save appointment: " + e.getMessage());
        }
    }
 
    @FXML
    private void handleComplete(ActionEvent event) {
        Appointment selected = appointmentTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showWarning("Selection Required", "Please select an appointment first.");
            return;
        }
        try {
            selected.setStatus("COMPLETED");
            appointmentService.updateAppointment(selected);
            loadAppointments();
            AlertUtil.showInfo("Completed", "Appointment marked as completed.");
        } catch (Exception e) {
            AlertUtil.showError("Error", "Could not update status: " + e.getMessage());
        }
    }
 
    @FXML
    private void handleCancel(ActionEvent event) {
        Appointment selected = appointmentTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showWarning("Selection Required", "Please select an appointment first.");
            return;
        }
        try {
            selected.setStatus("CANCELLED");
            appointmentService.updateAppointment(selected);
            loadAppointments();
            AlertUtil.showInfo("Cancelled", "Appointment cancelled successfully.");
        } catch (Exception e) {
            AlertUtil.showError("Error", "Could not update status: " + e.getMessage());
        }
    }
 
    @FXML
    private void handleDelete(ActionEvent event) {
        Appointment selected = appointmentTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showWarning("Selection Required", "Please select an appointment to delete.");
            return;
        }
        if (AlertUtil.showConfirmation("Delete Appointment", "Are you sure you want to delete the appointment with " + selected.getDoctorName() + "?")) {
            try {
                appointmentService.deleteAppointment(selected.getId());
                loadAppointments();
                handleNewAppointment(null);
            } catch (Exception e) {
                AlertUtil.showError("Error", "Could not delete appointment: " + e.getMessage());
            }
        }
    }
 
    @FXML
    private void handleCancelForm(ActionEvent event) {
        handleNewAppointment(null);
    }
 
    private int getAdvanceMinutes(String selected) {
        if ("10 Minutes".equals(selected)) return 10;
        if ("1 Hour".equals(selected)) return 60;
        if ("2 Hours".equals(selected)) return 120;
        return 1440; // Default 1 day
    }
 
    private String getAdvanceLabel(int minutes) {
        if (minutes == 10) return "10 Minutes";
        if (minutes == 60) return "1 Hour";
        if (minutes == 120) return "2 Hours";
        return "1 Day (24h)";
    }
}
