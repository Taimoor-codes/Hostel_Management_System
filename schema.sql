-- ═══════════════════════════════════════════════════════
-- HOSTEL MANAGEMENT SYSTEM — COMPLETE DATABASE SCHEMA
-- Database: HostelDB
-- Run this entire file in SSMS once per machine
-- ═══════════════════════════════════════════════════════

USE master;
GO

IF EXISTS (SELECT name FROM sys.databases WHERE name = 'HostelDB')
    DROP DATABASE HostelDB;
GO

CREATE DATABASE HostelDB;
GO

USE HostelDB;
GO

-- ─── USERS ───────────────────────────────────────────────
CREATE TABLE Users (
    userID      VARCHAR(20)  PRIMARY KEY,
    username    VARCHAR(50)  NOT NULL UNIQUE,
    password    VARCHAR(100) NOT NULL,
    role        VARCHAR(30)  NOT NULL,
    name        VARCHAR(100) NOT NULL,
    contactInfo VARCHAR(100)
);
GO

-- ─── STUDENTS ────────────────────────────────────────────
CREATE TABLE Students (
    studentID    VARCHAR(20)  PRIMARY KEY,
    userID       VARCHAR(20)  NOT NULL REFERENCES Users(userID),
    name         VARCHAR(100) NOT NULL,
    gender       VARCHAR(10)  NOT NULL,
    semester     INT          NOT NULL,
    academicYear VARCHAR(10)  NOT NULL,
    contactInfo  VARCHAR(100)
);
GO

-- ─── MAINTENANCE STAFF ───────────────────────────────────
CREATE TABLE MaintenanceStaff (
    staffID        VARCHAR(20)  PRIMARY KEY,
    userID         VARCHAR(20)  NOT NULL REFERENCES Users(userID),
    name           VARCHAR(100) NOT NULL,
    specialization VARCHAR(100),
    isAvailable    BIT          NOT NULL DEFAULT 1
);
GO

-- ─── ROOMS ───────────────────────────────────────────────
CREATE TABLE Rooms (
    roomID           VARCHAR(20)  PRIMARY KEY,
    roomNumber       VARCHAR(20)  NOT NULL UNIQUE,
    block            VARCHAR(10)  NOT NULL DEFAULT 'A',
    floor            VARCHAR(10)  NOT NULL DEFAULT '1',
    type             VARCHAR(20)  NOT NULL DEFAULT 'Double',
    capacity         INT          NOT NULL,
    currentOccupancy INT          NOT NULL DEFAULT 0,
    gender           VARCHAR(10)  NOT NULL,
    status           VARCHAR(20)  NOT NULL DEFAULT 'Available'
);
GO

-- ─── ROOM ALLOCATIONS ────────────────────────────────────
CREATE TABLE RoomAllocations (
    allocationID   VARCHAR(30)  PRIMARY KEY,
    studentID      VARCHAR(20)  NOT NULL REFERENCES Students(studentID),
    roomID         VARCHAR(20)  NOT NULL REFERENCES Rooms(roomID),
    allocationDate DATE         NOT NULL DEFAULT CAST(GETDATE() AS DATE),
    status         VARCHAR(20)  NOT NULL DEFAULT 'Active'
);
GO

-- ─── ROOM CHANGE REQUESTS ────────────────────────────────
CREATE TABLE RoomChangeRequests (
    requestID     VARCHAR(30)  PRIMARY KEY,
    studentID     VARCHAR(20)  NOT NULL REFERENCES Students(studentID),
    reason        VARCHAR(500) NOT NULL,
    status        VARCHAR(20)  NOT NULL DEFAULT 'Pending',
    requestDate   DATE         NOT NULL DEFAULT CAST(GETDATE() AS DATE),
    preferredRoom VARCHAR(20)  NULL
);
GO

-- ─── LEAVE REQUESTS ──────────────────────────────────────
CREATE TABLE LeaveRequests (
    leaveID         VARCHAR(30)  PRIMARY KEY,
    studentID       VARCHAR(20)  NOT NULL REFERENCES Students(studentID),
    startDate       DATE         NOT NULL,
    endDate         DATE         NOT NULL,
    reason          VARCHAR(500) NOT NULL,
    status          VARCHAR(20)  NOT NULL DEFAULT 'Pending',
    duration        INT          NOT NULL,
    managerDecision VARCHAR(200) NULL
);
GO

-- ─── COMPLAINTS ──────────────────────────────────────────
CREATE TABLE Complaints (
    complaintID     VARCHAR(50)   PRIMARY KEY,
    studentID       VARCHAR(20)   NOT NULL REFERENCES Students(studentID),
    type            VARCHAR(50)   NOT NULL,
    description     VARCHAR(1000) NOT NULL,
    urgency         VARCHAR(20)   NOT NULL,
    status          VARCHAR(30)   NOT NULL DEFAULT 'Submitted',
    timestamp       DATETIME      NOT NULL DEFAULT GETDATE(),
    assignedStaffID VARCHAR(20)   NULL REFERENCES MaintenanceStaff(staffID)
);
GO

-- ─── STATUS LOG ──────────────────────────────────────────
CREATE TABLE StatusLog (
    logID       VARCHAR(30)  PRIMARY KEY,
    complaintID VARCHAR(50)  NOT NULL REFERENCES Complaints(complaintID),
    status      VARCHAR(30)  NOT NULL,
    note        VARCHAR(500) NULL,
    timestamp   DATETIME     NOT NULL DEFAULT GETDATE()
);
GO

-- ─── PENALTIES ───────────────────────────────────────────
CREATE TABLE Penalties (
    penaltyID     VARCHAR(50)   PRIMARY KEY,
    studentID     VARCHAR(20)   NOT NULL REFERENCES Students(studentID),
    violationType VARCHAR(100)  NOT NULL,
    amount        DECIMAL(10,2) NOT NULL,
    description   VARCHAR(500)  NOT NULL,
    dateImposed   DATE          NOT NULL DEFAULT CAST(GETDATE() AS DATE),
    managerID     VARCHAR(20)   NOT NULL,
    isPaid        BIT           NOT NULL DEFAULT 0
);
GO

-- ─── MEAL ATTENDANCE ─────────────────────────────────────
CREATE TABLE MealAttendance (
    attendanceID VARCHAR(60)  PRIMARY KEY,
    studentID    VARCHAR(20)  NOT NULL REFERENCES Students(studentID),
    date         DATE         NOT NULL,
    mealType     VARCHAR(20)  NOT NULL,
    isPresent    BIT          NOT NULL DEFAULT 1,
    CONSTRAINT UQ_Attendance UNIQUE (studentID, date, mealType)
);
GO

-- ─── MESS BILLS ──────────────────────────────────────────
CREATE TABLE MessBills (
    billID            VARCHAR(50)   PRIMARY KEY,
    studentID         VARCHAR(20)   NOT NULL REFERENCES Students(studentID),
    billingMonth      VARCHAR(10)   NOT NULL,
    totalAmount       DECIMAL(10,2) NOT NULL,
    attendanceCharges DECIMAL(10,2) NOT NULL,
    leaveAdjustment   DECIMAL(10,2) NOT NULL DEFAULT 0,
    penaltyAmount     DECIMAL(10,2) NOT NULL DEFAULT 0,
    status            VARCHAR(10)   NOT NULL DEFAULT 'Unpaid',
    generatedDate     DATE          NOT NULL DEFAULT CAST(GETDATE() AS DATE)
);
GO

-- ─── FINANCIAL STATEMENTS ────────────────────────────────
CREATE TABLE FinancialStatements (
    statementID   VARCHAR(50)   PRIMARY KEY,
    studentID     VARCHAR(20)   NOT NULL REFERENCES Students(studentID),
    generatedDate DATE          NOT NULL DEFAULT CAST(GETDATE() AS DATE),
    totalAmount   DECIMAL(10,2) NOT NULL,
    period        VARCHAR(20)   NOT NULL
);
GO

-- ─── POLICY ──────────────────────────────────────────────
CREATE TABLE Policy (
    policyID        INT           PRIMARY KEY DEFAULT 1,
    maxLeaveDays    INT           NOT NULL DEFAULT 10,
    maxRoomChanges  INT           NOT NULL DEFAULT 2,
    mealCutoffTime  VARCHAR(10)   NOT NULL DEFAULT '09:00',
    perMealCharge   DECIMAL(10,2) NOT NULL DEFAULT 150.00,
    penaltyAmounts  VARCHAR(500)  NOT NULL DEFAULT 'RoomChange:500,Damage:2000,LateReturn:300',
    perMealFoodUnit DECIMAL(10,2) NOT NULL DEFAULT 0.5
);
GO

-- ═══════════════════════════════════════════════════════
-- DUMMY DATA
-- ═══════════════════════════════════════════════════════

INSERT INTO Users VALUES ('U001', 'student1',  'pass123', 'Student',          'Test Student',    '03001234567');
INSERT INTO Users VALUES ('U002', 'manager1',  'pass123', 'HostelManager',    'Hostel Manager',  '03001234568');
INSERT INTO Users VALUES ('U003', 'mess1',     'pass123', 'MessSupervisor',   'Mess Supervisor', '03001234569');
INSERT INTO Users VALUES ('U004', 'staff1',    'pass123', 'MaintenanceStaff', 'Ali Hassan',      '03001234570');
INSERT INTO Users VALUES ('U005', 'accounts1', 'pass123', 'Accounts',         'Accounts Dept',   '03001234571');
INSERT INTO Users VALUES ('U006', 'student2',  'pass123', 'Student',          'Hina Tariq',      '03001234572');
INSERT INTO Users VALUES ('U007', 'student3',  'pass123', 'Student',          'Usman Khan',      '03001234573');
INSERT INTO Users VALUES ('U008', 'student4',  'pass123', 'Student',          'Sana Waheed',     '03001234574');
INSERT INTO Users VALUES ('U009', 'student5',  'pass123', 'Student',          'Bilal Zafar',     '03001234575');
INSERT INTO Users VALUES ('U010', 'staff2',    'pass123', 'MaintenanceStaff', 'Bilal Ahmed',     '03001234580');
INSERT INTO Users VALUES ('U011', 'staff3',    'pass123', 'MaintenanceStaff', 'Usman Khan',      '03001234581');
INSERT INTO Users VALUES ('U012', 'staff4',    'pass123', 'MaintenanceStaff', 'Tariq Mehmood',   '03001234582');
GO

INSERT INTO Students VALUES ('S001', 'U001', 'Test Student', 'Male',   3, '2024-25', '03001234567');
INSERT INTO Students VALUES ('S002', 'U006', 'Hina Tariq',   'Female', 3, '2024-25', '03001234572');
INSERT INTO Students VALUES ('S003', 'U007', 'Usman Khan',   'Male',   3, '2024-25', '03001234573');
INSERT INTO Students VALUES ('S004', 'U008', 'Sana Waheed',  'Female', 3, '2024-25', '03001234574');
INSERT INTO Students VALUES ('S005', 'U009','Bilal Zafar',  'Male',   3, '2024-25', '03001234575');
GO

INSERT INTO MaintenanceStaff VALUES ('ST001', 'U004', 'Ali Hassan',    'Plumbing',   1);
INSERT INTO MaintenanceStaff VALUES ('ST002', 'U010', 'Bilal Ahmed',   'Electrical', 1);
INSERT INTO MaintenanceStaff VALUES ('ST003', 'U011', 'Usman Khan',    'Cleaning',   1);
INSERT INTO MaintenanceStaff VALUES ('ST004', 'U012', 'Tariq Mehmood', 'General',    1);
GO

INSERT INTO Rooms VALUES ('R001', '101', 'A', '1', 'Double', 2, 0, 'Male',   'Available');
INSERT INTO Rooms VALUES ('R002', '102', 'A', '1', 'Double', 2, 0, 'Male',   'Available');
INSERT INTO Rooms VALUES ('R003', '103', 'A', '1', 'Single', 1, 0, 'Male',   'Available');
INSERT INTO Rooms VALUES ('R004', '201', 'B', '2', 'Double', 2, 0, 'Female', 'Available');
INSERT INTO Rooms VALUES ('R005', '202', 'B', '2', 'Triple', 3, 0, 'Female', 'Available');
GO

INSERT INTO Policy VALUES (1, 10, 2, '09:00', 150.00, 'RoomChange:500,Damage:2000,LateReturn:300', 0.5);
GO

-- Sample attendance for billing tests
INSERT INTO MealAttendance VALUES ('ATT-D001', 'S001', '2026-05-01', 'Breakfast', 1);
INSERT INTO MealAttendance VALUES ('ATT-D002', 'S001', '2026-05-01', 'Lunch',     1);
INSERT INTO MealAttendance VALUES ('ATT-D003', 'S001', '2026-05-02', 'Breakfast', 1);
INSERT INTO MealAttendance VALUES ('ATT-D004', 'S002', '2026-05-01', 'Breakfast', 1);
INSERT INTO MealAttendance VALUES ('ATT-D005', 'S002', '2026-05-02', 'Lunch',     1);
GO