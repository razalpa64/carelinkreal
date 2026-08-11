package com.carelink.dao;

import com.carelink.database.DatabaseConnection;
import com.carelink.model.PatientQR;

import java.sql.*;
import java.util.Optional;

public class PatientQRDAO {

    public PatientQR saveOrUpdateQR(PatientQR qr) throws SQLException {
        String checkSql = "SELECT id FROM patient_qr WHERE patient_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
            checkStmt.setInt(1, qr.getPatientId());
            try (ResultSet rs = checkStmt.executeQuery()) {
                if (rs.next()) {
                    qr.setId(rs.getInt("id"));
                    updateQR(conn, qr);
                } else {
                    insertQR(conn, qr);
                }
            }
        }
        return qr;
    }

    public Optional<PatientQR> findByPatientId(int patientId) throws SQLException {
        String sql = "SELECT * FROM patient_qr WHERE patient_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, patientId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToQR(rs));
                }
            }
        }
        return Optional.empty();
    }

    public Optional<PatientQR> findByToken(String token) throws SQLException {
        String sql = "SELECT * FROM patient_qr WHERE token = ? AND is_active = TRUE";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, token);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToQR(rs));
                }
            }
        }
        return Optional.empty();
    }

    public boolean updatePrivacySettings(PatientQR qr) throws SQLException {
        String sql = "UPDATE patient_qr SET show_full_name = ?, show_blood_group = ?, show_allergies = ?, " +
                     "show_medical_conditions = ?, show_emergency_contacts = ?, show_current_medicines = ?, " +
                     "show_medical_history = ?, show_consultation_notes = ? WHERE patient_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setBoolean(1, qr.isShowFullName());
            pstmt.setBoolean(2, qr.isShowBloodGroup());
            pstmt.setBoolean(3, qr.isShowAllergies());
            pstmt.setBoolean(4, qr.isShowMedicalConditions());
            pstmt.setBoolean(5, qr.isShowEmergencyContacts());
            pstmt.setBoolean(6, qr.isShowCurrentMedicines());
            pstmt.setBoolean(7, qr.isShowMedicalHistory());
            pstmt.setBoolean(8, qr.isShowConsultationNotes());
            pstmt.setInt(9, qr.getPatientId());

            return pstmt.executeUpdate() > 0;
        }
    }

    private void insertQR(Connection conn, PatientQR qr) throws SQLException {
        String sql = "INSERT INTO patient_qr (patient_id, token, is_active, show_full_name, show_blood_group, " +
                     "show_allergies, show_medical_conditions, show_emergency_contacts, show_current_medicines, " +
                     "show_medical_history, show_consultation_notes) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, qr.getPatientId());
            pstmt.setString(2, qr.getToken());
            pstmt.setBoolean(3, qr.isActive());
            pstmt.setBoolean(4, qr.isShowFullName());
            pstmt.setBoolean(5, qr.isShowBloodGroup());
            pstmt.setBoolean(6, qr.isShowAllergies());
            pstmt.setBoolean(7, qr.isShowMedicalConditions());
            pstmt.setBoolean(8, qr.isShowEmergencyContacts());
            pstmt.setBoolean(9, qr.isShowCurrentMedicines());
            pstmt.setBoolean(10, qr.isShowMedicalHistory());
            pstmt.setBoolean(11, qr.isShowConsultationNotes());

            pstmt.executeUpdate();
            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) qr.setId(rs.getInt(1));
            }
        }
    }

    private void updateQR(Connection conn, PatientQR qr) throws SQLException {
        String sql = "UPDATE patient_qr SET token = ?, is_active = ?, show_full_name = ?, show_blood_group = ?, " +
                     "show_allergies = ?, show_medical_conditions = ?, show_emergency_contacts = ?, " +
                     "show_current_medicines = ?, show_medical_history = ?, show_consultation_notes = ? WHERE id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, qr.getToken());
            pstmt.setBoolean(2, qr.isActive());
            pstmt.setBoolean(3, qr.isShowFullName());
            pstmt.setBoolean(4, qr.isShowBloodGroup());
            pstmt.setBoolean(5, qr.isShowAllergies());
            pstmt.setBoolean(6, qr.isShowMedicalConditions());
            pstmt.setBoolean(7, qr.isShowEmergencyContacts());
            pstmt.setBoolean(8, qr.isShowCurrentMedicines());
            pstmt.setBoolean(9, qr.isShowMedicalHistory());
            pstmt.setBoolean(10, qr.isShowConsultationNotes());
            pstmt.setInt(11, qr.getId());

            pstmt.executeUpdate();
        }
    }

    private PatientQR mapResultSetToQR(ResultSet rs) throws SQLException {
        PatientQR qr = new PatientQR();
        qr.setId(rs.getInt("id"));
        qr.setPatientId(rs.getInt("patient_id"));
        qr.setToken(rs.getString("token"));
        qr.setActive(rs.getBoolean("is_active"));
        qr.setShowFullName(rs.getBoolean("show_full_name"));
        qr.setShowBloodGroup(rs.getBoolean("show_blood_group"));
        qr.setShowAllergies(rs.getBoolean("show_allergies"));
        qr.setShowMedicalConditions(rs.getBoolean("show_medical_conditions"));
        qr.setShowEmergencyContacts(rs.getBoolean("show_emergency_contacts"));
        qr.setShowCurrentMedicines(rs.getBoolean("show_current_medicines"));
        qr.setShowMedicalHistory(rs.getBoolean("show_medical_history"));
        qr.setShowConsultationNotes(rs.getBoolean("show_consultation_notes"));

        Timestamp cat = rs.getTimestamp("created_at");
        if (cat != null) qr.setCreatedAt(cat.toLocalDateTime());
        Timestamp eat = rs.getTimestamp("expires_at");
        if (eat != null) qr.setExpiresAt(eat.toLocalDateTime());
        return qr;
    }
}
