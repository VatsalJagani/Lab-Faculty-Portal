-- Faculty Portal schema for MySQL 8.0+ or MariaDB 10.6+.
-- Run it in an empty database, for example:
--   mysql -u root -p -e "CREATE DATABASE faculty_portal CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci"
--   mysql -u root -p faculty_portal < db/schema.sql
-- Table and column names are the same as in the first version, so its data still fits.

CREATE TABLE departments (
  DepID     INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  DepName   VARCHAR(100) NOT NULL,
  ShortName VARCHAR(10)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE employees (
  ID          INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  FirstName   VARCHAR(50) NOT NULL,
  MiddleName  VARCHAR(50),
  LastName    VARCHAR(50),
  BirthDate   DATE,
  JoinDate    DATE,
  LeaveDate   DATE,
  Working     INT,
  Gender      ENUM('M','F'),
  DepID       INT NOT NULL,
  Designation VARCHAR(50) NOT NULL,
  Category    VARCHAR(30) NOT NULL,
  Type        VARCHAR(30) NOT NULL,
  Signature   LONGBLOB,
  Salutation  VARCHAR(10) DEFAULT 'Prof.',
  KEY DepID (DepID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Password holds a PBKDF2 hash ("pbkdf2_sha256$iterations$salt$hash").
-- Hashes made by the first version (jasypt) still work and are upgraded at the next sign-in.
CREATE TABLE users (
  UserName VARCHAR(30) NOT NULL PRIMARY KEY,
  Password VARCHAR(255) NOT NULL,
  UserID   INT NOT NULL,
  UserType VARCHAR(15) NOT NULL,
  Initials VARCHAR(3) NOT NULL,
  KEY UserID (UserID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE leave_info (
  LID            INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  LeaveName      VARCHAR(20) NOT NULL,
  LeaveShortName VARCHAR(10) NOT NULL,
  Allowed        INT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE emp_leave_info (
  UserID  INT NOT NULL PRIMARY KEY,
  SLTaken FLOAT NOT NULL DEFAULT 0,
  CLTaken FLOAT NOT NULL DEFAULT 0,
  DLTaken FLOAT NOT NULL DEFAULT 0,
  PLTaken FLOAT NOT NULL DEFAULT 0,
  MLTaken FLOAT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE emp_leave_request (
  EmpLeaveID         INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  UserID             INT NOT NULL,
  LeaveType          INT NOT NULL,
  ApplyDate          DATE NOT NULL,
  StartDate          DATE NOT NULL,
  EndDate            DATE NOT NULL,
  ApproveDate        DATE,
  NoOfDays           FLOAT NOT NULL,
  Reason             VARCHAR(200) NOT NULL,
  AddressDuringLeave VARCHAR(200) NOT NULL,
  Remark             VARCHAR(200),
  HodRemark          VARCHAR(200),
  Status             VARCHAR(20) NOT NULL DEFAULT 'Pending',
  KEY UserStatus (UserID, Status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE load_arrangement (
  EmpLeaveID      INT NOT NULL,
  Date            DATE NOT NULL,
  Time            VARCHAR(10) NOT NULL,
  Semester        INT,
  DivBatch        VARCHAR(5),
  RoomNo          INT,
  SubjectName     VARCHAR(50),
  AssignedFaculty INT,
  Status          VARCHAR(20) NOT NULL DEFAULT 'Pending',
  ApproveDate     DATE,
  PRIMARY KEY (EmpLeaveID, Date, Time),
  KEY AssignedFaculty (AssignedFaculty)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE subjects_master (
  SubID        INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  SubName      VARCHAR(100) NOT NULL,
  SubCode      VARCHAR(10),
  SubShortName VARCHAR(15) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE semester_wise_subjects (
  Semester VARCHAR(10) NOT NULL,
  SubID    INT NOT NULL,
  Offered  INT,
  SemNo    INT,
  PRIMARY KEY (Semester, SubID),
  KEY SubID (SubID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE subject_preference_settings (
  DepID   INT NOT NULL PRIMARY KEY,
  SemType VARCHAR(5) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE subject_preferences (
  UserID INT NOT NULL,
  SubID  INT NOT NULL,
  PRIMARY KEY (UserID, SubID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE slot_preference (
  UserID INT NOT NULL PRIMARY KEY,
  Slot   VARCHAR(10) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Earlier terms, labelled like "2027-odd".
CREATE TABLE backup_emp_leave_info (
  Year    VARCHAR(10) NOT NULL,
  UserID  INT NOT NULL,
  SLTaken FLOAT NOT NULL,
  CLTaken FLOAT NOT NULL,
  DLTaken FLOAT NOT NULL,
  PLTaken FLOAT NOT NULL DEFAULT 0,
  MLTaken FLOAT DEFAULT 0,
  PRIMARY KEY (Year, UserID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE backup_emp_leave_request (
  Year               VARCHAR(10) NOT NULL,
  EmpLeaveID         INT NOT NULL,
  UserID             INT NOT NULL,
  LeaveType          INT NOT NULL,
  ApplyDate          DATE NOT NULL,
  StartDate          DATE NOT NULL,
  EndDate            DATE NOT NULL,
  ApproveDate        DATE,
  NoOfDays           FLOAT NOT NULL,
  Reason             VARCHAR(200) NOT NULL,
  AddressDuringLeave VARCHAR(200) NOT NULL,
  Remark             VARCHAR(200),
  HodRemark          VARCHAR(200),
  Status             VARCHAR(20) NOT NULL DEFAULT 'Pending',
  PRIMARY KEY (Year, EmpLeaveID),
  KEY UserYear (UserID, Year)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE backup_load_arrangement (
  Year            VARCHAR(10) NOT NULL,
  EmpLeaveID      INT NOT NULL,
  Date            DATE NOT NULL,
  Time            VARCHAR(10) NOT NULL,
  Semester        INT,
  DivBatch        VARCHAR(5),
  RoomNo          INT,
  SubjectName     VARCHAR(50),
  AssignedFaculty INT,
  Status          VARCHAR(20) NOT NULL DEFAULT 'Pending',
  ApproveDate     DATE,
  PRIMARY KEY (Year, EmpLeaveID, Date, Time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE backup_slot_preference (
  Year   VARCHAR(10) NOT NULL,
  UserID INT NOT NULL,
  Slot   VARCHAR(10) NOT NULL,
  PRIMARY KEY (Year, UserID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE backup_subject_preferences (
  Year   VARCHAR(10) NOT NULL,
  UserID INT NOT NULL,
  SubID  INT NOT NULL,
  PRIMARY KEY (Year, UserID, SubID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
