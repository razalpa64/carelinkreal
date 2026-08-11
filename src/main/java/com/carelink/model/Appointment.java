package com.carelink.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class Appointment {
    private int id;
    private int patientId;
    private String doctorName;
    private String hospitalName;
    private LocalDate appointmentDate;
    private LocalTime appointmentTime;
    private String appointmentType;
    private String reason;
    private String notes;
    private String status; // UPCOMING, COMPLETED, CANCELLED
    private boolean reminderEnabled;
    private int reminderAdvanceMinutes; // 1440 = 1 day, 120 = 2 hours
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Appointment() {}

    public Appointment(int id, int patientId, String doctorName, String hospitalName, 
                       LocalDate appointmentDate, LocalTime appointmentTime, String appointmentType, 
                       String reason, String notes, String status, boolean reminderEnabled) {
        this.id = id;
        this.patientId = patientId;
        this.doctorName = doctorName;
        this.hospitalName = hospitalName;
        this.appointmentDate = appointmentDate;
        this.appointmentTime = appointmentTime;
        this.appointmentType = appointmentType;
        this.reason = reason;
        this.notes = notes;
        this.status = status;
        this.reminderEnabled = reminderEnabled;
    }

    public LocalDateTime getAppointmentDateTime() {
        if (appointmentDate != null && appointmentTime != null) {
            return LocalDateTime.of(appointmentDate, appointmentTime);
        }
        return null;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getPatientId() { return patientId; }
    public void setPatientId(int patientId) { this.patientId = patientId; }

    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }

    public String getHospitalName() { return hospitalName; }
    public void setHospitalName(String hospitalName) { this.hospitalName = hospitalName; }

    public LocalDate getAppointmentDate() { return appointmentDate; }
    public void setAppointmentDate(LocalDate appointmentDate) { this.appointmentDate = appointmentDate; }

    public LocalTime getAppointmentTime() { return appointmentTime; }
    public void setAppointmentTime(LocalTime appointmentTime) { this.appointmentTime = appointmentTime; }

    public String getAppointmentType() { return appointmentType; }
    public void setAppointmentType(String appointmentType) { this.appointmentType = appointmentType; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public boolean isReminderEnabled() { return reminderEnabled; }
    public void setReminderEnabled(boolean reminderEnabled) { this.reminderEnabled = reminderEnabled; }

    public int getReminderAdvanceMinutes() { return reminderAdvanceMinutes; }
    public void setReminderAdvanceMinutes(int reminderAdvanceMinutes) { this.reminderAdvanceMinutes = reminderAdvanceMinutes; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
