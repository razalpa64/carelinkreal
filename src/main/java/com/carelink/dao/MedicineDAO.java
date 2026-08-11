package com.carelink.dao;

import com.carelink.database.DatabaseConnection;
import com.carelink.model.Medicine;
import com.carelink.model.MedicineSchedule;

import java.sql.*;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MedicineDAO {

    public Medicine createMedicine(Medicine medicine) throws SQLException {
        String sql = "INSERT INTO medicines (patient_id, name, dosage, frequency, instructions, start_date, end_date, quantity, refill_threshold, reminder_enabled) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, medicine.getPatientId());
            pstmt.setString(2, medicine.getName());
            pstmt.setString(3, medicine.getDosage());
            pstmt.setString(4, medicine.getFrequency());
            pstmt.setString(5, medicine.getInstructions());
            pstmt.setDate(6, Date.valueOf(medicine.getStartDate()));
            pstmt.setDate(7, medicine.getEndDate() != null ? Date.valueOf(medicine.getEndDate()) : null);
            pstmt.setInt(8, medicine.getQuantity());
            pstmt.setInt(9, medicine.getRefillThreshold());
            pstmt.setBoolean(10, medicine.isReminderEnabled());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        medicine.setId(rs.getInt(1));
                    }
                }
            }

            // Save schedules
            saveSchedules(conn, medicine.getId(), medicine.getSchedules());
            return medicine;
        }
    }

    public boolean updateMedicine(Medicine medicine) throws SQLException {
        String sql = "UPDATE medicines SET name = ?, dosage = ?, frequency = ?, instructions = ?, start_date = ?, end_date = ?, quantity = ?, refill_threshold = ?, reminder_enabled = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, medicine.getName());
            pstmt.setString(2, medicine.getDosage());
            pstmt.setString(3, medicine.getFrequency());
            pstmt.setString(4, medicine.getInstructions());
            pstmt.setDate(5, Date.valueOf(medicine.getStartDate()));
            pstmt.setDate(6, medicine.getEndDate() != null ? Date.valueOf(medicine.getEndDate()) : null);
            pstmt.setInt(7, medicine.getQuantity());
            pstmt.setInt(8, medicine.getRefillThreshold());
            pstmt.setBoolean(9, medicine.isReminderEnabled());
            pstmt.setInt(10, medicine.getId());

            boolean updated = pstmt.executeUpdate() > 0;
            if (updated) {
                deleteSchedules(conn, medicine.getId());
                saveSchedules(conn, medicine.getId(), medicine.getSchedules());
            }
            return updated;
        }
    }

    public boolean updateQuantity(int medicineId, int newQuantity) throws SQLException {
        String sql = "UPDATE medicines SET quantity = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, newQuantity);
            pstmt.setInt(2, medicineId);
            return pstmt.executeUpdate() > 0;
        }
    }

    public boolean deleteMedicine(int medicineId) throws SQLException {
        String sql = "DELETE FROM medicines WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, medicineId);
            return pstmt.executeUpdate() > 0;
        }
    }

    public List<Medicine> findByPatientId(int patientId) throws SQLException {
        List<Medicine> medicines = new ArrayList<>();
        String sql = "SELECT * FROM medicines WHERE patient_id = ? ORDER BY name ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, patientId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Medicine med = mapResultSetToMedicine(rs);
                    med.setSchedules(getSchedulesForMedicine(conn, med.getId()));
                    medicines.add(med);
                }
            }
        }
        return medicines;
    }

    public Optional<Medicine> findById(int id) throws SQLException {
        String sql = "SELECT * FROM medicines WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Medicine med = mapResultSetToMedicine(rs);
                    med.setSchedules(getSchedulesForMedicine(conn, med.getId()));
                    return Optional.of(med);
                }
            }
        }
        return Optional.empty();
    }

    public List<MedicineSchedule> getActiveSchedules() throws SQLException {
        List<MedicineSchedule> schedules = new ArrayList<>();
        String sql = "SELECT ms.* FROM medicine_schedules ms " +
                     "JOIN medicines m ON ms.medicine_id = m.id " +
                     "WHERE m.reminder_enabled = TRUE AND (m.end_date IS NULL OR m.end_date >= CURDATE())";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                schedules.add(new MedicineSchedule(
                        rs.getInt("id"),
                        rs.getInt("medicine_id"),
                        rs.getTime("reminder_time").toLocalTime()
                ));
            }
        }
        return schedules;
    }

    private void saveSchedules(Connection conn, int medicineId, List<MedicineSchedule> schedules) throws SQLException {
        if (schedules == null || schedules.isEmpty()) return;
        String sql = "INSERT INTO medicine_schedules (medicine_id, reminder_time) VALUES (?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            for (MedicineSchedule s : schedules) {
                pstmt.setInt(1, medicineId);
                pstmt.setTime(2, Time.valueOf(s.getReminderTime()));
                pstmt.addBatch();
            }
            pstmt.executeBatch();
        }
    }

    private void deleteSchedules(Connection conn, int medicineId) throws SQLException {
        String sql = "DELETE FROM medicine_schedules WHERE medicine_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, medicineId);
            pstmt.executeUpdate();
        }
    }

    private List<MedicineSchedule> getSchedulesForMedicine(Connection conn, int medicineId) throws SQLException {
        List<MedicineSchedule> schedules = new ArrayList<>();
        String sql = "SELECT * FROM medicine_schedules WHERE medicine_id = ? ORDER BY reminder_time ASC";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, medicineId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    schedules.add(new MedicineSchedule(
                            rs.getInt("id"),
                            rs.getInt("medicine_id"),
                            rs.getTime("reminder_time").toLocalTime()
                    ));
                }
            }
        }
        return schedules;
    }

    private Medicine mapResultSetToMedicine(ResultSet rs) throws SQLException {
        Medicine med = new Medicine();
        med.setId(rs.getInt("id"));
        med.setPatientId(rs.getInt("patient_id"));
        med.setName(rs.getString("name"));
        med.setDosage(rs.getString("dosage"));
        med.setFrequency(rs.getString("frequency"));
        med.setInstructions(rs.getString("instructions"));
        Date sd = rs.getDate("start_date");
        if (sd != null) med.setStartDate(sd.toLocalDate());
        Date ed = rs.getDate("end_date");
        if (ed != null) med.setEndDate(ed.toLocalDate());
        med.setQuantity(rs.getInt("quantity"));
        med.setRefillThreshold(rs.getInt("refill_threshold"));
        med.setReminderEnabled(rs.getBoolean("reminder_enabled"));
        return med;
    }
}
