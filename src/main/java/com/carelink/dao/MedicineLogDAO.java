package com.carelink.dao;

import com.carelink.database.DatabaseConnection;
import com.carelink.model.MedicineLog;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class MedicineLogDAO {

    public MedicineLog createLog(MedicineLog log) throws SQLException {
        String sql = "INSERT INTO medicine_logs (medicine_id, scheduled_time, taken_time, status) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, log.getMedicineId());
            pstmt.setTimestamp(2, Timestamp.valueOf(log.getScheduledTime()));
            pstmt.setTimestamp(3, log.getTakenTime() != null ? Timestamp.valueOf(log.getTakenTime()) : null);
            pstmt.setString(4, log.getStatus());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        log.setId(rs.getInt(1));
                    }
                }
            }
            return log;
        }
    }

    public boolean updateStatus(int logId, String status, LocalDateTime takenTime) throws SQLException {
        String sql = "UPDATE medicine_logs SET status = ?, taken_time = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            pstmt.setTimestamp(2, takenTime != null ? Timestamp.valueOf(takenTime) : null);
            pstmt.setInt(3, logId);
            return pstmt.executeUpdate() > 0;
        }
    }

    public List<MedicineLog> findLogsByPatientAndDate(int patientId, LocalDate date) throws SQLException {
        List<MedicineLog> logs = new ArrayList<>();
        String sql = "SELECT ml.*, m.name as medicine_name, m.dosage FROM medicine_logs ml " +
                     "JOIN medicines m ON ml.medicine_id = m.id " +
                     "WHERE m.patient_id = ? AND DATE(ml.scheduled_time) = ? " +
                     "ORDER BY ml.scheduled_time ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, patientId);
            pstmt.setDate(2, Date.valueOf(date));
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    MedicineLog log = new MedicineLog();
                    log.setId(rs.getInt("id"));
                    log.setMedicineId(rs.getInt("medicine_id"));
                    log.setScheduledTime(rs.getTimestamp("scheduled_time").toLocalDateTime());
                    Timestamp tt = rs.getTimestamp("taken_time");
                    if (tt != null) log.setTakenTime(tt.toLocalDateTime());
                    log.setStatus(rs.getString("status"));
                    log.setMedicineName(rs.getString("medicine_name"));
                    log.setDosage(rs.getString("dosage"));
                    logs.add(log);
                }
            }
        }
        return logs;
    }
}
