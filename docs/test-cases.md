# CareLink QA Test Cases

This document describes the automated and manual testing scenarios designed to verify CareLink's compliance, security, and user experience.

---

## 🤖 Part 1: Automated Unit Tests (JUnit 5)

All unit tests are executed automatically during compilation and build runs. The suite tests utility operations, boundary limits, and validator patterns in memory.

### Test Suite: `com.carelink.CareLinkTest`

| Test Case Name | Objective | Inputs | Expected Output | Status |
| :--- | :--- | :--- | :--- | :---: |
| `testPasswordHashing` | Verify SHA-256 password hashing and validation consistency. | `"mySecurePassword123"` | Output hash is generated; password matches hash; incorrect password fails. | **PASSED** |
| `testPasswordHashingEmpty` | Ensure blank passwords throw correct validation exceptions. | `""` (Empty string) | `IllegalArgumentException` is thrown. | **PASSED** |
| `testEmailValidation` | Test email RFC match patterns. | `"test@example.com"`, `"invalid-email"` | True for valid patterns; False for missing @/domain or nulls. | **PASSED** |
| `testPhoneValidation` | Verify telephone formatting patterns. | `"+1234567890"`, `"abc1234"` | True for digits with prefix; False for letters or too short. | **PASSED** |
| `testDateRangeValidation` | Verify start/end date logic. | `(2026-01-01, 2026-12-31)`, `(2026-01-01, 2025-12-31)` | True if end date is after start or null; False if end is before start. | **PASSED** |
| `testMedicineStockAlert` | Check stock refill warning states. | Stock: 10, Limit: 5 -> Stock: 3, Limit: 5 | `isLowStock()` returns False when above threshold, True when equal/below. | **PASSED** |
| `testMedicineExpiration` | Check medication expiration date checker. | End date: null, future date, past date | `isExpired()` returns True only if end date is in the past. | **PASSED** |

---

## 👤 Part 2: Manual Testing Script (E2E Walkthrough)

To verify the end-to-end patient journey and parametric privacy rendering, follow the manual walkthrough steps in the CareLink application:

### Test Scenario 1: Database Auto-Initialization
1. Delete the `carelink` database if it exists on your MySQL server.
2. Launch the application (`mvn javafx:run` or double-clicking the launcher).
3. **Verify:** Check your MySQL server; the `carelink` schema, all 9 tables, indexes, and academic fictional demo data (`rahul`) must be created automatically. The login screen should load successfully.

### Test Scenario 2: Signup & Login Flow
1. Click `Register` on the login card.
2. Register a new account: Full Name: `Jane Doe`, Username: `jane`, Email: `jane@example.com`, Password: `password123`.
3. **Verify:** Success alert displays. Click OK.
4. Try logging in with: Username: `jane`, Password: `wrong_password`.
5. **Verify:** Red error label displays stating invalid credentials.
6. Log in with: Username: `jane`, Password: `password123`.
7. **Verify:** App loads the Main Dashboard, displaying a welcome message: "Welcome, Jane Doe" and zeroed metrics.

### Test Scenario 3: Profile Updates & Critical Warnings
1. Click `Profile` in the sidebar.
2. Click `Edit Profile`.
3. Input details: Gender: `Female`, Blood Group: `A-`, Phone: `+1 555-0199`, Allergies: `Peanuts, Aspirin`, Medical Conditions: `Type 1 Diabetes`.
4. Click `Save Changes`.
5. **Verify:** Success alert displays, form controls lock (non-editable), and new profile metrics show immediately.

### Test Scenario 4: Medicine Inventory & Stock Alerts
1. Click `Medicines` in the sidebar.
2. Click `+ Add Medicine`.
3. Input: Name: `Metformin`, Dosage: `500 mg`, Frequency: `TWICE_DAILY`, Quantity: `3`, Refill Threshold: `5`, Instructions: `Take with meals`.
4. Click `Save Medicine`.
5. **Verify:** Metformin is added. Since the stock is 3 and the threshold is 5, it displays a yellow warning `⚠️ LOW STOCK (3)`.
6. Return to the `Dashboard` via the sidebar.
7. **Verify:** The yellow `⚠️ Low Stock Alert` banner is displayed at the bottom, listing `Metformin (Remaining: 3 doses)`.
8. Return to `Medicines`. Select Metformin, and click `Refill Stock (+10)`.
9. **Verify:** Stock immediately changes to 13, stock status changes to a green `🟢 OK`, and the low stock banner disappears from the Dashboard.

### Test Scenario 5: Appointments & Advance Alarms
1. Click `Checkups` in the sidebar.
2. Click `+ Schedule Appointment`.
3. Input: Doctor: `Dr. Carter`, Hospital: `St. Jude Clinic`, Date: Today's date, Time: `18:30`, Type: `Consultation`, Reason: `Annual checkup`.
4. Check `Enable Advance Appointment Popup Reminders` and click `Save Appointment`.
5. **Verify:** Appointment is scheduled and listed as `🟡 UPCOMING` with reminders enabled.

### Test Scenario 6: Medical Records Logs
1. Click `Records` in the sidebar.
2. Click `+ Add Medical Record`.
3. Input: Title: `Lipid Panel Lab Work`, Type: `Lab Report`, Date: `2026-05-01`, Doctor: `Dr. Carter`, Diagnosis: `High Cholesterol`, Treatment: `Prescribed Lipitor 10mg`.
4. Click `Save Record`.
5. **Verify:** Record is saved. Selecting the row displays the detailed diagnosis and treatment summary in the lower detailed panel card.

### Test Scenario 7: QR Code & Paramedic Privacy Resolution
1. Click `QR Health` in the sidebar.
2. **Verify:** An active QR image is displayed, showing token `CARELINK-XXXXX-XXXXX`.
3. Toggle checkmarks:
   - Check: `Show Full Name`, `Show Blood Group`, `Show Critical Allergies`.
   - Uncheck: `Show Current Active Medicines`, `Show Medical History`.
4. Click `Save Privacy Settings`.
5. Copy the Token string shown under the QR.
6. In the right-hand **Paramedic Profile Viewer** card, paste the token into the text field and click `Load Profile`.
7. **Verify:** The profile details load:
   - Name: `Jane Doe`
   - Blood Group: `A-`
   - Allergies: `Peanuts, Aspirin`
   - Medicines: `REDACTED [Patient Private]`
   - Medical History: `REDACTED [Patient Private]`
8. Toggles verify that the patient retains strict control over emergency medical disclosures.
