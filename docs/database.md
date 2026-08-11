# CareLink Database Schema Document

CareLink connects to a MySQL database schema representing patient records, medications, schedules, log compliance, appointments, and QR configurations.

## Database E-R Summary

```
  +--------------+          +------------------+
  |    users     |1 ------ 1|     patients     |
  +--------------+          +------------------+
                                  |
                                  | 1
                                  +-----------------------+--------------------+-----------------------+
                                  |                       |                    |                       |
                                  | 1..*                  | 0..*               | 0..*                  | 1
                                  v                       v                    v                       v
                         +-----------------+    +------------------+  +-----------------+    +------------------+
                         |    medicines    |    |   appointments   |  | medical_records |    |    patient_qr    |
                         +-----------------+    +------------------+  +-----------------+    +------------------+
                                  |
                                  +-----------------------+
                                  |                       |
                                  | 1..*                  | 0..*
                                  v                       v
                         +-----------------+    +------------------+
                         |med_schedules    |    |  medicine_logs   |
                         +-----------------+    +------------------+
```

## Schema Table Definitions

### 1. `users`
Stores user credentials for login validation.
- `id` (INT, Primary Key, Auto Increment)
- `username` (VARCHAR(50), Unique, Not Null)
- `email` (VARCHAR(100), Unique, Not Null)
- `password_hash` (VARCHAR(255), Not Null) - SHA-256 with static salt configuration.
- `created_at` / `updated_at` (TIMESTAMP)

### 2. `patients`
Stores profile bio metrics. Matches 1:1 with `users`.
- `id` (INT, Primary Key, Auto Increment)
- `user_id` (INT, Foreign Key referencing `users(id)` ON DELETE CASCADE)
- `full_name` (VARCHAR(100), Not Null)
- `date_of_birth` (DATE)
- `gender` (VARCHAR(20))
- `blood_group` (VARCHAR(10))
- `phone` (VARCHAR(20))
- `address` (TEXT)
- `allergies` (TEXT) - High-visibility emergency info.
- `medical_conditions` (TEXT) - Chronic diseases list.

### 3. `medicines`
Active prescriptions and stock inventories.
- `id` (INT, Primary Key, Auto Increment)
- `patient_id` (INT, Foreign Key referencing `patients(id)` ON DELETE CASCADE)
- `name` (VARCHAR(100), Not Null)
- `dosage` (VARCHAR(50))
- `frequency` (VARCHAR(50), Default 'ONCE_DAILY')
- `instructions` (TEXT)
- `start_date` (DATE, Not Null)
- `end_date` (DATE)
- `quantity` (INT, Default 0) - Doses in stock. Decrements on dose completion.
- `refill_threshold` (INT, Default 5) - Stock level trigger for alerts.
- `reminder_enabled` (BOOLEAN, Default TRUE)

### 4. `medicine_schedules`
Dosing times mapped to a specific medicine.
- `id` (INT, Primary Key, Auto Increment)
- `medicine_id` (INT, Foreign Key referencing `medicines(id)` ON DELETE CASCADE)
- `reminder_time` (TIME, Not Null)

### 5. `medicine_logs`
Historical compliance audits of whether doses were skipped or taken.
- `id` (INT, Primary Key, Auto Increment)
- `medicine_id` (INT, Foreign Key referencing `medicines(id)` ON DELETE CASCADE)
- `scheduled_time` (DATETIME, Not Null)
- `taken_time` (DATETIME) - Populated when marked as TAKEN.
- `status` (VARCHAR(20), Default 'PENDING') - TAKEN, SKIPPED, or PENDING.

### 6. `appointments`
Hospital and clinical checkup dates.
- `id` (INT, Primary Key, Auto Increment)
- `patient_id` (INT, Foreign Key referencing `patients(id)` ON DELETE CASCADE)
- `doctor_name` (VARCHAR(100), Not Null)
- `hospital_name` (VARCHAR(150))
- `appointment_date` (DATE, Not Null)
- `appointment_time` (TIME, Not Null)
- `appointment_type` (VARCHAR(50), Default 'General Checkup')
- `reason` / `notes` (TEXT)
- `status` (VARCHAR(20), Default 'UPCOMING') - UPCOMING, COMPLETED, CANCELLED.
- `reminder_enabled` (BOOLEAN, Default TRUE)
- `reminder_advance_minutes` (INT, Default 1440) - 1 day, 2 hours, etc.

### 7. `medical_records`
Persistent patient health records.
- `id` (INT, Primary Key, Auto Increment)
- `patient_id` (INT, Foreign Key referencing `patients(id)` ON DELETE CASCADE)
- `title` (VARCHAR(150), Not Null)
- `record_type` (VARCHAR(50), Not Null) - Diagnosis, Prescription, Lab Report, Scan, Consultation, Vaccination, Other.
- `doctor_name` / `hospital` (VARCHAR)
- `record_date` (DATE, Not Null)
- `description` / `diagnosis` / `treatment` / `notes` (TEXT)

### 8. `emergency_contacts`
Paramedic emergency contacts.
- `id` (INT, Primary Key, Auto Increment)
- `patient_id` (INT, Foreign Key referencing `patients(id)` ON DELETE CASCADE)
- `name` / `relationship` / `phone` / `email`
- `priority` (INT, Default 2)
- `is_primary` (BOOLEAN, Default FALSE) - Set to true for high-visibility dialing.

### 9. `patient_qr`
ZXing Token resolution & privacy toggles.
- `id` (INT, Primary Key, Auto Increment)
- `patient_id` (INT, Foreign Key referencing `patients(id)` ON DELETE CASCADE)
- `token` (VARCHAR(100), Unique, Not Null) - e.g. `CARELINK-8F42A91-X7K29`.
- `is_active` (BOOLEAN, Default TRUE)
- `show_full_name` / `show_blood_group` / `show_allergies` / `show_medical_conditions` / `show_emergency_contacts` / `show_current_medicines` / `show_medical_history` / `show_consultation_notes` (BOOLEAN) - Privacy Matrix checklist.

## Optimization Indexes
Indexes are configured to ensure speedy search lookups:
- `idx_user_username` on `users(username)`
- `idx_user_email` on `users(email)`
- `idx_medicine_patient` on `medicines(patient_id)`
- `idx_appointment_patient_date` on `appointments(patient_id, appointment_date)`
- `idx_record_patient_date` on `medical_records(patient_id, record_date)`
- `idx_qr_token` on `patient_qr(token)`
