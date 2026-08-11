package com.carelink.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Medicine {
    private int id;
    private int patientId;
    private String name;
    private String dosage;
    private String frequency; // ONCE_DAILY, TWICE_DAILY, THREE_TIMES_DAILY, CUSTOM
    private String instructions;
    private LocalDate startDate;
    private LocalDate endDate;
    private int quantity;
    private int refillThreshold;
    private boolean reminderEnabled;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private List<MedicineSchedule> schedules = new ArrayList<>();

    public Medicine() {}

    public Medicine(int id, int patientId, String name, String dosage, String frequency,
                    String instructions, LocalDate startDate, LocalDate endDate,
                    int quantity, int refillThreshold, boolean reminderEnabled) {
        this.id = id;
        this.patientId = patientId;
        this.name = name;
        this.dosage = dosage;
        this.frequency = frequency;
        this.instructions = instructions;
        this.startDate = startDate;
        this.endDate = endDate;
        this.quantity = quantity;
        this.refillThreshold = refillThreshold;
        this.reminderEnabled = reminderEnabled;
    }

    public boolean isLowStock() {
        return quantity <= refillThreshold;
    }

    public boolean isExpired() {
        return endDate != null && endDate.isBefore(LocalDate.now());
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getPatientId() { return patientId; }
    public void setPatientId(int patientId) { this.patientId = patientId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDosage() { return dosage; }
    public void setDosage(String dosage) { this.dosage = dosage; }

    public String getFrequency() { return frequency; }
    public void setFrequency(String frequency) { this.frequency = frequency; }

    public String getInstructions() { return instructions; }
    public void setInstructions(String instructions) { this.instructions = instructions; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public int getRefillThreshold() { return refillThreshold; }
    public void setRefillThreshold(int refillThreshold) { this.refillThreshold = refillThreshold; }

    public boolean isReminderEnabled() { return reminderEnabled; }
    public void setReminderEnabled(boolean reminderEnabled) { this.reminderEnabled = reminderEnabled; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public List<MedicineSchedule> getSchedules() { return schedules; }
    public void setSchedules(List<MedicineSchedule> schedules) { this.schedules = schedules; }
}
