package com.carelink.dao;

import com.carelink.database.DatabaseConnection;
import com.carelink.model.Appointment;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AppointmentDAO {

    public Appointment createAppointment(Appointment appointment) throws SQLException {
        String sql = "INSERT INTO appointments (patient_id, doctor_name, hospital_name, appointment_date, appointment_time, appointment_type, reason, notes, status, reminder_enabled, reminder_advance_minutes) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, appointment.getPatientId());
            pstmt.setString(2, appointment.getDoctorName());
            pstmt.setString(3, appointment.getHospitalName());
            pstmt.setDate(4, Date.valueOf(appointment.getAppointmentDate()));
            pstmt.setTime(5, Time.valueOf(appointment.getAppointmentTime()));
            pstmt.setString(6, appointment.getAppointmentType());
            pstmt.setString(7, appointment.getReason());
            pstmt.setString(8, appointment.getNotes());
            pstmt.setString(9, appointment.getStatus());
            pstmt.setBoolean(10, appointment.isReminderEnabled());
            pstmt.setInt(11, appointment.getReminderAdvanceMinutes());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        appointment.setId(rs.getInt(1));
                    }
                }
            }
            return appointment;
        }
    }

    public boolean updateAppointment(Appointment appointment) throws SQLException {
        String sql = "UPDATE appointments SET doctor_name = ?, hospital_name = ?, appointment_date = ?, appointment_time = ?, appointment_type = ?, reason = ?, notes = ?, status = ?, reminder_enabled = ?, reminder_advance_minutes = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, appointment.getDoctorName());
            pstmt.setString(2, appointment.getHospitalName());
            pstmt.setDate(3, Date.valueOf(appointment.getAppointmentDate()));
            pstmt.setTime(4, Time.valueOf(appointment.getAppointmentTime()));
            pstmt.setString(5, appointment.getAppointmentType());
            pstmt.setString(6, appointment.getReason());
            pstmt.setString(7, appointment.getNotes());
            pstmt.setString(8, appointment.getStatus());
            pstmt.setBoolean(9, appointment.isReminderEnabled());
            pstmt.setInt(10, appointment.getReminderAdvanceMinutes());
            pstmt.setInt(11, appointment.getId());

            return pstmt.executeUpdate() > 0;
        }
    }

    public boolean deleteAppointment(int appointmentId) throws SQLException {
        String sql = "DELETE FROM appointments WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, appointmentId);
            return pstmt.executeUpdate() > 0;
        }
    }

    public List<Appointment> findByPatientId(int patientId) throws SQLException {
        List<Appointment> appointments = new ArrayList<>();
        String sql = "SELECT * FROM appointments WHERE patient_id = ? ORDER BY appointment_date ASC, appointment_time ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, patientId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    appointments.add(mapResultSetToAppointment(rs));
                }
            }
        }
        return appointments;
    }

    public List<Appointment> findUpcomingByPatientId(int patientId) throws SQLException {
        List<Appointment> appointments = new ArrayList<>();
        String sql = "SELECT * FROM appointments WHERE patient_id = ? AND (appointment_date > CURDATE() OR (appointment_date = CURDATE() AND appointment_time >= CURTIME())) AND status = 'UPCOMING' ORDER BY appointment_date ASC, appointment_time ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, patientId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    appointments.add(mapResultSetToAppointment(rs));
                }
            }
        }
        return appointments;
    }

    public Optional<Appointment> findById(int id) throws SQLException {
        String sql = "SELECT * FROM appointments WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToAppointment(rs));
                }
            }
        }
        return Optional.empty();
    }

    private Appointment mapResultSetToAppointment(ResultSet rs) throws SQLException {
        Appointment app = new Appointment();
        app.setId(rs.getInt("id"));
        app.setPatientId(rs.getInt("patient_id"));
        app.setDoctorName(rs.getString("doctor_name"));
        app.setHospitalName(rs.getString("hospital_name"));
        Date ad = rs.getDate("appointment_date");
        if (ad != null) app.setAppointmentDate(ad.toLocalDate());
        Time at = rs.getTime("appointment_time");
        if (at != null) app.setAppointmentTime(at.toLocalTime());
        app.setAppointmentType(rs.getString("appointment_type"));
        app.setReason(rs.getString("reason"));
        app.setNotes(rs.getString("notes"));
        app.setStatus(rs.getString("status"));
        app.setReminderEnabled(rs.getBoolean("reminder_enabled"));
        app.setReminderAdvanceMinutes(rs.getInt("reminder_advance_minutes"));
        return app;
    }
}
