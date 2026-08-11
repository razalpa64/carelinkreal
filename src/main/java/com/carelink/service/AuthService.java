package com.carelink.service;

import com.carelink.dao.PatientDAO;
import com.carelink.dao.UserDAO;
import com.carelink.model.Patient;
import com.carelink.model.User;
import com.carelink.util.PasswordUtil;
import com.carelink.util.ValidationUtil;

import java.sql.SQLException;
import java.util.Optional;

public class AuthService {
    private static AuthService instance;
    private final UserDAO userDAO;
    private final PatientDAO patientDAO;

    private User currentUser;
    private Patient currentPatient;

    private AuthService() {
        this.userDAO = new UserDAO();
        this.patientDAO = new PatientDAO();
    }

    public static synchronized AuthService getInstance() {
        if (instance == null) {
            instance = new AuthService();
        }
        return instance;
    }

    public boolean register(String fullName, String username, String email, String password, String confirmPassword) throws SQLException {
        if (!ValidationUtil.isNotEmpty(fullName)) {
            throw new IllegalArgumentException("Full name is required.");
        }
        if (!ValidationUtil.isNotEmpty(username) || username.length() < 3) {
            throw new IllegalArgumentException("Username must be at least 3 characters.");
        }
        if (!ValidationUtil.isValidEmail(email)) {
            throw new IllegalArgumentException("Please enter a valid email address.");
        }
        if (!ValidationUtil.isNotEmpty(password) || password.length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters.");
        }
        if (!password.equals(confirmPassword)) {
            throw new IllegalArgumentException("Passwords do not match.");
        }

        if (userDAO.findByUsernameOrEmail(username).isPresent()) {
            throw new IllegalArgumentException("Username '" + username + "' is already taken.");
        }
        if (userDAO.findByUsernameOrEmail(email).isPresent()) {
            throw new IllegalArgumentException("Email '" + email + "' is already registered.");
        }

        String passwordHash = PasswordUtil.hashPassword(password);
        User newUser = new User(username.trim(), email.trim(), passwordHash);
        User createdUser = userDAO.createUser(newUser);

        Patient newPatient = new Patient();
        newPatient.setUserId(createdUser.getId());
        newPatient.setFullName(fullName.trim());
        patientDAO.createPatient(newPatient);

        return true;
    }

    public boolean login(String usernameOrEmail, String password) throws SQLException {
        if (!ValidationUtil.isNotEmpty(usernameOrEmail) || !ValidationUtil.isNotEmpty(password)) {
            throw new IllegalArgumentException("Please enter both username/email and password.");
        }

        Optional<User> userOpt = userDAO.findByUsernameOrEmail(usernameOrEmail.trim());
        if (userOpt.isEmpty()) {
            throw new IllegalArgumentException("Invalid credentials. Account not found.");
        }

        User user = userOpt.get();
        if (!PasswordUtil.verifyPassword(password, user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid credentials. Incorrect password.");
        }

        this.currentUser = user;
        Optional<Patient> patientOpt = patientDAO.findByUserId(user.getId());
        this.currentPatient = patientOpt.orElseGet(() -> {
            try {
                Patient p = new Patient();
                p.setUserId(user.getId());
                p.setFullName(user.getUsername());
                return patientDAO.createPatient(p);
            } catch (SQLException e) {
                return null;
            }
        });

        return true;
    }
 
    public boolean autoLogin(String usernameOrEmail) throws SQLException {
        if (!ValidationUtil.isNotEmpty(usernameOrEmail)) {
            return false;
        }
        Optional<User> userOpt = userDAO.findByUsernameOrEmail(usernameOrEmail.trim());
        if (userOpt.isEmpty()) {
            return false;
        }
        User user = userOpt.get();
        this.currentUser = user;
        Optional<Patient> patientOpt = patientDAO.findByUserId(user.getId());
        this.currentPatient = patientOpt.orElseGet(() -> {
            try {
                Patient p = new Patient();
                p.setUserId(user.getId());
                p.setFullName(user.getUsername());
                return patientDAO.createPatient(p);
            } catch (SQLException e) {
                return null;
            }
        });
        return true;
    }

    public void logout() {
        this.currentUser = null;
        this.currentPatient = null;
    }

    public boolean updatePassword(String oldPassword, String newPassword) throws SQLException {
        if (currentUser == null) return false;
        if (!PasswordUtil.verifyPassword(oldPassword, currentUser.getPasswordHash())) {
            throw new IllegalArgumentException("Incorrect current password.");
        }
        if (!ValidationUtil.isNotEmpty(newPassword) || newPassword.length() < 6) {
            throw new IllegalArgumentException("New password must be at least 6 characters.");
        }

        String newHash = PasswordUtil.hashPassword(newPassword);
        boolean updated = userDAO.updatePassword(currentUser.getId(), newHash);
        if (updated) {
            currentUser.setPasswordHash(newHash);
        }
        return updated;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public Patient getCurrentPatient() {
        return currentPatient;
    }

    public void setCurrentPatient(Patient patient) {
        this.currentPatient = patient;
    }
}
