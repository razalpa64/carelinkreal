package com.carelink.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class MedicalRecord {
    private int id;
    private int patientId;
    private String title;
    private String recordType; // Diagnosis, Prescription, Lab Report, Scan, Consultation, Vaccination, Other
    private String doctorName;
    private String hospital;
    private LocalDate recordDate;
    private String description;
    private String diagnosis;
    private String treatment;
    private String notes;
    private String attachmentPath;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public MedicalRecord() {}

    public MedicalRecord(int id, int patientId, String title, String recordType, String doctorName,
                         String hospital, LocalDate recordDate, String description, String diagnosis,
                         String treatment, String notes) {
        this(id, patientId, title, recordType, doctorName, hospital, recordDate, description, diagnosis, treatment, notes, null);
    }

    public MedicalRecord(int id, int patientId, String title, String recordType, String doctorName,
                         String hospital, LocalDate recordDate, String description, String diagnosis,
                         String treatment, String notes, String attachmentPath) {
        this.id = id;
        this.patientId = patientId;
        this.title = title;
        this.recordType = recordType;
        this.doctorName = doctorName;
        this.hospital = hospital;
        this.recordDate = recordDate;
        this.description = description;
        this.diagnosis = diagnosis;
        this.treatment = treatment;
        this.notes = notes;
        this.attachmentPath = attachmentPath;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getPatientId() { return patientId; }
    public void setPatientId(int patientId) { this.patientId = patientId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getRecordType() { return recordType; }
    public void setRecordType(String recordType) { this.recordType = recordType; }

    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }

    public String getHospital() { return hospital; }
    public void setHospital(String hospital) { this.hospital = hospital; }

    public LocalDate getRecordDate() { return recordDate; }
    public void setRecordDate(LocalDate recordDate) { this.recordDate = recordDate; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getDiagnosis() { return diagnosis; }
    public void setDiagnosis(String diagnosis) { this.diagnosis = diagnosis; }

    public String getTreatment() { return treatment; }
    public void setTreatment(String treatment) { this.treatment = treatment; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
 
    public String getAttachmentPath() { return attachmentPath; }
    public void setAttachmentPath(String attachmentPath) { this.attachmentPath = attachmentPath; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
