package com.carelink.dao;

import com.carelink.database.DatabaseConnection;
import com.carelink.model.Patient;

import java.sql.*;
import java.util.Optional;

public class PatientDAO {

    public Patient createPatient(Patient patient) throws SQLException {
        String sql = "INSERT INTO patients (user_id, full_name, date_of_birth, gender, blood_group, phone, address, allergies, medical_conditions) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, patient.getUserId());
            pstmt.setString(2, patient.getFullName());
            pstmt.setDate(3, patient.getDateOfBirth() != null ? Date.valueOf(patient.getDateOfBirth()) : null);
            pstmt.setString(4, patient.getGender());
            pstmt.setString(5, patient.getBloodGroup());
            pstmt.setString(6, patient.getPhone());
            pstmt.setString(7, patient.getAddress());
            pstmt.setString(8, patient.getAllergies());
            pstmt.setString(9, patient.getMedicalConditions());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        patient.setId(rs.getInt(1));
                    }
                }
            }
            return patient;
        }
    }

    public Optional<Patient> findByUserId(int userId) throws SQLException {
        String sql = "SELECT * FROM patients WHERE user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToPatient(rs));
                }
            }
        }
        return Optional.empty();
    }

    public Optional<Patient> findById(int id) throws SQLException {
        String sql = "SELECT * FROM patients WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToPatient(rs));
                }
            }
        }
        return Optional.empty();
    }

    public boolean updatePatient(Patient patient) throws SQLException {
        String sql = "UPDATE patients SET full_name = ?, date_of_birth = ?, gender = ?, blood_group = ?, phone = ?, address = ?, allergies = ?, medical_conditions = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, patient.getFullName());
            pstmt.setDate(2, patient.getDateOfBirth() != null ? Date.valueOf(patient.getDateOfBirth()) : null);
            pstmt.setString(3, patient.getGender());
            pstmt.setString(4, patient.getBloodGroup());
            pstmt.setString(5, patient.getPhone());
            pstmt.setString(6, patient.getAddress());
            pstmt.setString(7, patient.getAllergies());
            pstmt.setString(8, patient.getMedicalConditions());
            pstmt.setInt(9, patient.getId());

            return pstmt.executeUpdate() > 0;
        }
    }

    private Patient mapResultSetToPatient(ResultSet rs) throws SQLException {
        Patient patient = new Patient();
        patient.setId(rs.getInt("id"));
        patient.setUserId(rs.getInt("user_id"));
        patient.setFullName(rs.getString("full_name"));
        Date dob = rs.getDate("date_of_birth");
        if (dob != null) patient.setDateOfBirth(dob.toLocalDate());
        patient.setGender(rs.getString("gender"));
        patient.setBloodGroup(rs.getString("blood_group"));
        patient.setPhone(rs.getString("phone"));
        patient.setAddress(rs.getString("address"));
        patient.setAllergies(rs.getString("allergies"));
        patient.setMedicalConditions(rs.getString("medical_conditions"));
        patient.setProfileImage(rs.getString("profile_image"));
        
        Timestamp cat = rs.getTimestamp("created_at");
        if (cat != null) patient.setCreatedAt(cat.toLocalDateTime());
        Timestamp uat = rs.getTimestamp("updated_at");
        if (uat != null) patient.setUpdatedAt(uat.toLocalDateTime());

        return patient;
    }
}
