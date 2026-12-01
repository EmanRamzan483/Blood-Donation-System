-- ============================================================
-- Blood Donation & Emergency Response System
-- Oracle SQL Database Schema
-- ============================================================

-- Drop tables in reverse dependency order
BEGIN
    EXECUTE IMMEDIATE 'DROP TABLE Notification CASCADE CONSTRAINTS';
EXCEPTION WHEN OTHERS THEN NULL; END;
/
BEGIN
    EXECUTE IMMEDIATE 'DROP TABLE Donation CASCADE CONSTRAINTS';
EXCEPTION WHEN OTHERS THEN NULL; END;
/
BEGIN
    EXECUTE IMMEDIATE 'DROP TABLE BloodRequest CASCADE CONSTRAINTS';
EXCEPTION WHEN OTHERS THEN NULL; END;
/
BEGIN
    EXECUTE IMMEDIATE 'DROP TABLE Admin CASCADE CONSTRAINTS';
EXCEPTION WHEN OTHERS THEN NULL; END;
/
BEGIN
    EXECUTE IMMEDIATE 'DROP TABLE Hospital CASCADE CONSTRAINTS';
EXCEPTION WHEN OTHERS THEN NULL; END;
/
BEGIN
    EXECUTE IMMEDIATE 'DROP TABLE Donor CASCADE CONSTRAINTS';
EXCEPTION WHEN OTHERS THEN NULL; END;
/
BEGIN
    EXECUTE IMMEDIATE 'DROP TABLE Users CASCADE CONSTRAINTS';
EXCEPTION WHEN OTHERS THEN NULL; END;
/
BEGIN
    EXECUTE IMMEDIATE 'DROP TABLE BloodGroup CASCADE CONSTRAINTS';
EXCEPTION WHEN OTHERS THEN NULL; END;
/
BEGIN
    EXECUTE IMMEDIATE 'DROP TABLE Location CASCADE CONSTRAINTS';
EXCEPTION WHEN OTHERS THEN NULL; END;
/
BEGIN
    EXECUTE IMMEDIATE 'DROP SEQUENCE user_seq';
EXCEPTION WHEN OTHERS THEN NULL; END;
/
BEGIN
    EXECUTE IMMEDIATE 'DROP SEQUENCE bloodgroup_seq';
EXCEPTION WHEN OTHERS THEN NULL; END;
/
BEGIN
    EXECUTE IMMEDIATE 'DROP SEQUENCE location_seq';
EXCEPTION WHEN OTHERS THEN NULL; END;
/
BEGIN
    EXECUTE IMMEDIATE 'DROP SEQUENCE donor_seq';
EXCEPTION WHEN OTHERS THEN NULL; END;
/
BEGIN
    EXECUTE IMMEDIATE 'DROP SEQUENCE hospital_seq';
EXCEPTION WHEN OTHERS THEN NULL; END;
/
BEGIN
    EXECUTE IMMEDIATE 'DROP SEQUENCE admin_seq';
EXCEPTION WHEN OTHERS THEN NULL; END;
/
BEGIN
    EXECUTE IMMEDIATE 'DROP SEQUENCE bloodrequest_seq';
EXCEPTION WHEN OTHERS THEN NULL; END;
/
BEGIN
    EXECUTE IMMEDIATE 'DROP SEQUENCE donation_seq';
EXCEPTION WHEN OTHERS THEN NULL; END;
/
BEGIN
    EXECUTE IMMEDIATE 'DROP SEQUENCE notification_seq';
EXCEPTION WHEN OTHERS THEN NULL; END;
/

-- ==================== SEQUENCES ====================

CREATE SEQUENCE user_seq START WITH 1 INCREMENT BY 1 NOCACHE;
CREATE SEQUENCE bloodgroup_seq START WITH 1 INCREMENT BY 1 NOCACHE;
CREATE SEQUENCE location_seq START WITH 1 INCREMENT BY 1 NOCACHE;
CREATE SEQUENCE donor_seq START WITH 1 INCREMENT BY 1 NOCACHE;
CREATE SEQUENCE hospital_seq START WITH 1 INCREMENT BY 1 NOCACHE;
CREATE SEQUENCE admin_seq START WITH 1 INCREMENT BY 1 NOCACHE;
CREATE SEQUENCE bloodrequest_seq START WITH 1 INCREMENT BY 1 NOCACHE;
CREATE SEQUENCE donation_seq START WITH 1 INCREMENT BY 1 NOCACHE;
CREATE SEQUENCE notification_seq START WITH 1 INCREMENT BY 1 NOCACHE;

-- ==================== TABLES ====================

-- 1. Users Table (Superclass)
CREATE TABLE Users (
    UserID      NUMBER PRIMARY KEY,
    Name        VARCHAR2(100) NOT NULL,
    Age         NUMBER NOT NULL CHECK (Age >= 18 AND Age <= 65),
    Gender      VARCHAR2(10) NOT NULL,
    Phone       VARCHAR2(15) NOT NULL,
    Email       VARCHAR2(100) NOT NULL,
    Address     VARCHAR2(255) NOT NULL,
    UserType    VARCHAR2(20) NOT NULL CHECK (UserType IN ('Donor', 'Hospital', 'Admin')),
    CreatedAt   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_users_phone UNIQUE (Phone),
    CONSTRAINT uk_users_email UNIQUE (Email)
);

-- 2. BloodGroup Table
CREATE TABLE BloodGroup (
    BloodGroupID    NUMBER PRIMARY KEY,
    BloodGroupName  VARCHAR2(5) NOT NULL,
    CONSTRAINT uk_bloodgroup_name UNIQUE (BloodGroupName),
    CONSTRAINT chk_bloodgroup_name CHECK (BloodGroupName IN ('O+', 'O-', 'A+', 'A-', 'B+', 'B-', 'AB+', 'AB-'))
);

-- 3. Location Table
CREATE TABLE Location (
    LocationID  NUMBER PRIMARY KEY,
    City        VARCHAR2(50) NOT NULL,
    Area        VARCHAR2(50) NOT NULL
);

-- 4. Donor Table (Subclass of Users)
CREATE TABLE Donor (
    DonorID             NUMBER PRIMARY KEY,
    UserID              NUMBER NOT NULL,
    BloodGroupID        NUMBER NOT NULL,
    AvailabilityStatus  VARCHAR2(20) NOT NULL DEFAULT 'Available',
    LastDonationDate    DATE,
    CONSTRAINT uk_donor_userid UNIQUE (UserID),
    CONSTRAINT fk_donor_user FOREIGN KEY (UserID) REFERENCES Users(UserID) ON DELETE CASCADE,
    CONSTRAINT fk_donor_bloodgroup FOREIGN KEY (BloodGroupID) REFERENCES BloodGroup(BloodGroupID),
    CONSTRAINT chk_donor_availability CHECK (AvailabilityStatus IN ('Available', 'Unavailable', 'Recently Donated'))
);

-- 5. Hospital Table (Subclass of Users)
CREATE TABLE Hospital (
    HospitalID      NUMBER PRIMARY KEY,
    UserID          NUMBER NOT NULL,
    LocationID      NUMBER NOT NULL,
    HospitalName    VARCHAR2(100) NOT NULL,
    ContactNo       VARCHAR2(15) NOT NULL,
    CONSTRAINT uk_hospital_userid UNIQUE (UserID),
    CONSTRAINT fk_hospital_user FOREIGN KEY (UserID) REFERENCES Users(UserID) ON DELETE CASCADE,
    CONSTRAINT fk_hospital_location FOREIGN KEY (LocationID) REFERENCES Location(LocationID)
);

-- 6. Admin Table (Subclass of Users)
CREATE TABLE Admin (
    AdminID     NUMBER PRIMARY KEY,
    UserID      NUMBER NOT NULL,
    AccessLevel VARCHAR2(20) NOT NULL,
    CONSTRAINT uk_admin_userid UNIQUE (UserID),
    CONSTRAINT fk_admin_user FOREIGN KEY (UserID) REFERENCES Users(UserID) ON DELETE CASCADE,
    CONSTRAINT chk_admin_access CHECK (AccessLevel IN ('SuperAdmin', 'ModeratorAdmin', 'ViewOnlyAdmin'))
);

-- 7. BloodRequest Table
CREATE TABLE BloodRequest (
    RequestID       NUMBER PRIMARY KEY,
    HospitalID      NUMBER NOT NULL,
    BloodGroupID    NUMBER NOT NULL,
    UnitsRequired   NUMBER NOT NULL CHECK (UnitsRequired > 0),
    RequestDate     TIMESTAMP NOT NULL,
    UrgencyLevel    VARCHAR2(20) NOT NULL,
    Status          VARCHAR2(20) NOT NULL DEFAULT 'Pending',
    CONSTRAINT fk_bloodrequest_hospital FOREIGN KEY (HospitalID) REFERENCES Hospital(HospitalID) ON DELETE CASCADE,
    CONSTRAINT fk_bloodrequest_bloodgroup FOREIGN KEY (BloodGroupID) REFERENCES BloodGroup(BloodGroupID),
    CONSTRAINT chk_bloodrequest_urgency CHECK (UrgencyLevel IN ('Low', 'Medium', 'High', 'Critical')),
    CONSTRAINT chk_bloodrequest_status CHECK (Status IN ('Pending', 'Partial', 'Completed', 'Cancelled'))
);

-- 8. Donation Table
CREATE TABLE Donation (
    DonationID      NUMBER PRIMARY KEY,
    DonorID         NUMBER NOT NULL,
    RequestID       NUMBER NOT NULL,
    DonationDate    TIMESTAMP NOT NULL,
    UnitsDonated    NUMBER NOT NULL CHECK (UnitsDonated > 0),
    Status          VARCHAR2(20) NOT NULL DEFAULT 'Pending',
    CONSTRAINT fk_donation_donor FOREIGN KEY (DonorID) REFERENCES Donor(DonorID) ON DELETE CASCADE,
    CONSTRAINT fk_donation_request FOREIGN KEY (RequestID) REFERENCES BloodRequest(RequestID) ON DELETE CASCADE,
    CONSTRAINT chk_donation_status CHECK (Status IN ('Successful', 'Failed', 'Pending', 'Declined'))
);

-- 9. Notification Table
CREATE TABLE Notification (
    NotificationID  NUMBER PRIMARY KEY,
    UserID          NUMBER NOT NULL,
    RequestID       NUMBER,
    Message         VARCHAR2(500) NOT NULL,
    DateSent        TIMESTAMP NOT NULL,
    IsRead          NUMBER(1) DEFAULT 0,
    CONSTRAINT fk_notification_user FOREIGN KEY (UserID) REFERENCES Users(UserID) ON DELETE CASCADE,
    CONSTRAINT fk_notification_request FOREIGN KEY (RequestID) REFERENCES BloodRequest(RequestID) ON DELETE CASCADE,
    CONSTRAINT chk_notification_read CHECK (IsRead IN (0, 1))
);

-- ==================== TRIGGERS (Auto-increment) ====================

CREATE OR REPLACE TRIGGER trg_users_id
BEFORE INSERT ON Users FOR EACH ROW
BEGIN
    IF :NEW.UserID IS NULL THEN
        :NEW.UserID := user_seq.NEXTVAL;
    END IF;
END;
/

CREATE OR REPLACE TRIGGER trg_bloodgroup_id
BEFORE INSERT ON BloodGroup FOR EACH ROW
BEGIN
    IF :NEW.BloodGroupID IS NULL THEN
        :NEW.BloodGroupID := bloodgroup_seq.NEXTVAL;
    END IF;
END;
/

CREATE OR REPLACE TRIGGER trg_location_id
BEFORE INSERT ON Location FOR EACH ROW
BEGIN
    IF :NEW.LocationID IS NULL THEN
        :NEW.LocationID := location_seq.NEXTVAL;
    END IF;
END;
/

CREATE OR REPLACE TRIGGER trg_donor_id
BEFORE INSERT ON Donor FOR EACH ROW
BEGIN
    IF :NEW.DonorID IS NULL THEN
        :NEW.DonorID := donor_seq.NEXTVAL;
    END IF;
END;
/

CREATE OR REPLACE TRIGGER trg_hospital_id
BEFORE INSERT ON Hospital FOR EACH ROW
BEGIN
    IF :NEW.HospitalID IS NULL THEN
        :NEW.HospitalID := hospital_seq.NEXTVAL;
    END IF;
END;
/

CREATE OR REPLACE TRIGGER trg_admin_id
BEFORE INSERT ON Admin FOR EACH ROW
BEGIN
    IF :NEW.AdminID IS NULL THEN
        :NEW.AdminID := admin_seq.NEXTVAL;
    END IF;
END;
/

CREATE OR REPLACE TRIGGER trg_bloodrequest_id
BEFORE INSERT ON BloodRequest FOR EACH ROW
BEGIN
    IF :NEW.RequestID IS NULL THEN
        :NEW.RequestID := bloodrequest_seq.NEXTVAL;
    END IF;
END;
/

CREATE OR REPLACE TRIGGER trg_donation_id
BEFORE INSERT ON Donation FOR EACH ROW
BEGIN
    IF :NEW.DonationID IS NULL THEN
        :NEW.DonationID := donation_seq.NEXTVAL;
    END IF;
END;
/

CREATE OR REPLACE TRIGGER trg_notification_id
BEFORE INSERT ON Notification FOR EACH ROW
BEGIN
    IF :NEW.NotificationID IS NULL THEN
        :NEW.NotificationID := notification_seq.NEXTVAL;
    END IF;
END;
/

-- ==================== SAMPLE DATA ====================

-- Blood Groups
INSERT INTO BloodGroup (BloodGroupName) VALUES ('O+');
INSERT INTO BloodGroup (BloodGroupName) VALUES ('O-');
INSERT INTO BloodGroup (BloodGroupName) VALUES ('A+');
INSERT INTO BloodGroup (BloodGroupName) VALUES ('A-');
INSERT INTO BloodGroup (BloodGroupName) VALUES ('B+');
INSERT INTO BloodGroup (BloodGroupName) VALUES ('B-');
INSERT INTO BloodGroup (BloodGroupName) VALUES ('AB+');
INSERT INTO BloodGroup (BloodGroupName) VALUES ('AB-');

-- Locations
INSERT INTO Location (City, Area) VALUES ('Karachi', 'Clifton');
INSERT INTO Location (City, Area) VALUES ('Karachi', 'DHA');
INSERT INTO Location (City, Area) VALUES ('Karachi', 'Gulshan');
INSERT INTO Location (City, Area) VALUES ('Lahore', 'Gulberg');
INSERT INTO Location (City, Area) VALUES ('Lahore', 'DHA');
INSERT INTO Location (City, Area) VALUES ('Islamabad', 'F-10');
INSERT INTO Location (City, Area) VALUES ('Islamabad', 'G-9');
INSERT INTO Location (City, Area) VALUES ('Peshawar', 'Hayatabad');

-- Admin user
INSERT INTO Users (Name, Age, Gender, Phone, Email, Address, UserType) VALUES ('Super Admin', 30, 'Male', '03001000000', 'admin@bds.com', 'System HQ', 'Admin');
INSERT INTO Admin (UserID, AccessLevel) VALUES (1, 'SuperAdmin');

-- Hospital users
INSERT INTO Users (Name, Age, Gender, Phone, Email, Address, UserType) VALUES ('Aga Khan Hospital', 35, 'Other', '02134930051', 'agakhan@hospital.com', 'Stadium Road, Karachi', 'Hospital');
INSERT INTO Hospital (UserID, LocationID, HospitalName, ContactNo) VALUES (2, 1, 'Aga Khan Hospital', '02134930051');

INSERT INTO Users (Name, Age, Gender, Phone, Email, Address, UserType) VALUES ('Shaukat Khanum Hospital', 40, 'Other', '04235945100', 'shaukat@hospital.com', 'M. M. Alam Road, Lahore', 'Hospital');
INSERT INTO Hospital (UserID, LocationID, HospitalName, ContactNo) VALUES (3, 4, 'Shaukat Khanum Hospital', '04235945100');

INSERT INTO Users (Name, Age, Gender, Phone, Email, Address, UserType) VALUES ('PIMS Hospital', 38, 'Other', '05190510292', 'pims@hospital.com', 'G-8, Islamabad', 'Hospital');
INSERT INTO Hospital (UserID, LocationID, HospitalName, ContactNo) VALUES (4, 6, 'PIMS Hospital', '05190510292');

-- Donor users
INSERT INTO Users (Name, Age, Gender, Phone, Email, Address, UserType) VALUES ('Ali Hassan', 28, 'Male', '03111111111', 'ali.hassan@email.com', 'Block 5, Clifton, Karachi', 'Donor');
INSERT INTO Donor (UserID, BloodGroupID, AvailabilityStatus, LastDonationDate) VALUES (5, 1, 'Available', NULL);

INSERT INTO Users (Name, Age, Gender, Phone, Email, Address, UserType) VALUES ('Sara Ahmed', 25, 'Female', '03222222222', 'sara.ahmed@email.com', 'DHA Phase 6, Lahore', 'Donor');
INSERT INTO Donor (UserID, BloodGroupID, AvailabilityStatus, LastDonationDate) VALUES (6, 3, 'Available', NULL);

INSERT INTO Users (Name, Age, Gender, Phone, Email, Address, UserType) VALUES ('Usman Khan', 32, 'Male', '03333333333', 'usman.khan@email.com', 'F-10/3, Islamabad', 'Donor');
INSERT INTO Donor (UserID, BloodGroupID, AvailabilityStatus, LastDonationDate) VALUES (7, 5, 'Available', NULL);

INSERT INTO Users (Name, Age, Gender, Phone, Email, Address, UserType) VALUES ('Fatima Malik', 27, 'Female', '03444444444', 'fatima.malik@email.com', 'Gulshan-e-Iqbal, Karachi', 'Donor');
INSERT INTO Donor (UserID, BloodGroupID, AvailabilityStatus, LastDonationDate) VALUES (8, 2, 'Available', NULL);

INSERT INTO Users (Name, Age, Gender, Phone, Email, Address, UserType) VALUES ('Bilal Raza', 35, 'Male', '03555555555', 'bilal.raza@email.com', 'Gulberg III, Lahore', 'Donor');
INSERT INTO Donor (UserID, BloodGroupID, AvailabilityStatus, LastDonationDate) VALUES (9, 7, 'Recently Donated', SYSDATE - 30);

-- Blood Requests
INSERT INTO BloodRequest (HospitalID, BloodGroupID, UnitsRequired, RequestDate, UrgencyLevel, Status) VALUES (1, 1, 3, CURRENT_TIMESTAMP, 'High', 'Pending');
INSERT INTO BloodRequest (HospitalID, BloodGroupID, UnitsRequired, RequestDate, UrgencyLevel, Status) VALUES (2, 3, 2, CURRENT_TIMESTAMP, 'Critical', 'Pending');
INSERT INTO BloodRequest (HospitalID, BloodGroupID, UnitsRequired, RequestDate, UrgencyLevel, Status) VALUES (3, 5, 5, CURRENT_TIMESTAMP, 'Medium', 'Partial');

-- Donations
INSERT INTO Donation (DonorID, RequestID, DonationDate, UnitsDonated, Status) VALUES (1, 3, CURRENT_TIMESTAMP, 2, 'Successful');

-- Notifications
INSERT INTO Notification (UserID, RequestID, Message, DateSent, IsRead) VALUES (5, 1, 'A blood request matching your blood group O+ has been posted. Your donation could save a life!', CURRENT_TIMESTAMP, 0);
INSERT INTO Notification (UserID, RequestID, Message, DateSent, IsRead) VALUES (6, 2, 'A critical blood request matching your blood group A+ has been posted. Please consider donating.', CURRENT_TIMESTAMP, 0);

COMMIT;
