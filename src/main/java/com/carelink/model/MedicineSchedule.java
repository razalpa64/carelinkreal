package com.carelink.model;

import java.time.LocalTime;

public class MedicineSchedule {
    private int id;
    private int medicineId;
    private LocalTime reminderTime;

    public MedicineSchedule() {}

    public MedicineSchedule(int id, int medicineId, LocalTime reminderTime) {
        this.id = id;
        this.medicineId = medicineId;
        this.reminderTime = reminderTime;
    }

    public MedicineSchedule(int medicineId, LocalTime reminderTime) {
        this.medicineId = medicineId;
        this.reminderTime = reminderTime;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getMedicineId() { return medicineId; }
    public void setMedicineId(int medicineId) { this.medicineId = medicineId; }

    public LocalTime getReminderTime() { return reminderTime; }
    public void setReminderTime(LocalTime reminderTime) { this.reminderTime = reminderTime; }
}
