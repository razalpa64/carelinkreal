-- ========================================================
-- CareLink Database Schema Script
-- Technology: MySQL 8.0+ / MariaDB
-- Purpose: Complete Schema for CareLink Healthcare Platform
-- ========================================================

CREATE DATABASE IF NOT EXISTS carelink;
USE carelink;

-- 1. USERS TABLE
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 2. PATIENT PROFILE TABLE
CREATE TABLE IF NOT EXISTS patients (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL UNIQUE,
    full_name VARCHAR(100) NOT NULL,
    date_of_birth DATE,
    gender VARCHAR(20),
    blood_group VARCHAR(10),
    phone VARCHAR(20),
    address TEXT,
    allergies TEXT,
    medical_conditions TEXT,
    profile_image VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 3. MEDICINES TABLE
CREATE TABLE IF NOT EXISTS medicines (
    id INT AUTO_INCREMENT PRIMARY KEY,
    patient_id INT NOT NULL,
    name VARCHAR(100) NOT NULL,
    dosage VARCHAR(50),
    frequency VARCHAR(50) NOT NULL DEFAULT 'ONCE_DAILY',
    instructions TEXT,
    start_date DATE NOT NULL,
    end_date DATE,
    quantity INT DEFAULT 0,
    refill_threshold INT DEFAULT 5,
    reminder_enabled BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (patient_id) REFERENCES patients(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 4. MEDICINE SCHEDULES TABLE
CREATE TABLE IF NOT EXISTS medicine_schedules (
    id INT AUTO_INCREMENT PRIMARY KEY,
    medicine_id INT NOT NULL,
    reminder_time TIME NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (medicine_id) REFERENCES medicines(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 5. MEDICINE LOGS TABLE
CREATE TABLE IF NOT EXISTS medicine_logs (
    id INT AUTO_INCREMENT PRIMARY KEY,
    medicine_id INT NOT NULL,
    scheduled_time DATETIME NOT NULL,
    taken_time DATETIME,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING', -- TAKEN, SKIPPED, PENDING
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (medicine_id) REFERENCES medicines(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 6. APPOINTMENTS TABLE
CREATE TABLE IF NOT EXISTS appointments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    patient_id INT NOT NULL,
    doctor_name VARCHAR(100) NOT NULL,
    hospital_name VARCHAR(150),
    appointment_date DATE NOT NULL,
    appointment_time TIME NOT NULL,
    appointment_type VARCHAR(50) DEFAULT 'General Checkup',
    reason TEXT,
    notes TEXT,
    status VARCHAR(20) DEFAULT 'UPCOMING', -- UPCOMING, COMPLETED, CANCELLED
    reminder_enabled BOOLEAN DEFAULT TRUE,
    reminder_advance_minutes INT DEFAULT 1440,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (patient_id) REFERENCES patients(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 7. MEDICAL RECORDS TABLE
CREATE TABLE IF NOT EXISTS medical_records (
    id INT AUTO_INCREMENT PRIMARY KEY,
    patient_id INT NOT NULL,
    title VARCHAR(150) NOT NULL,
    record_type VARCHAR(50) NOT NULL, -- Diagnosis, Prescription, Lab Report, Scan, Consultation, Vaccination, Other
    doctor_name VARCHAR(100),
    hospital VARCHAR(150),
    record_date DATE NOT NULL,
    description TEXT,
    diagnosis TEXT,
    treatment TEXT,
    notes TEXT,
    attachment_path VARCHAR(255) NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (patient_id) REFERENCES patients(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 8. EMERGENCY CONTACTS TABLE
CREATE TABLE IF NOT EXISTS emergency_contacts (
    id INT AUTO_INCREMENT PRIMARY KEY,
    patient_id INT NOT NULL,
    name VARCHAR(100) NOT NULL,
    relationship VARCHAR(50) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    email VARCHAR(100),
    priority INT DEFAULT 2,
    is_primary BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (patient_id) REFERENCES patients(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 9. PATIENT QR TABLE
CREATE TABLE IF NOT EXISTS patient_qr (
    id INT AUTO_INCREMENT PRIMARY KEY,
    patient_id INT NOT NULL UNIQUE,
    token VARCHAR(100) NOT NULL UNIQUE,
    is_active BOOLEAN DEFAULT TRUE,
    show_full_name BOOLEAN DEFAULT TRUE,
    show_blood_group BOOLEAN DEFAULT TRUE,
    show_allergies BOOLEAN DEFAULT TRUE,
    show_medical_conditions BOOLEAN DEFAULT TRUE,
    show_emergency_contacts BOOLEAN DEFAULT TRUE,
    show_current_medicines BOOLEAN DEFAULT TRUE,
    show_medical_history BOOLEAN DEFAULT TRUE,
    show_consultation_notes BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMP NULL,
    FOREIGN KEY (patient_id) REFERENCES patients(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 10. VITALS LOGS TABLE
CREATE TABLE IF NOT EXISTS vitals_logs (
    id INT AUTO_INCREMENT PRIMARY KEY,
    patient_id INT NOT NULL,
    blood_pressure VARCHAR(20),
    heart_rate INT,
    blood_sugar INT,
    weight DOUBLE,
    temperature DOUBLE,
    logged_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (patient_id) REFERENCES patients(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- INDEXES FOR OPTIMIZED SEARCH
CREATE INDEX idx_vitals_patient ON vitals_logs(patient_id);
CREATE INDEX idx_user_username ON users(username);
CREATE INDEX idx_user_email ON users(email);
CREATE INDEX idx_medicine_patient ON medicines(patient_id);
CREATE INDEX idx_appointment_patient_date ON appointments(patient_id, appointment_date);
CREATE INDEX idx_record_patient_date ON medical_records(patient_id, record_date);
CREATE INDEX idx_qr_token ON patient_qr(token);

-- ========================================================
-- DEMO DATA (FICTIONAL ACADEMIC DEMO ACCOUNTS)
-- Demo Password for 'rahul': demo123 (hashed using SHA-256 with salt)
-- ========================================================

INSERT INTO users (id, username, email, password_hash) VALUES 
(1, 'rahul', 'rahul.kumar@example.com', 'a665a45920422f9d417e4867efdc4fb8a04a1f3fff1fa07e998e86f7f7a27ae3');

INSERT INTO patients (id, user_id, full_name, date_of_birth, gender, blood_group, phone, address, allergies, medical_conditions) VALUES 
(1, 1, 'Rahul Kumar', '1996-05-14', 'Male', 'O+', '+91 98765 43210', '123 Park Avenue, MG Road, Bengaluru', 'Penicillin, Dust Mites', 'Mild Asthma, Mild Hypertension');

INSERT INTO medicines (id, patient_id, name, dosage, frequency, instructions, start_date, end_date, quantity, refill_threshold, reminder_enabled) VALUES 
(1, 1, 'Paracetamol', '500 mg', 'TWICE_DAILY', 'Take after meals with water', '2026-08-01', '2026-08-31', 4, 5, TRUE),
(2, 1, 'Amlodipine', '5 mg', 'ONCE_DAILY', 'Take morning after breakfast', '2026-01-01', '2026-12-31', 25, 10, TRUE);

INSERT INTO medicine_schedules (medicine_id, reminder_time) VALUES 
(1, '08:00:00'),
(1, '20:00:00'),
(2, '09:00:00');

INSERT INTO medicine_logs (medicine_id, scheduled_time, taken_time, status) VALUES 
(1, '2026-08-11 08:00:00', '2026-08-11 08:15:00', 'TAKEN'),
(1, '2026-08-11 20:00:00', NULL, 'PENDING'),
(2, '2026-08-11 09:00:00', '2026-08-11 09:05:00', 'TAKEN');

INSERT INTO appointments (id, patient_id, doctor_name, hospital_name, appointment_date, appointment_time, appointment_type, reason, notes, status) VALUES 
(1, 1, 'Dr. Arun Kumar', 'City Care Hospital', '2026-08-15', '10:30:00', 'General Checkup', 'Routine annual physical exam', 'Bring previous blood test reports', 'UPCOMING'),
(2, 1, 'Dr. Priya Sharma', 'Apollo Specialty Clinic', '2026-08-22', '15:00:00', 'Consultation', 'Asthma inhaler prescription checkup', 'Check peak flow meter readings', 'UPCOMING');

INSERT INTO medical_records (id, patient_id, title, record_type, doctor_name, hospital, record_date, description, diagnosis, treatment) VALUES 
(1, 1, 'Annual Blood Profile', 'Lab Report', 'Dr. Arun Kumar', 'City Care Hospital', '2026-05-10', 'Comprehensive Blood Count & Lipid Panel', 'Normal lipid profile', 'Maintain low salt diet');

INSERT INTO emergency_contacts (id, patient_id, name, relationship, phone, email, priority, is_primary) VALUES 
(1, 1, 'Sunita Kumar', 'Mother', '+91 98765 12345', 'sunita.k@example.com', 1, TRUE),
(2, 1, 'Vikram Kumar', 'Brother', '+91 98765 67890', 'vikram.k@example.com', 2, FALSE);

INSERT INTO patient_qr (id, patient_id, token, is_active) VALUES 
(1, 1, 'CARELINK-8F42A91-X7K29', TRUE);
