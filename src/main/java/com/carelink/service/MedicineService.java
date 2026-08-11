package com.carelink.service;

import com.carelink.dao.MedicineDAO;
import com.carelink.dao.MedicineLogDAO;
import com.carelink.model.Medicine;
import com.carelink.model.MedicineLog;
import com.carelink.model.MedicineSchedule;
import com.carelink.util.ValidationUtil;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class MedicineService {
    private final MedicineDAO medicineDAO;
    private final MedicineLogDAO medicineLogDAO;

    public MedicineService() {
        this.medicineDAO = new MedicineDAO();
        this.medicineLogDAO = new MedicineLogDAO();
    }

    public Medicine addMedicine(Medicine medicine, List<LocalTime> reminderTimes) throws SQLException {
        if (!ValidationUtil.isNotEmpty(medicine.getName())) {
            throw new IllegalArgumentException("Medicine name is mandatory.");
        }
        if (medicine.getStartDate() == null) {
            throw new IllegalArgumentException("Start date is mandatory.");
        }
        if (!ValidationUtil.isValidDateRange(medicine.getStartDate(), medicine.getEndDate())) {
            throw new IllegalArgumentException("End date cannot be before start date.");
        }
        if (!ValidationUtil.isNonNegative(medicine.getQuantity())) {
            throw new IllegalArgumentException("Quantity cannot be negative.");
        }

        List<MedicineSchedule> schedules = new ArrayList<>();
        if (reminderTimes != null) {
            for (LocalTime t : reminderTimes) {
                schedules.add(new MedicineSchedule(0, t));
            }
        }
        medicine.setSchedules(schedules);
        return medicineDAO.createMedicine(medicine);
    }

    public boolean updateMedicine(Medicine medicine, List<LocalTime> reminderTimes) throws SQLException {
        if (!ValidationUtil.isNotEmpty(medicine.getName())) {
            throw new IllegalArgumentException("Medicine name is mandatory.");
        }
        if (!ValidationUtil.isValidDateRange(medicine.getStartDate(), medicine.getEndDate())) {
            throw new IllegalArgumentException("End date cannot be before start date.");
        }

        List<MedicineSchedule> schedules = new ArrayList<>();
        if (reminderTimes != null) {
            for (LocalTime t : reminderTimes) {
                schedules.add(new MedicineSchedule(medicine.getId(), t));
            }
        }
        medicine.setSchedules(schedules);
        return medicineDAO.updateMedicine(medicine);
    }

    public boolean deleteMedicine(int medicineId) throws SQLException {
        return medicineDAO.deleteMedicine(medicineId);
    }

    public List<Medicine> getMedicinesByPatient(int patientId) throws SQLException {
        return medicineDAO.findByPatientId(patientId);
    }

    public List<Medicine> getLowStockMedicines(int patientId) throws SQLException {
        List<Medicine> all = medicineDAO.findByPatientId(patientId);
        List<Medicine> lowStock = new ArrayList<>();
        for (Medicine m : all) {
            if (m.isLowStock()) lowStock.add(m);
        }
        return lowStock;
    }

    public void logMedicineAction(int medicineId, LocalDateTime scheduledTime, String status) throws SQLException {
        MedicineLog log = new MedicineLog();
        log.setMedicineId(medicineId);
        log.setScheduledTime(scheduledTime);
        log.setStatus(status);
        if ("TAKEN".equalsIgnoreCase(status)) {
            log.setTakenTime(LocalDateTime.now());
            // Decrement stock quantity
            medicineDAO.findById(medicineId).ifPresent(med -> {
                try {
                    if (med.getQuantity() > 0) {
                        medicineDAO.updateQuantity(medicineId, med.getQuantity() - 1);
                    }
                } catch (SQLException e) {
                    System.err.println("Failed to update stock quantity: " + e.getMessage());
                }
            });
        }
        medicineLogDAO.createLog(log);
    }

    public double calculateAdherencePercentage(int patientId, LocalDate date) throws SQLException {
        List<MedicineLog> logs = medicineLogDAO.findLogsByPatientAndDate(patientId, date);
        if (logs.isEmpty()) return 100.0;

        long takenCount = logs.stream().filter(l -> "TAKEN".equalsIgnoreCase(l.getStatus())).count();
        return (double) takenCount / logs.size() * 100.0;
    }
}
