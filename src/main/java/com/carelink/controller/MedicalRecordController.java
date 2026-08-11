package com.carelink.controller;
 
import com.carelink.model.MedicalRecord;
import com.carelink.model.Patient;
import com.carelink.service.AuthService;
import com.carelink.service.MedicalRecordService;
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
import java.util.ArrayList;
import java.util.List;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.UUID;
 
public class MedicalRecordController {
 
    @FXML private TextField searchField;
    @FXML private ComboBox<String> filterCombo;
 
    @FXML private TableView<MedicalRecord> recordTable;
    @FXML private TableColumn<MedicalRecord, String> colTitle;
    @FXML private TableColumn<MedicalRecord, String> colType;
    @FXML private TableColumn<MedicalRecord, String> colDoctor;
    @FXML private TableColumn<MedicalRecord, String> colHospital;
    @FXML private TableColumn<MedicalRecord, String> colDate;
 
    @FXML private Label detailDiagnosis;
    @FXML private Label detailTreatment;
    @FXML private Label detailDescription;
 
    @FXML private VBox formCard;
    @FXML private Label formTitle;
    @FXML private TextField titleField;
    @FXML private ComboBox<String> typeCombo;
    @FXML private DatePicker datePicker;
    @FXML private TextField doctorField;
    @FXML private TextField hospitalField;
    @FXML private TextField diagnosisField;
    @FXML private TextField treatmentField;
    @FXML private TextArea descriptionField;
    @FXML private Button saveButton;
 
    @FXML private TableColumn<MedicalRecord, String> colAttachment;
    @FXML private Button openAttachmentButton;
    @FXML private Label detailAttachmentLabel;
    @FXML private Label attachmentLabel;
    @FXML private Button removeAttachmentButton;
 
    private final MedicalRecordService recordService = new MedicalRecordService();
    private final ObservableList<MedicalRecord> masterList = FXCollections.observableArrayList();
    private final ObservableList<MedicalRecord> filteredList = FXCollections.observableArrayList();
    private MedicalRecord editingRecord = null;
    private Patient currentPatient;
    private File selectedFile = null;
 
    @FXML
    public void initialize() {
        currentPatient = AuthService.getInstance().getCurrentPatient();
 
        typeCombo.setItems(FXCollections.observableArrayList(
                "Diagnosis", "Prescription", "Lab Report", "Scan", "Consultation", "Vaccination", "Other"
        ));
        typeCombo.setValue("Diagnosis");
 
        filterCombo.setItems(FXCollections.observableArrayList(
                "All Types", "Diagnosis Only", "Prescriptions Only", "Lab Reports Only", "Scans Only", "Vaccinations Only"
        ));
        filterCombo.setValue("All Types");
        filterCombo.setOnAction(e -> applyFilter());
 
        searchField.textProperty().addListener((obs, oldVal, newVal) -> applyFilter());
 
        setupTable();
        loadRecords();
 
        recordTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                populateForm(newSelection);
                showDetails(newSelection);
            }
        });
    }
 
    private void setupTable() {
        colTitle.setCellValueFactory(new PropertyValueFactory<>("title"));
        colType.setCellValueFactory(new PropertyValueFactory<>("recordType"));
        colDoctor.setCellValueFactory(new PropertyValueFactory<>("doctorName"));
        colHospital.setCellValueFactory(new PropertyValueFactory<>("hospital"));
        colDate.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getRecordDate() != null ? cellData.getValue().getRecordDate().toString() : ""));
        colAttachment.setCellValueFactory(cellData -> new SimpleStringProperty(
                ValidationUtil.isNotEmpty(cellData.getValue().getAttachmentPath()) ? "📎 Yes" : ""
        ));
 
        recordTable.setItems(filteredList);
    }
 
    private void loadRecords() {
        if (currentPatient == null) return;
        try {
            List<MedicalRecord> list = recordService.getRecordsByPatient(currentPatient.getId());
            masterList.setAll(list);
            applyFilter();
        } catch (Exception e) {
            AlertUtil.showError("Error", "Failed to load medical records: " + e.getMessage());
        }
    }
 
    private void applyFilter() {
        String filter = filterCombo.getValue();
        String search = searchField.getText() != null ? searchField.getText().toLowerCase().trim() : "";
 
        List<MedicalRecord> result = new ArrayList<>();
        for (MedicalRecord r : masterList) {
            boolean matchesSearch = search.isEmpty() ||
                    r.getTitle().toLowerCase().contains(search) ||
                    (r.getDoctorName() != null && r.getDoctorName().toLowerCase().contains(search)) ||
                    (r.getHospital() != null && r.getHospital().toLowerCase().contains(search)) ||
                    (r.getDiagnosis() != null && r.getDiagnosis().toLowerCase().contains(search));
 
            if (!matchesSearch) continue;
 
            if ("Diagnosis Only".equals(filter) && !"Diagnosis".equalsIgnoreCase(r.getRecordType())) continue;
            if ("Prescriptions Only".equals(filter) && !"Prescription".equalsIgnoreCase(r.getRecordType())) continue;
            if ("Lab Reports Only".equals(filter) && !"Lab Report".equalsIgnoreCase(r.getRecordType())) continue;
            if ("Scans Only".equals(filter) && !"Scan".equalsIgnoreCase(r.getRecordType())) continue;
            if ("Vaccinations Only".equals(filter) && !"Vaccination".equalsIgnoreCase(r.getRecordType())) continue;
 
            result.add(r);
        }
        filteredList.setAll(result);
    }
 
    @FXML
    private void handleNewRecord(ActionEvent event) {
        editingRecord = null;
        formTitle.setText("Log New Record");
        titleField.clear();
        typeCombo.setValue("Diagnosis");
        datePicker.setValue(LocalDate.now());
        doctorField.clear();
        hospitalField.clear();
        diagnosisField.clear();
        treatmentField.clear();
        descriptionField.clear();
        
        selectedFile = null;
        attachmentLabel.setText("No file selected");
        removeAttachmentButton.setVisible(false);
        
        recordTable.getSelectionModel().clearSelection();
        resetDetails();
    }
 
    private void populateForm(MedicalRecord r) {
        editingRecord = r;
        formTitle.setText("Edit Record - " + r.getTitle());
        titleField.setText(r.getTitle());
        typeCombo.setValue(r.getRecordType());
        datePicker.setValue(r.getRecordDate());
        doctorField.setText(r.getDoctorName());
        hospitalField.setText(r.getHospital());
        diagnosisField.setText(r.getDiagnosis());
        treatmentField.setText(r.getTreatment());
        descriptionField.setText(r.getDescription());
        
        if (r.getAttachmentPath() != null && !r.getAttachmentPath().isEmpty()) {
            selectedFile = new File(r.getAttachmentPath());
            attachmentLabel.setText(selectedFile.getName());
            removeAttachmentButton.setVisible(true);
        } else {
            selectedFile = null;
            attachmentLabel.setText("No file selected");
            removeAttachmentButton.setVisible(false);
        }
    }
 
    private void showDetails(MedicalRecord r) {
        detailDiagnosis.setText(ValidationUtil.isNotEmpty(r.getDiagnosis()) ? r.getDiagnosis() : "No formal diagnosis entered.");
        detailTreatment.setText(ValidationUtil.isNotEmpty(r.getTreatment()) ? r.getTreatment() : "No treatment/prescription log entered.");
        
        StringBuilder details = new StringBuilder();
        if (ValidationUtil.isNotEmpty(r.getDescription())) {
            details.append(r.getDescription());
        }
        if (ValidationUtil.isNotEmpty(r.getNotes())) {
            if (details.length() > 0) details.append("\n\n");
            details.append("Additional Notes: ").append(r.getNotes());
        }
        
        detailDescription.setText(details.length() > 0 ? details.toString() : "No additional notes or description.");
        
        if (r.getAttachmentPath() != null && !r.getAttachmentPath().isEmpty()) {
            File f = new File(r.getAttachmentPath());
            detailAttachmentLabel.setText("Attached document: " + f.getName());
            openAttachmentButton.setVisible(true);
        } else {
            detailAttachmentLabel.setText("No document attached");
            openAttachmentButton.setVisible(false);
        }
    }
 
    private void resetDetails() {
        detailDiagnosis.setText("Select a record above to view summary");
        detailTreatment.setText("Select a record above to view treatment details");
        detailDescription.setText("Record description, symptoms, and doctor check notes appear here.");
        detailAttachmentLabel.setText("No document attached");
        openAttachmentButton.setVisible(false);
    }
 
    @FXML
    private void handleSaveRecord(ActionEvent event) {
        String title = titleField.getText();
        String type = typeCombo.getValue();
        LocalDate date = datePicker.getValue();
        String doctor = doctorField.getText();
        String hospital = hospitalField.getText();
        String diagnosis = diagnosisField.getText();
        String treatment = treatmentField.getText();
        String description = descriptionField.getText();
 
        if (!ValidationUtil.isNotEmpty(title)) {
            AlertUtil.showError("Validation Error", "Record title is required.");
            return;
        }
        if (date == null) {
            AlertUtil.showError("Validation Error", "Record date is required.");
            return;
        }
 
        try {
            String finalPath = "";
            if (selectedFile != null) {
                if (selectedFile.exists() && !selectedFile.getPath().contains("uploads")) {
                    File uploadsDir = new File("uploads");
                    if (!uploadsDir.exists()) {
                        uploadsDir.mkdirs();
                    }
                    String extension = "";
                    String name = selectedFile.getName();
                    int lastDot = name.lastIndexOf('.');
                    if (lastDot > 0) {
                        extension = name.substring(lastDot);
                    }
                    String uniqueName = "record_" + UUID.randomUUID().toString() + extension;
                    File destFile = new File(uploadsDir, uniqueName);
                    Files.copy(selectedFile.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                    finalPath = "uploads/" + uniqueName;
                } else {
                    finalPath = selectedFile.getPath().replace(System.getProperty("user.dir") + File.separator, "");
                }
            }
 
            if (editingRecord == null) {
                MedicalRecord newRec = new MedicalRecord(0, currentPatient.getId(), title.trim(), type,
                        doctor != null ? doctor.trim() : "", hospital != null ? hospital.trim() : "",
                        date, description, diagnosis, treatment, "", finalPath);
                recordService.addRecord(newRec);
                AlertUtil.showInfo("Success", "Medical record logged successfully.");
            } else {
                editingRecord.setTitle(title.trim());
                editingRecord.setRecordType(type);
                editingRecord.setRecordDate(date);
                editingRecord.setDoctorName(doctor != null ? doctor.trim() : "");
                editingRecord.setHospital(hospital != null ? hospital.trim() : "");
                editingRecord.setDiagnosis(diagnosis);
                editingRecord.setTreatment(treatment);
                editingRecord.setDescription(description);
                editingRecord.setAttachmentPath(finalPath);
 
                recordService.updateRecord(editingRecord);
                AlertUtil.showInfo("Success", "Medical record updated successfully.");
            }
            loadRecords();
            handleNewRecord(null);
        } catch (Exception e) {
            AlertUtil.showError("Error", "Could not save medical record: " + e.getMessage());
        }
    }
 
    @FXML
    private void handleDelete(ActionEvent event) {
        MedicalRecord selected = recordTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showWarning("Selection Required", "Please select a record to delete.");
            return;
        }
        if (AlertUtil.showConfirmation("Delete Record", "Are you sure you want to delete medical record: " + selected.getTitle() + "?")) {
            try {
                recordService.deleteRecord(selected.getId());
                loadRecords();
                handleNewRecord(null);
            } catch (Exception e) {
                AlertUtil.showError("Error", "Could not delete record: " + e.getMessage());
            }
        }
    }
 
    @FXML
    private void handleCancelForm(ActionEvent event) {
        handleNewRecord(null);
    }
 
    @FXML
    private void handleChooseFile(ActionEvent event) {
        javafx.stage.FileChooser fileChooser = new javafx.stage.FileChooser();
        fileChooser.setTitle("Choose Document (Photo/PDF)");
        fileChooser.getExtensionFilters().addAll(
                new javafx.stage.FileChooser.ExtensionFilter("Document Files (*.pdf, *.png, *.jpg, *.jpeg)", "*.pdf", "*.png", "*.jpg", "*.jpeg"),
                new javafx.stage.FileChooser.ExtensionFilter("All Files", "*.*")
        );
        javafx.stage.Stage stage = (javafx.stage.Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
        File file = fileChooser.showOpenDialog(stage);
        if (file != null) {
            selectedFile = file;
            attachmentLabel.setText(file.getName());
            removeAttachmentButton.setVisible(true);
        }
    }
 
    @FXML
    private void handleRemoveAttachment(ActionEvent event) {
        selectedFile = null;
        attachmentLabel.setText("No file selected");
        removeAttachmentButton.setVisible(false);
    }
 
    @FXML
    private void handleOpenAttachment(ActionEvent event) {
        MedicalRecord selected = recordTable.getSelectionModel().getSelectedItem();
        if (selected == null || selected.getAttachmentPath() == null || selected.getAttachmentPath().isEmpty()) {
            return;
        }
        File file = new File(selected.getAttachmentPath());
        if (!file.exists()) {
            file = new File(System.getProperty("user.dir"), selected.getAttachmentPath());
        }
        if (file.exists()) {
            try {
                java.awt.Desktop.getDesktop().open(file);
            } catch (Exception e) {
                AlertUtil.showError("Error", "Could not open document: " + e.getMessage());
            }
        } else {
            AlertUtil.showError("File Not Found", "The attached file could not be found on disk: " + selected.getAttachmentPath());
        }
    }
}
