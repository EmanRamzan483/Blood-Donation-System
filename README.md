# 🩸 Blood Donation & Emergency Response System

A complete, full-stack **Blood Donation Management System** built with **Java Swing**, **Oracle SQL**, and **MongoDB**. This application enables comprehensive management of blood donors, hospitals, blood requests, and donations with real-time synchronisation between two databases.

---

## 📋 Table of Contents
- [Features](#features)
- [Tech Stack](#tech-stack)
- [Project Structure](#project-structure)
- [Prerequisites](#prerequisites)
- [Database Setup](#database-setup)
- [Configuration](#configuration)
- [Running the Application](#running-the-application)
- [GUI Overview](#gui-overview)
- [SQL Queries Implemented](#sql-queries-implemented)
- [MongoDB Queries Implemented](#mongodb-queries-implemented)
- [Known Limitations](#known-limitations)

---

## ✨ Features

- **Donor Management** — Register, edit, delete donors; view donation history; search by name/blood group/status
- **Hospital Management** — Full CRUD for hospital records with location tracking
- **Blood Request Management** — Create urgent blood requests with urgency-level colour coding; auto-notify eligible donors
- **Donation Management** — Record donations; validate blood group compatibility & 90-day donor eligibility rule
- **Admin Panel** — System statistics, user management, database sync, notification centre
- **Reports & Queries** — 4 SQL queries (subquery, UNION, INTERSECT, complex JOIN) + 3 MongoDB aggregation pipelines + custom query console
- **Dual DB Sync** — One-click SQL → MongoDB synchronisation; SQL is the source of truth
- **Notifications** — Automatic alerts for eligible donors when a matching blood request is created
- **Dark Theme UI** — Premium dark-mode interface with urgency colour coding and live clock

---

## 🛠 Tech Stack

| Layer          | Technology                 |
|----------------|----------------------------|
| Language       | Java 11+                   |
| GUI            | Java Swing (AWT/Swing)     |
| Relational DB  | Oracle XE 21c / 19c        |
| NoSQL DB       | MongoDB 6+                 |
| Build Tool     | Maven 3.8+                 |
| JDBC Driver    | ojdbc11 23.3.0             |
| Mongo Driver   | mongodb-driver-sync 4.11.0 |
| Logging        | SLF4J + slf4j-simple       |
| Testing        | JUnit 5 + Mockito          |

---

## 📁 Project Structure

```
BloodDonationSystem/
├── src/
│   ├── main/
│   │   ├── java/com/blooddonation/
│   │   │   ├── Main.java                    # Application entry point
│   │   │   ├── ui/                          # Swing panels and dialogs
│   │   │   │   ├── MainWindow.java
│   │   │   │   ├── DonorPanel.java
│   │   │   │   ├── HospitalPanel.java
│   │   │   │   ├── BloodRequestPanel.java
│   │   │   │   ├── DonationPanel.java
│   │   │   │   ├── AdminPanel.java
│   │   │   │   ├── ReportPanel.java
│   │   │   │   └── dialog/
│   │   │   │       ├── AddDonorDialog.java
│   │   │   │       ├── EditDonorDialog.java
│   │   │   │       ├── AddHospitalDialog.java
│   │   │   │       ├── AddBloodRequestDialog.java
│   │   │   │       └── ViewDonationDialog.java
│   │   │   ├── database/
│   │   │   │   ├── sql/                     # Oracle SQL DAOs
│   │   │   │   │   ├── OracleConnection.java
│   │   │   │   │   ├── UserDAO.java
│   │   │   │   │   ├── DonorDAO.java
│   │   │   │   │   ├── HospitalDAO.java
│   │   │   │   │   ├── AdminDAO.java
│   │   │   │   │   ├── BloodGroupDAO.java
│   │   │   │   │   ├── LocationDAO.java
│   │   │   │   │   ├── BloodRequestDAO.java
│   │   │   │   │   ├── DonationDAO.java
│   │   │   │   │   ├── NotificationDAO.java
│   │   │   │   │   └── QueryDAO.java
│   │   │   │   ├── mongo/                   # MongoDB DAOs
│   │   │   │   │   ├── MongoDBConnection.java
│   │   │   │   │   ├── UserMongoDAO.java
│   │   │   │   │   ├── DonorMongoDAO.java
│   │   │   │   │   ├── HospitalMongoDAO.java
│   │   │   │   │   ├── BloodRequestMongoDAO.java
│   │   │   │   │   ├── DonationMongoDAO.java
│   │   │   │   │   └── MongoQueryDAO.java
│   │   │   │   └── sync/
│   │   │   │       └── DatabaseSyncManager.java
│   │   │   ├── models/                      # POJO models
│   │   │   ├── services/                    # Business logic layer
│   │   │   └── utils/                       # Helpers: Validation, Date, Swing
│   │   └── resources/
│   │       ├── db_schema.sql               # Oracle schema + sample data
│   │       └── mongo_schema.json           # MongoDB validator schemas
│   └── test/
│       └── java/com/blooddonation/
│           ├── DAOTest.java
│           └── ServiceTest.java
├── pom.xml
└── README.md
```

---

## ✅ Prerequisites

1. **Java 11+** — `java -version`
2. **Maven 3.8+** — `mvn -version`
3. **Oracle XE 21c or 19c** — running on `localhost:1521` with SID `XE`
4. **MongoDB 6+** — running on `localhost:27017`
5. **Oracle JDBC driver** (`ojdbc11.jar`) accessible via Maven Central

---

## 🗄️ Database Setup

### Oracle SQL

1. Log in to Oracle as `system`:
   ```bash
   sqlplus system/your_password@localhost:1521/XE
   ```

2. Execute the schema script:
   ```sql
   @/path/to/BloodDonationSystem/src/main/resources/db_schema.sql
   ```

   This creates all tables, sequences, triggers, and sample data.

3. Verify:
   ```sql
   SELECT TABLE_NAME FROM USER_TABLES ORDER BY TABLE_NAME;
   ```

### MongoDB

MongoDB collections are created automatically at runtime. The JSON schema validators are defined in `src/main/resources/mongo_schema.json`.

To manually create collections with validators:
```bash
mongosh --eval "db = db.getSiblingDB('blood_donation_system')"
```

---

## ⚙️ Configuration

Database credentials are set directly in the connection classes:

| File | Setting | Default |
|------|---------|---------|
| `OracleConnection.java` | `URL` | `jdbc:oracle:thin:@localhost:1521:XE` |
| `OracleConnection.java` | `USERNAME` | `system` |
| `OracleConnection.java` | `PASSWORD` | `oracle` |
| `MongoDBConnection.java` | `CONNECTION_STRING` | `mongodb://localhost:27017` |
| `MongoDBConnection.java` | `DATABASE_NAME` | `blood_donation_system` |

Change these values to match your environment before building.

---

## 🚀 Running the Application

```bash
# 1. Navigate to project directory
cd BloodDonationSystem

# 2. Compile
mvn clean compile

# 3. Run tests
mvn test

# 4. Launch application
mvn exec:java

# Or build a runnable JAR
mvn clean package
java -jar target/BloodDonationSystem-1.0.0.jar
```

---

## 🖥️ GUI Overview

| Tab | Description |
|-----|-------------|
| 🩸 Donors | Search, add, edit, delete donors; view donation history |
| 🏥 Hospitals | Manage hospitals and their locations |
| 🚨 Blood Requests | Create/cancel requests; colour-coded by urgency |
| 💉 Donations | Record donations; mark as successful/failed/declined |
| ⚙️ Admin | Stats dashboard, sync controls, notifications, user management |
| 📊 Reports | Pre-built SQL & MongoDB queries; custom query console |

---

## 📊 SQL Queries Implemented

| # | Type | Description |
|---|------|-------------|
| 1 | Subquery | Donors with above-average total donation units |
| 2 | UNION | Active donors UNION active hospitals |
| 3 | INTERSECT | Blood groups with available donors AND pending requests |
| 4 | Complex JOIN | Hospital–Donor fulfillment report with aggregation |

---

## 🍃 MongoDB Queries Implemented

| # | Pipeline | Description |
|---|----------|-------------|
| 1 | `$lookup` + `$match` | Donor donation history filtered by blood group |
| 2 | `$group` + `$sum` | Blood requests grouped by urgency level |
| 3 | Multi-stage | Hospital blood statistics (requests, donated, pending) |

---

## ⚠️ Known Limitations

- Oracle XE must be running before the application starts (hard dependency on startup)
- MongoDB is optional — the application runs with reduced functionality if Mongo is offline
- The custom query console executes raw queries — use with caution in production
- Oracle JDBC driver (`ojdbc11`) must be available in Maven local cache or repo
  - If not available: `mvn install:install-file -Dfile=ojdbc11.jar -DgroupId=com.oracle.database.jdbc -DartifactId=ojdbc11 -Dversion=23.3.0.23.09 -Dpackaging=jar`
- Password is stored in plaintext in source — use environment variables for production
