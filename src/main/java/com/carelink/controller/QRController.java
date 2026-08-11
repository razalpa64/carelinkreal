package com.carelink.controller;
 
import com.carelink.dao.EmergencyContactDAO;
import com.carelink.dao.MedicalRecordDAO;
import com.carelink.dao.MedicineDAO;
import com.carelink.dao.PatientDAO;
import com.carelink.model.*;
import com.carelink.service.AuthService;
import com.carelink.service.QRService;
import com.carelink.util.AlertUtil;
import com.carelink.util.ValidationUtil;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
 
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
 
public class QRController {
 
    @FXML private ImageView qrImageView;
    @FXML private Label tokenLabel;
 
    @FXML private CheckBox nameCheck;
    @FXML private CheckBox bloodCheck;
    @FXML private CheckBox allergiesCheck;
    @FXML private CheckBox conditionsCheck;
    @FXML private CheckBox contactsCheck;
    @FXML private CheckBox medicinesCheck;
    @FXML private CheckBox historyCheck;
    @FXML private CheckBox notesCheck;
 
    @FXML private TextField searchTokenField;
    @FXML private VBox emergencyViewBox;
    
    @FXML private Label resolvedTokenLabel;
    @FXML private Label resolvedName;
    @FXML private Label resolvedBlood;
    @FXML private Label resolvedAllergies;
    @FXML private Label resolvedConditions;
    @FXML private Label resolvedContacts;
    @FXML private Label resolvedMedicines;
    @FXML private Label resolvedHistory;
 
    private final QRService qrService = new QRService();
    private final PatientDAO patientDAO = new PatientDAO();
    private final MedicineDAO medicineDAO = new MedicineDAO();
    private final EmergencyContactDAO contactDAO = new EmergencyContactDAO();
    private final MedicalRecordDAO recordDAO = new MedicalRecordDAO();
 
    private Patient currentPatient;
    private PatientQR currentQR;
 
    @FXML
    public void initialize() {
        currentPatient = AuthService.getInstance().getCurrentPatient();
        loadQRAndPrivacy();
    }
 
    private void loadQRAndPrivacy() {
        if (currentPatient == null) return;
        try {
            currentQR = qrService.getOrCreateQRForPatient(currentPatient.getId());
            displayQRCode(currentQR);
            populatePrivacyMatrix(currentQR);
        } catch (Exception e) {
            AlertUtil.showError("Error", "Could not load QR code settings: " + e.getMessage());
        }
    }
 
    private void displayQRCode(PatientQR qr) {
        if (qr == null || currentPatient == null) return;
        try {
            List<EmergencyContact> contacts = null;
            if (qr.isShowEmergencyContacts()) {
                contacts = contactDAO.findByPatientId(currentPatient.getId());
            }
            List<Medicine> medicines = null;
            if (qr.isShowCurrentMedicines()) {
                medicines = medicineDAO.findByPatientId(currentPatient.getId());
            }
 
            String qrText = buildQrText(currentPatient, qr, contacts, medicines);
            Image image = qrService.generateQRImage(qrText, 250, 250);
            qrImageView.setImage(image);
            tokenLabel.setText("Token: " + qr.getToken());
        } catch (Exception e) {
            System.err.println("Failed to display QR Code image: " + e.getMessage());
        }
    }
 
    private String buildQrText(Patient patient, PatientQR qr, List<EmergencyContact> contacts, List<Medicine> medicines) {
        StringBuilder sb = new StringBuilder();
        sb.append("🚑 CARELINK EMERGENCY MEDICAL ID 🚑\n");
        sb.append("----------------------------------\n");
        
        if (qr.isShowFullName()) {
            sb.append("Patient: ").append(patient.getFullName()).append("\n");
        } else {
            sb.append("Patient: [REDACTED]\n");
        }
        
        if (qr.isShowBloodGroup()) {
            sb.append("Blood Group: ").append(patient.getBloodGroup() != null ? patient.getBloodGroup() : "Unknown").append("\n");
        } else {
            sb.append("Blood Group: [REDACTED]\n");
        }
        
        if (qr.isShowAllergies()) {
            sb.append("Allergies: ").append(ValidationUtil.isNotEmpty(patient.getAllergies()) ? patient.getAllergies() : "None Reported").append("\n");
        } else {
            sb.append("Allergies: [REDACTED]\n");
        }
        
        if (qr.isShowMedicalConditions()) {
            sb.append("Conditions: ").append(ValidationUtil.isNotEmpty(patient.getMedicalConditions()) ? patient.getMedicalConditions() : "None Reported").append("\n");
        } else {
            sb.append("Conditions: [REDACTED]\n");
        }
        
        if (qr.isShowEmergencyContacts() && contacts != null && !contacts.isEmpty()) {
            sb.append("\nContacts:\n");
            for (EmergencyContact c : contacts) {
                sb.append("• ").append(c.getName()).append(" (").append(c.getRelationship()).append("): ").append(c.getPhone()).append("\n");
            }
        }
        
        if (qr.isShowCurrentMedicines() && medicines != null && !medicines.isEmpty()) {
            sb.append("\nActive Meds:\n");
            int count = 0;
            for (Medicine m : medicines) {
                if (!m.isExpired()) {
                    sb.append("• ").append(m.getName()).append(" (").append(m.getDosage() != null ? m.getDosage() : "N/A").append(")\n");
                    count++;
                    if (count >= 3) break;
                }
            }
        }
        
        sb.append("----------------------------------\n");
        sb.append("Verify ID Token: ").append(qr.getToken()).append("\n");
        return sb.toString();
    }
 
    private void populatePrivacyMatrix(PatientQR qr) {
        nameCheck.setSelected(qr.isShowFullName());
        bloodCheck.setSelected(qr.isShowBloodGroup());
        allergiesCheck.setSelected(qr.isShowAllergies());
        conditionsCheck.setSelected(qr.isShowMedicalConditions());
        contactsCheck.setSelected(qr.isShowEmergencyContacts());
        medicinesCheck.setSelected(qr.isShowCurrentMedicines());
        historyCheck.setSelected(qr.isShowMedicalHistory());
        notesCheck.setSelected(qr.isShowConsultationNotes());
    }
 
    @FXML
    private void handleRegenerateToken(ActionEvent event) {
        if (currentPatient == null) return;
        if (AlertUtil.showConfirmation("Regenerate QR ID Token", "Regenerating will invalidate your current QR token code. First responders will no longer be able to scan the previous code. Proceed?")) {
            try {
                currentQR = qrService.regenerateQR(currentPatient.getId());
                displayQRCode(currentQR);
                AlertUtil.showInfo("Success", "New secure health QR token generated.");
            } catch (SQLException e) {
                AlertUtil.showError("Error", "Could not regenerate token: " + e.getMessage());
            }
        }
    }
 
    @FXML
    private void handleSavePrivacy(ActionEvent event) {
        if (currentQR == null) return;
        
        currentQR.setShowFullName(nameCheck.isSelected());
        currentQR.setShowBloodGroup(bloodCheck.isSelected());
        currentQR.setShowAllergies(allergiesCheck.isSelected());
        currentQR.setShowMedicalConditions(conditionsCheck.isSelected());
        currentQR.setShowEmergencyContacts(contactsCheck.isSelected());
        currentQR.setShowCurrentMedicines(medicinesCheck.isSelected());
        currentQR.setShowMedicalHistory(historyCheck.isSelected());
        currentQR.setShowConsultationNotes(notesCheck.isSelected());
 
        try {
            boolean success = qrService.updatePrivacySettings(currentQR);
            if (success) {
                displayQRCode(currentQR);
                AlertUtil.showInfo("Privacy Matrix Updated", "Your QR code access permissions have been updated.");
            } else {
                AlertUtil.showError("Update Failed", "Could not save privacy matrix settings.");
            }
        } catch (SQLException e) {
            AlertUtil.showError("Error", "Database error updating privacy: " + e.getMessage());
        }
    }
 
    @FXML
    private void handleLoadProfile(ActionEvent event) {
        String tokenInput = searchTokenField.getText();
        if (!ValidationUtil.isNotEmpty(tokenInput)) {
            AlertUtil.showWarning("Token Required", "Please enter or paste a secure CareLink token ID.");
            return;
        }
 
        try {
            Optional<PatientQR> resolvedQR = qrService.resolveToken(tokenInput.trim());
            if (resolvedQR.isEmpty()) {
                AlertUtil.showError("Not Found", "Invalid or inactive emergency token. Could not locate record.");
                emergencyViewBox.setVisible(false);
                return;
            }
 
            PatientQR qr = resolvedQR.get();
            Optional<Patient> patientOpt = patientDAO.findById(qr.getPatientId());
            if (patientOpt.isEmpty()) {
                AlertUtil.showError("Error", "Could not locate patient associated with this token.");
                emergencyViewBox.setVisible(false);
                return;
            }
 
            Patient patient = patientOpt.get();
            resolvedTokenLabel.setText("Verified Token: " + qr.getToken());
 
            // 1. Name
            if (qr.isShowFullName()) {
                resolvedName.setText(patient.getFullName());
            } else {
                resolvedName.setText("REDACTED [Patient Private]");
            }
 
            // 2. Blood Group
            if (qr.isShowBloodGroup()) {
                resolvedBlood.setText(patient.getBloodGroup() != null ? patient.getBloodGroup() : "Unknown");
            } else {
                resolvedBlood.setText("REDACTED");
            }
 
            // 3. Allergies
            if (qr.isShowAllergies()) {
                resolvedAllergies.setText(ValidationUtil.isNotEmpty(patient.getAllergies()) ? patient.getAllergies() : "None Reported");
            } else {
                resolvedAllergies.setText("REDACTED [Patient Private]");
            }
 
            // 4. Chronic Conditions
            if (qr.isShowMedicalConditions()) {
                resolvedConditions.setText(ValidationUtil.isNotEmpty(patient.getMedicalConditions()) ? patient.getMedicalConditions() : "None Reported");
            } else {
                resolvedConditions.setText("REDACTED [Patient Private]");
            }
 
            // 5. Contacts
            if (qr.isShowEmergencyContacts()) {
                List<EmergencyContact> contacts = contactDAO.findByPatientId(patient.getId());
                if (contacts.isEmpty()) {
                    resolvedContacts.setText("No emergency contacts registered.");
                } else {
                    StringBuilder sb = new StringBuilder();
                    for (EmergencyContact c : contacts) {
                        sb.append("• ").append(c.getName()).append(" (").append(c.getRelationship()).append(") - ").append(c.getPhone()).append("\n");
                    }
                    resolvedContacts.setText(sb.toString().trim());
                }
            } else {
                resolvedContacts.setText("REDACTED [Patient Private]");
            }
 
            // 6. Current Medicines
            if (qr.isShowCurrentMedicines()) {
                List<Medicine> medicines = medicineDAO.findByPatientId(patient.getId());
                if (medicines.isEmpty()) {
                    resolvedMedicines.setText("No active medications listed.");
                } else {
                    StringBuilder sb = new StringBuilder();
                    for (Medicine m : medicines) {
                        if (!m.isExpired()) {
                            sb.append("• ").append(m.getName()).append(" - ").append(m.getDosage() != null ? m.getDosage() : "Dosage N/A")
                              .append(" (").append(m.getFrequency()).append(") Instructions: ")
                              .append(m.getInstructions() != null ? m.getInstructions() : "None").append("\n");
                        }
                    }
                    resolvedMedicines.setText(sb.toString().isEmpty() ? "No active medications listed." : sb.toString().trim());
                }
            } else {
                resolvedMedicines.setText("REDACTED [Patient Private]");
            }
 
            // 7. Medical History
            if (qr.isShowMedicalHistory()) {
                List<MedicalRecord> records = recordDAO.findByPatientId(patient.getId());
                if (records.isEmpty()) {
                    resolvedHistory.setText("No previous medical records registered.");
                } else {
                    StringBuilder sb = new StringBuilder();
                    for (MedicalRecord r : records) {
                        sb.append("• [").append(r.getRecordDate()).append("] ").append(r.getTitle()).append(" (").append(r.getRecordType()).append(")\n");
                        if (qr.isShowConsultationNotes()) {
                            if (ValidationUtil.isNotEmpty(r.getDiagnosis())) sb.append("   Diagnosis: ").append(r.getDiagnosis()).append("\n");
                            if (ValidationUtil.isNotEmpty(r.getTreatment())) sb.append("   Treatment: ").append(r.getTreatment()).append("\n");
                            if (ValidationUtil.isNotEmpty(r.getDescription())) sb.append("   Notes: ").append(r.getDescription()).append("\n");
                        }
                    }
                    resolvedHistory.setText(sb.toString().trim());
                }
            } else {
                resolvedHistory.setText("REDACTED [Patient Private]");
            }
 
            emergencyViewBox.setVisible(true);
            AlertUtil.showInfo("Emergency Profile Loaded", "Health records successfully retrieved. Please review allergies and conditions.");
        } catch (Exception e) {
            AlertUtil.showError("Error", "Failed resolving profile: " + e.getMessage());
            emergencyViewBox.setVisible(false);
        }
    }
}
