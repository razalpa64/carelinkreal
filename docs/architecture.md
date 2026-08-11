# CareLink System Architecture

CareLink is a production-grade desktop healthcare management application designed using Java 21, JavaFX, and MySQL. It adheres to a strict layered software design pattern to guarantee separation of concerns, testability, and high maintainability.

## Layered Architecture Overview

The system is organized into the following layers:

```
  +-------------------------------------------------+
  |                   UI LAYER                      |  --> FXML Layouts & CSS Stylesheets
  +-------------------------------------------------+
                           |
                           v
  +-------------------------------------------------+
  |               CONTROLLER LAYER                  |  --> JavaFX Controllers & Event Handlers
  +-------------------------------------------------+
                           |
                           v
  +-------------------------------------------------+
  |                SERVICE LAYER                    |  --> Business Logic & Reminders Daemon
  +-------------------------------------------------+
                           |
                           v
  +-------------------------------------------------+
  |               DATA ACCESS (DAO)                 |  --> CRUD Transactions using JDBC
  +-------------------------------------------------+
                           |
                           v
  +-------------------------------------------------+
  |                DATABASE LAYER                   |  --> Relational Schema (MySQL)
  +-------------------------------------------------+
```

### 1. UI Layer
- Built using **JavaFX 21** controls and layout panes.
- XML-based layouts are stored in `src/main/resources/fxml/` defining UI control hierarchies.
- Styled using a customized healthcare palette in `src/main/resources/css/style.css`. Responsive and active sidebar highlights are managed dynamically.

### 2. Controller Layer
- Java classes located in `com.carelink.controller` that bind to FXML views using the `@FXML` annotation.
- Controllers validate form inputs, catch event signals, and delegate operational actions to the Service layer.

### 3. Service Layer (Business Logic)
- Located in `com.carelink.service`.
- **AuthService**: Handles registration validations, password checks, session management, and password updates.
- **MedicineService**: Configures schedules, updates inventory quantities, and calculates compliance/adherence scores.
- **QRService**: Leverages the **ZXing** barcode library to generate high-resolution PNG QR images from tokens and resolve them back to emergency profiles.
- **ReminderService**: Runs a background `ScheduledExecutorService` daemon thread that periodically checks pending doses and upcoming appointments to trigger JavaFX thread popups.

### 4. Data Access (DAO) Layer
- Located in `com.carelink.dao`.
- Translates object models directly into SQL operations using JDBC.
- Contains separate DAO objects for all core database entities.

### 5. Database Layer
- MySQL relational database storing records across 9 tables.
- Employs foreign key constraints with `ON DELETE CASCADE` to maintain referential integrity.
- Optimized with database indexes on query identifier fields (such as usernames, emails, and tokens).

## Core Technologies
- **Java 21 LTS**: Modern features, records, and enhanced collections.
- **JavaFX 21**: High-performance hardware-accelerated user interfaces.
- **MySQL Connector/J**: Official JDBC driver.
- **ZXing Core & JavaSE**: QR code encoding and image generation.
- **JUnit 5 (Jupiter)**: Unit testing suite.
