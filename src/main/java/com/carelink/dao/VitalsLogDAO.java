package com.carelink.dao;
 
import com.carelink.database.DatabaseConnection;
import com.carelink.model.VitalsLog;
 
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
 
public class VitalsLogDAO {
 
    public VitalsLog createVitalsLog(VitalsLog log) throws SQLException {
        String sql = "INSERT INTO vitals_logs (patient_id, blood_pressure, heart_rate, blood_sugar, weight, temperature) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, log.getPatientId());
            pstmt.setString(2, log.getBloodPressure());
            pstmt.setInt(3, log.getHeartRate());
            pstmt.setInt(4, log.getBloodSugar());
            pstmt.setDouble(5, log.getWeight());
            pstmt.setDouble(6, log.getTemperature());
 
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
 
    public List<VitalsLog> findByPatientId(int patientId) throws SQLException {
        List<VitalsLog> logs = new ArrayList<>();
        String sql = "SELECT * FROM vitals_logs WHERE patient_id = ? ORDER BY logged_at DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, patientId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    VitalsLog log = new VitalsLog();
                    log.setId(rs.getInt("id"));
                    log.setPatientId(rs.getInt("patient_id"));
                    log.setBloodPressure(rs.getString("blood_pressure"));
                    log.setHeartRate(rs.getInt("heart_rate"));
                    log.setBloodSugar(rs.getInt("blood_sugar"));
                    log.setWeight(rs.getDouble("weight"));
                    log.setTemperature(rs.getDouble("temperature"));
                    Timestamp ts = rs.getTimestamp("logged_at");
                    if (ts != null) {
                        log.setLoggedAt(ts.toLocalDateTime());
                    }
                    logs.add(log);
                }
            }
        }
        return logs;
    }
}
