package com.carelink.model;

import java.time.LocalDateTime;

public class MedicineLog {
    private int id;
    private int medicineId;
    private LocalDateTime scheduledTime;
    private LocalDateTime takenTime;
    private String status; // TAKEN, SKIPPED, PENDING

    private String medicineName;
    private String dosage;

    public MedicineLog() {}

    public MedicineLog(int id, int medicineId, LocalDateTime scheduledTime, LocalDateTime takenTime, String status) {
        this.id = id;
        this.medicineId = medicineId;
        this.scheduledTime = scheduledTime;
        this.takenTime = takenTime;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getMedicineId() { return medicineId; }
    public void setMedicineId(int medicineId) { this.medicineId = medicineId; }

    public LocalDateTime getScheduledTime() { return scheduledTime; }
    public void setScheduledTime(LocalDateTime scheduledTime) { this.scheduledTime = scheduledTime; }

    public LocalDateTime getTakenTime() { return takenTime; }
    public void setTakenTime(LocalDateTime takenTime) { this.takenTime = takenTime; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getMedicineName() { return medicineName; }
    public void setMedicineName(String medicineName) { this.medicineName = medicineName; }

    public String getDosage() { return dosage; }
    public void setDosage(String dosage) { this.dosage = dosage; }
}
