# CareLink - Healthcare Management System

**Tagline:** Your Health. Organized. Accessible. Ready When It Matters.

CareLink is a centralized healthcare management desktop platform built with **JavaFX**, **Java 21 LTS**, **JDBC**, **MySQL**, and **ZXing**.

---

## 🚀 Key Features

- 👤 **Personal Health Profile**: Comprehensive medical background, blood group, allergies, chronic conditions.
- 💊 **Medicine Management**: Inventory, dosing schedules, refill threshold low-stock alerts, adherence metrics (Taken/Skipped/Pending).
- ⏰ **Background Reminder Engine**: Non-blocking `ScheduledExecutorService` popups for medicine doses and checkups.
- 🩺 **Doctor Appointments**: Checkups, consultation dates, hospital details, advance reminder alerts.
- 📋 **Medical Records**: Diagnoses, prescriptions, lab reports, scans, vaccination records.
- 🚨 **Emergency Profile & Contacts**: Instant high-visibility critical medical view with primary contact quick-call details.
- 📱 **ZXing QR Health ID**: Dynamic secure patient QR tokens with customizable privacy settings.

---

## 🛠️ Technology Stack

- **Frontend:** JavaFX 21
- **Backend:** Java 21 LTS
- **Database:** MySQL 8.0+
- **Connectivity:** JDBC (PreparedStatement, parameterized queries)
- **Build System:** Apache Maven 3.9+
- **QR Code:** ZXing 3.5+

---

## 📦 Project Setup & Installation

### Prerequisites
1. **JDK 21 LTS** or later installed.
2. **MySQL Server 8.0+** running locally on port 3306.
3. **Apache Maven** installed.

### Database Setup
1. Open MySQL Workbench or MySQL CLI.
2. Execute `database/carelink.sql` to create database `carelink`, schema tables, indexes, and demo data.
3. Copy `.env.example` to `.env` and fill in your MySQL credentials:
   ```env
   DB_HOST=localhost
   DB_PORT=3306
   DB_NAME=carelink
   DB_USERNAME=root
   DB_PASSWORD=your_password
   ```

### Build & Run
```bash
# Compile project
mvn clean compile

# Run tests
mvn test

# Run application
mvn javafx:run
```
