package com.carelink.model;

import java.time.LocalDateTime;

public class PatientQR {
    private int id;
    private int patientId;
    private String token;
    private boolean active;
    
    // Privacy Matrix Toggles
    private boolean showFullName = true;
    private boolean showBloodGroup = true;
    private boolean showAllergies = true;
    private boolean showMedicalConditions = true;
    private boolean showEmergencyContacts = true;
    private boolean showCurrentMedicines = true;
    private boolean showMedicalHistory = true;
    private boolean showConsultationNotes = false;

    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;

    public PatientQR() {}

    public PatientQR(int id, int patientId, String token, boolean active) {
        this.id = id;
        this.patientId = patientId;
        this.token = token;
        this.active = active;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getPatientId() { return patientId; }
    public void setPatientId(int patientId) { this.patientId = patientId; }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public boolean isShowFullName() { return showFullName; }
    public void setShowFullName(boolean showFullName) { this.showFullName = showFullName; }

    public boolean isShowBloodGroup() { return showBloodGroup; }
    public void setShowBloodGroup(boolean showBloodGroup) { this.showBloodGroup = showBloodGroup; }

    public boolean isShowAllergies() { return showAllergies; }
    public void setShowAllergies(boolean showAllergies) { this.showAllergies = showAllergies; }

    public boolean isShowMedicalConditions() { return showMedicalConditions; }
    public void setShowMedicalConditions(boolean showMedicalConditions) { this.showMedicalConditions = showMedicalConditions; }

    public boolean isShowEmergencyContacts() { return showEmergencyContacts; }
    public void setShowEmergencyContacts(boolean showEmergencyContacts) { this.showEmergencyContacts = showEmergencyContacts; }

    public boolean isShowCurrentMedicines() { return showCurrentMedicines; }
    public void setShowCurrentMedicines(boolean showCurrentMedicines) { this.showCurrentMedicines = showCurrentMedicines; }

    public boolean isShowMedicalHistory() { return showMedicalHistory; }
    public void setShowMedicalHistory(boolean showMedicalHistory) { this.showMedicalHistory = showMedicalHistory; }

    public boolean isShowConsultationNotes() { return showConsultationNotes; }
    public void setShowConsultationNotes(boolean showConsultationNotes) { this.showConsultationNotes = showConsultationNotes; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getExpiresAt() { return expiresAt; }
    public void setExpiresAt(LocalDateTime expiresAt) { this.expiresAt = expiresAt; }
}
