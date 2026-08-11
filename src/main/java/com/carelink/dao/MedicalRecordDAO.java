package com.carelink.dao;

import com.carelink.database.DatabaseConnection;
import com.carelink.model.MedicalRecord;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MedicalRecordDAO {

    public MedicalRecord createRecord(MedicalRecord record) throws SQLException {
        String sql = "INSERT INTO medical_records (patient_id, title, record_type, doctor_name, hospital, record_date, description, diagnosis, treatment, notes, attachment_path) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, record.getPatientId());
            pstmt.setString(2, record.getTitle());
            pstmt.setString(3, record.getRecordType());
            pstmt.setString(4, record.getDoctorName());
            pstmt.setString(5, record.getHospital());
            pstmt.setDate(6, Date.valueOf(record.getRecordDate()));
            pstmt.setString(7, record.getDescription());
            pstmt.setString(8, record.getDiagnosis());
            pstmt.setString(9, record.getTreatment());
            pstmt.setString(10, record.getNotes());
            pstmt.setString(11, record.getAttachmentPath());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        record.setId(rs.getInt(1));
                    }
                }
            }
            return record;
        }
    }

    public boolean updateRecord(MedicalRecord record) throws SQLException {
        String sql = "UPDATE medical_records SET title = ?, record_type = ?, doctor_name = ?, hospital = ?, record_date = ?, description = ?, diagnosis = ?, treatment = ?, notes = ?, attachment_path = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, record.getTitle());
            pstmt.setString(2, record.getRecordType());
            pstmt.setString(3, record.getDoctorName());
            pstmt.setString(4, record.getHospital());
            pstmt.setDate(5, Date.valueOf(record.getRecordDate()));
            pstmt.setString(6, record.getDescription());
            pstmt.setString(7, record.getDiagnosis());
            pstmt.setString(8, record.getTreatment());
            pstmt.setString(9, record.getNotes());
            pstmt.setString(10, record.getAttachmentPath());
            pstmt.setInt(11, record.getId());

            return pstmt.executeUpdate() > 0;
        }
    }

    public boolean deleteRecord(int recordId) throws SQLException {
        String sql = "DELETE FROM medical_records WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, recordId);
            return pstmt.executeUpdate() > 0;
        }
    }

    public List<MedicalRecord> findByPatientId(int patientId) throws SQLException {
        List<MedicalRecord> records = new ArrayList<>();
        String sql = "SELECT * FROM medical_records WHERE patient_id = ? ORDER BY record_date DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, patientId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    records.add(mapResultSetToRecord(rs));
                }
            }
        }
        return records;
    }

    public Optional<MedicalRecord> findById(int id) throws SQLException {
        String sql = "SELECT * FROM medical_records WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToRecord(rs));
                }
            }
        }
        return Optional.empty();
    }

    public List<MedicalRecord> searchRecords(int patientId, String query) throws SQLException {
        List<MedicalRecord> records = new ArrayList<>();
        String sql = "SELECT * FROM medical_records WHERE patient_id = ? AND " +
                     "(title LIKE ? OR doctor_name LIKE ? OR hospital LIKE ? OR record_type LIKE ? OR diagnosis LIKE ?) " +
                     "ORDER BY record_date DESC";
        String pattern = "%" + query + "%";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, patientId);
            pstmt.setString(2, pattern);
            pstmt.setString(3, pattern);
            pstmt.setString(4, pattern);
            pstmt.setString(5, pattern);
            pstmt.setString(6, pattern);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    records.add(mapResultSetToRecord(rs));
                }
            }
        }
        return records;
    }

    private MedicalRecord mapResultSetToRecord(ResultSet rs) throws SQLException {
        MedicalRecord rec = new MedicalRecord();
        rec.setId(rs.getInt("id"));
        rec.setPatientId(rs.getInt("patient_id"));
        rec.setTitle(rs.getString("title"));
        rec.setRecordType(rs.getString("record_type"));
        rec.setDoctorName(rs.getString("doctor_name"));
        rec.setHospital(rs.getString("hospital"));
        Date rd = rs.getDate("record_date");
        if (rd != null) rec.setRecordDate(rd.toLocalDate());
        rec.setDescription(rs.getString("description"));
        rec.setDiagnosis(rs.getString("diagnosis"));
        rec.setTreatment(rs.getString("treatment"));
        rec.setNotes(rs.getString("notes"));
        rec.setAttachmentPath(rs.getString("attachment_path"));
        return rec;
    }
}
