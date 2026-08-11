package com.carelink.controller;

import com.carelink.dao.PatientDAO;
import com.carelink.model.Patient;
import com.carelink.service.AuthService;
import com.carelink.util.AlertUtil;
import com.carelink.util.ValidationUtil;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class ProfileController {

    @FXML private TextField fullNameField;
    @FXML private DatePicker dobPicker;
    @FXML private ComboBox<String> genderCombo;
    @FXML private ComboBox<String> bloodGroupCombo;
    @FXML private TextField phoneField;
    @FXML private TextArea addressArea;
    @FXML private TextArea allergiesArea;
    @FXML private TextArea conditionsArea;
    @FXML private Button editSaveButton;
 
    @FXML private TextField bpField;
    @FXML private TextField hrField;
    @FXML private TextField sugarField;
    @FXML private TextField weightField;
    @FXML private TextField tempField;
 
    @FXML private TableView<com.carelink.model.VitalsLog> vitalsTable;
    @FXML private TableColumn<com.carelink.model.VitalsLog, String> colVitalsDate;
    @FXML private TableColumn<com.carelink.model.VitalsLog, String> colVitalsBP;
    @FXML private TableColumn<com.carelink.model.VitalsLog, Integer> colVitalsHR;
    @FXML private TableColumn<com.carelink.model.VitalsLog, Integer> colVitalsSugar;
    @FXML private TableColumn<com.carelink.model.VitalsLog, Double> colVitalsWeight;
    @FXML private TableColumn<com.carelink.model.VitalsLog, Double> colVitalsTemp;
 
    private final PatientDAO patientDAO = new PatientDAO();
    private final com.carelink.dao.VitalsLogDAO vitalsDAO = new com.carelink.dao.VitalsLogDAO();
    private final javafx.collections.ObservableList<com.carelink.model.VitalsLog> vitalsList = FXCollections.observableArrayList();
    private boolean isEditing = false;
    private Patient currentPatient;

    @FXML
    public void initialize() {
        genderCombo.setItems(FXCollections.observableArrayList("Male", "Female", "Other", "Prefer not to say"));
        bloodGroupCombo.setItems(FXCollections.observableArrayList("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"));

        currentPatient = AuthService.getInstance().getCurrentPatient();
        populateFields();
        setFormEditable(true); // Always keep fields editable so user can edit anytime
        isEditing = true;

        // Set up Vitals Table columns
        colVitalsDate.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
                cellData.getValue().getLoggedAt() != null ? cellData.getValue().getLoggedAt().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) : ""
        ));
        colVitalsBP.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("bloodPressure"));
        colVitalsHR.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("heartRate"));
        colVitalsSugar.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("bloodSugar"));
        colVitalsWeight.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("weight"));
        colVitalsTemp.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("temperature"));

        vitalsTable.setItems(vitalsList);
        loadVitalsHistory();
    }

    private void populateFields() {
        if (currentPatient == null) return;
        fullNameField.setText(currentPatient.getFullName());
        dobPicker.setValue(currentPatient.getDateOfBirth());
        genderCombo.setValue(currentPatient.getGender());
        bloodGroupCombo.setValue(currentPatient.getBloodGroup());
        phoneField.setText(currentPatient.getPhone());
        addressArea.setText(currentPatient.getAddress());
        allergiesArea.setText(currentPatient.getAllergies());
        conditionsArea.setText(currentPatient.getMedicalConditions());
    }

    @FXML
    private void handleEditSaveToggle(ActionEvent event) {
        saveChanges();
    }

    @FXML
    private void handleSaveProfile(ActionEvent event) {
        saveChanges();
    }

    private void saveChanges() {
        String fullName = fullNameField.getText();
        String phone = phoneField.getText();

        if (!ValidationUtil.isNotEmpty(fullName)) {
            AlertUtil.showError("Validation Error", "Full name is required.");
            return;
        }

        if (ValidationUtil.isNotEmpty(phone) && !ValidationUtil.isValidPhone(phone)) {
            AlertUtil.showError("Validation Error", "Please enter a valid phone number (at least 8 digits, e.g., 9876543210 or +91 98765 43210).");
            return;
        }

        currentPatient.setFullName(fullName.trim());
        currentPatient.setDateOfBirth(dobPicker.getValue());
        currentPatient.setGender(genderCombo.getValue());
        currentPatient.setBloodGroup(bloodGroupCombo.getValue());
        currentPatient.setPhone(phone != null ? phone.trim() : null);
        currentPatient.setAddress(addressArea.getText());
        currentPatient.setAllergies(allergiesArea.getText());
        currentPatient.setMedicalConditions(conditionsArea.getText());

        try {
            boolean updated = patientDAO.updatePatient(currentPatient);
            if (updated) {
                AuthService.getInstance().setCurrentPatient(currentPatient);
                AlertUtil.showInfo("Profile Saved", "Your medical profile has been saved successfully.");
            }
        } catch (Exception e) {
            AlertUtil.showError("Save Failed", "Could not save profile changes: " + e.getMessage());
        }
    }

    private void setFormEditable(boolean editable) {
        fullNameField.setEditable(editable);
        dobPicker.setDisable(!editable);
        genderCombo.setDisable(!editable);
        bloodGroupCombo.setDisable(!editable);
        phoneField.setEditable(editable);
        addressArea.setEditable(editable);
        allergiesArea.setEditable(editable);
        conditionsArea.setEditable(editable);
    }
 
    private void loadVitalsHistory() {
        if (currentPatient == null) return;
        try {
            vitalsList.setAll(vitalsDAO.findByPatientId(currentPatient.getId()));
        } catch (Exception e) {
            AlertUtil.showError("Error", "Could not load vitals history: " + e.getMessage());
        }
    }
 
    @FXML
    private void handleLogVitals(ActionEvent event) {
        if (currentPatient == null) return;
 
        String bp = bpField.getText().trim();
        String hrStr = hrField.getText().trim();
        String sugarStr = sugarField.getText().trim();
        String weightStr = weightField.getText().trim();
        String tempStr = tempField.getText().trim();
 
        if (bp.isEmpty() && hrStr.isEmpty() && sugarStr.isEmpty() && weightStr.isEmpty() && tempStr.isEmpty()) {
            AlertUtil.showError("Validation Error", "Please enter at least one vital reading to log.");
            return;
        }
 
        try {
            int hr = hrStr.isEmpty() ? 0 : Integer.parseInt(hrStr.replaceAll("[^0-9]", ""));
            int sugar = sugarStr.isEmpty() ? 0 : Integer.parseInt(sugarStr.replaceAll("[^0-9]", ""));
            double weight = weightStr.isEmpty() ? 0.0 : Double.parseDouble(weightStr.replaceAll("[^0-9.]", ""));
            double temp = tempStr.isEmpty() ? 0.0 : Double.parseDouble(tempStr.replaceAll("[^0-9.]", ""));
 
            com.carelink.model.VitalsLog newLog = new com.carelink.model.VitalsLog(
                    0,
                    currentPatient.getId(),
                    bp.isEmpty() ? null : bp,
                    hr,
                    sugar,
                    weight,
                    temp,
                    java.time.LocalDateTime.now()
            );
 
            vitalsDAO.createVitalsLog(newLog);
            AlertUtil.showInfo("Success", "Vitals reading logged successfully.");
 
            // Clear inputs
            bpField.clear();
            hrField.clear();
            sugarField.clear();
            weightField.clear();
            tempField.clear();
 
            // Refresh table
            loadVitalsHistory();
        } catch (NumberFormatException e) {
            AlertUtil.showError("Format Error", "Please enter valid numbers for heart rate, blood sugar, weight, or temperature.");
        } catch (Exception e) {
            AlertUtil.showError("Logging Failed", "Could not save vitals: " + e.getMessage());
        }
    }
}
