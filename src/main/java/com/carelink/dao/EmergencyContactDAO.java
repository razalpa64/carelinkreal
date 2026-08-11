package com.carelink.dao;

import com.carelink.database.DatabaseConnection;
import com.carelink.model.EmergencyContact;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EmergencyContactDAO {

    public EmergencyContact createContact(EmergencyContact contact) throws SQLException {
        if (contact.isPrimaryContact()) {
            clearPrimaryFlag(contact.getPatientId());
        }

        String sql = "INSERT INTO emergency_contacts (patient_id, name, relationship, phone, email, priority, is_primary) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, contact.getPatientId());
            pstmt.setString(2, contact.getName());
            pstmt.setString(3, contact.getRelationship());
            pstmt.setString(4, contact.getPhone());
            pstmt.setString(5, contact.getEmail());
            pstmt.setInt(6, contact.getPriority());
            pstmt.setBoolean(7, contact.isPrimaryContact());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        contact.setId(rs.getInt(1));
                    }
                }
            }
            return contact;
        }
    }

    public boolean updateContact(EmergencyContact contact) throws SQLException {
        if (contact.isPrimaryContact()) {
            clearPrimaryFlag(contact.getPatientId());
        }

        String sql = "UPDATE emergency_contacts SET name = ?, relationship = ?, phone = ?, email = ?, priority = ?, is_primary = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, contact.getName());
            pstmt.setString(2, contact.getRelationship());
            pstmt.setString(3, contact.getPhone());
            pstmt.setString(4, contact.getEmail());
            pstmt.setInt(5, contact.getPriority());
            pstmt.setBoolean(6, contact.isPrimaryContact());
            pstmt.setInt(7, contact.getId());

            return pstmt.executeUpdate() > 0;
        }
    }

    public boolean deleteContact(int contactId) throws SQLException {
        String sql = "DELETE FROM emergency_contacts WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, contactId);
            return pstmt.executeUpdate() > 0;
        }
    }

    public List<EmergencyContact> findByPatientId(int patientId) throws SQLException {
        List<EmergencyContact> contacts = new ArrayList<>();
        String sql = "SELECT * FROM emergency_contacts WHERE patient_id = ? ORDER BY is_primary DESC, priority ASC, name ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, patientId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    contacts.add(mapResultSetToContact(rs));
                }
            }
        }
        return contacts;
    }

    public boolean setPrimaryContact(int patientId, int contactId) throws SQLException {
        clearPrimaryFlag(patientId);
        String sql = "UPDATE emergency_contacts SET is_primary = TRUE WHERE id = ? AND patient_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, contactId);
            pstmt.setInt(2, patientId);
            return pstmt.executeUpdate() > 0;
        }
    }

    private void clearPrimaryFlag(int patientId) throws SQLException {
        String sql = "UPDATE emergency_contacts SET is_primary = FALSE WHERE patient_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, patientId);
            pstmt.executeUpdate();
        }
    }

    private EmergencyContact mapResultSetToContact(ResultSet rs) throws SQLException {
        EmergencyContact contact = new EmergencyContact();
        contact.setId(rs.getInt("id"));
        contact.setPatientId(rs.getInt("patient_id"));
        contact.setName(rs.getString("name"));
        contact.setRelationship(rs.getString("relationship"));
        contact.setPhone(rs.getString("phone"));
        contact.setEmail(rs.getString("email"));
        contact.setPriority(rs.getInt("priority"));
        contact.setPrimaryContact(rs.getBoolean("is_primary"));
        return contact;
    }
}
