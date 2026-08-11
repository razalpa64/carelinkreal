package com.carelink.service;

import com.carelink.dao.AppointmentDAO;
import com.carelink.model.Appointment;
import com.carelink.util.ValidationUtil;

import java.sql.SQLException;
import java.util.List;

public class AppointmentService {
    private final AppointmentDAO appointmentDAO;

    public AppointmentService() {
        this.appointmentDAO = new AppointmentDAO();
    }

    public Appointment scheduleAppointment(Appointment appointment) throws SQLException {
        if (!ValidationUtil.isNotEmpty(appointment.getDoctorName())) {
            throw new IllegalArgumentException("Doctor name is required.");
        }
        if (appointment.getAppointmentDate() == null || appointment.getAppointmentTime() == null) {
            throw new IllegalArgumentException("Appointment date and time are required.");
        }

        return appointmentDAO.createAppointment(appointment);
    }

    public boolean updateAppointment(Appointment appointment) throws SQLException {
        if (!ValidationUtil.isNotEmpty(appointment.getDoctorName())) {
            throw new IllegalArgumentException("Doctor name is required.");
        }
        return appointmentDAO.updateAppointment(appointment);
    }

    public boolean deleteAppointment(int appointmentId) throws SQLException {
        return appointmentDAO.deleteAppointment(appointmentId);
    }

    public List<Appointment> getAppointmentsForPatient(int patientId) throws SQLException {
        return appointmentDAO.findByPatientId(patientId);
    }

    public List<Appointment> getUpcomingAppointments(int patientId) throws SQLException {
        return appointmentDAO.findUpcomingByPatientId(patientId);
    }
}
