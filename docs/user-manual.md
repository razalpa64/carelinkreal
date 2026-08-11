# CareLink User Manual & Patient Guide

CareLink is a patient-centric, privacy-enabled healthcare organization companion. This manual guides you through using all core systems.

## Getting Started

### 1. Account Creation & Access
- **Registration**: Click "Register" on the login screen. Input your full name, desired username, email address, and a secure password (min. 6 characters).
- **Login**: Use your username or email address and password to log in. 
- **Auto-Database Startup**: When the application runs, it automatically verifies and provisions MySQL tables if they are not already set up.

---

## Screen-by-Screen Feature Walkthrough

### 2. Main Dashboard
- **Header Buttons**:
  - `🚨 EMERGENCY PROFILE` opens the emergency details screen instantly.
  - `📱 MY QR ID` navigates directly to your QR token settings.
- **Summary Metrics**: View count cards for your Active Medicines, Upcoming Checkups, Medical Records, and Daily Adherence percentage.
- **Next Dose & Appointment**: Displays the name and instructions of your next medication due and details of your next scheduled hospital visit.
- **Low Stock Banner**: High-visibility yellow warning banner listing any medicines whose stock has dropped below your set alert threshold.

### 3. Patient Profile
- **Information fields**: Manage legal name, date of birth, gender, blood group, phone number, and residential address.
- **Emergency Warnings**: Register critical allergies (red label) and chronic conditions (blue label).
- **Edit/Save Toggle**: Click "Edit Profile", update fields, and click "Save Changes".

### 4. Medicine Management & Logging
- **View Inventory**: Lists all active medications, dosage, dosing frequency (Once Daily, Twice Daily, Three Times Daily, Custom), stock level, and status (OK, Low Stock, Expired).
- **Refill Stock**: Select a medicine and click `Refill Stock (+10)` to immediately add 10 doses.
- **Add/Edit Form**: Configure start/end dates, current stock quantity, and alert thresholds.
- **Pop-up Reminders**: Background engine triggers full-screen alerts when a dose is due. Click `MARK AS TAKEN` (decrements stock by 1 and logs compliance), `SKIP` (logs as skipped), or `REMIND ME LATER` (snoozes).

### 5. Checkup Appointments
- **Scheduler**: Log upcoming doctor appointments, hospital locations, appointment categories, and visit reasons.
- **Advance Alarms**: Set checkup alert warnings (10 mins, 1 hour, 2 hours, or 1 day before). The background daemon triggers notification boxes when the alarm is due.
- **Action controls**: Complete, cancel, or delete appointments from history.

### 6. Medical Records History
- **Health Logger**: Log clinical diagnoses, scanned prescriptions, vaccination events, and lab results.
- **Detailed Viewer**: Selecting a row displays diagnosis summaries, doctor observations, and treatment plans in a high-readability overview box.

### 7. Emergency Contact Cards
- **Emergency Listing**: Register family members or doctors. Flag one contact as the **Primary Emergency Contact** (starred ⭐).
- **High-Visibility Contact Card**: First responders can view blood group, allergies, conditions, and phone numbers in a crimson-bordered emergency profile. Click `🚨 CALL PRIMARY CONTACT` to initiate dialer simulations.

### 8. QR Health ID & Privacy Matrix
- **Patient QR Code**: Renders a high-resolution, secure QR code.
- **Privacy Toggles**: Patients check or uncheck boxes to choose what data is visible to paramedics when they scan the QR:
  - Toggling off "Show Critical Allergies" or "Show Current Medicines" immediately redacts those fields from paramedic queries.
- **Regenerate Token**: Updates your secure alphanumeric token and regenerates the QR code image.
- **Paramedic Query Loader**: First responders type/paste patient tokens to display the emergency profile honoring all patient privacy toggles.

### 9. Account Settings
- **Change Password**: Input current password and define a new one.
- **Database Status**: Online/Offline badge indicating if the database server is reachable, with host/schema statistics.
