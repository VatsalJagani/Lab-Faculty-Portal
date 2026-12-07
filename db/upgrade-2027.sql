-- Brings a database from the first version up to date. Safe to run more than once.
-- Back up first:  mysqldump -u root -p faculty_portal > faculty_portal-before-2027.sql
-- Then:           mysql -u root -p faculty_portal < db/upgrade-2027.sql
--
-- What it does:
--  * InnoDB for every table (transactions and row locks; some tables were MyISAM).
--  * utf8mb4 everywhere, so names in any script are stored correctly.
--  * Longer columns for names, reasons and the new password hashes.
--  * Removes the '0000-00-00' defaults, which MySQL 8 rejects in strict mode.
--  * Indexes for the lists the portal shows.
-- Existing passwords keep working and are re-hashed the next time each person signs in.

SET SESSION sql_mode = REPLACE(REPLACE(@@SESSION.sql_mode, 'NO_ZERO_DATE', ''), 'NO_ZERO_IN_DATE', '');

ALTER TABLE departments ENGINE=InnoDB, CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE departments MODIFY DepName VARCHAR(100) NOT NULL, MODIFY ShortName VARCHAR(10);

ALTER TABLE employees ENGINE=InnoDB, CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE employees MODIFY FirstName VARCHAR(50) NOT NULL, MODIFY MiddleName VARCHAR(50), MODIFY LastName VARCHAR(50);

ALTER TABLE users ENGINE=InnoDB, CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE users MODIFY UserName VARCHAR(30) NOT NULL, MODIFY Password VARCHAR(255) NOT NULL;

ALTER TABLE leave_info ENGINE=InnoDB, CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE emp_leave_info ENGINE=InnoDB, CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

ALTER TABLE emp_leave_request ENGINE=InnoDB, CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE emp_leave_request MODIFY Reason VARCHAR(200) NOT NULL, MODIFY AddressDuringLeave VARCHAR(200) NOT NULL,
  MODIFY Remark VARCHAR(200), MODIFY HodRemark VARCHAR(200);
UPDATE emp_leave_request SET Status = CONCAT(UPPER(LEFT(Status, 1)), LOWER(SUBSTRING(Status, 2)));

ALTER TABLE load_arrangement ENGINE=InnoDB, CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE load_arrangement MODIFY Date DATE NOT NULL;
UPDATE load_arrangement SET Status = CONCAT(UPPER(LEFT(Status, 1)), LOWER(SUBSTRING(Status, 2)));

ALTER TABLE subjects_master ENGINE=InnoDB, CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE subjects_master MODIFY SubName VARCHAR(100) NOT NULL;
ALTER TABLE semester_wise_subjects ENGINE=InnoDB, CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE subject_preference_settings ENGINE=InnoDB, CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE subject_preferences ENGINE=InnoDB, CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE slot_preference ENGINE=InnoDB, CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

ALTER TABLE backup_emp_leave_info ENGINE=InnoDB, CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE backup_emp_leave_request ENGINE=InnoDB, CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE backup_emp_leave_request MODIFY Reason VARCHAR(200) NOT NULL, MODIFY AddressDuringLeave VARCHAR(200) NOT NULL,
  MODIFY Remark VARCHAR(200), MODIFY HodRemark VARCHAR(200);
ALTER TABLE backup_load_arrangement ENGINE=InnoDB, CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE backup_load_arrangement MODIFY Date DATE NOT NULL;
ALTER TABLE backup_slot_preference ENGINE=InnoDB, CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE backup_subject_preferences ENGINE=InnoDB, CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- New indexes, added only if missing.
SET @s = IF((SELECT COUNT(*) FROM information_schema.statistics WHERE table_schema = DATABASE()
  AND table_name = 'emp_leave_request' AND index_name = 'UserStatus') = 0,
  'CREATE INDEX UserStatus ON emp_leave_request (UserID, Status)', 'DO 0');
PREPARE q FROM @s; EXECUTE q; DEALLOCATE PREPARE q;
SET @s = IF((SELECT COUNT(*) FROM information_schema.statistics WHERE table_schema = DATABASE()
  AND table_name = 'load_arrangement' AND index_name = 'AssignedFaculty') = 0,
  'CREATE INDEX AssignedFaculty ON load_arrangement (AssignedFaculty)', 'DO 0');
PREPARE q FROM @s; EXECUTE q; DEALLOCATE PREPARE q;
SET @s = IF((SELECT COUNT(*) FROM information_schema.statistics WHERE table_schema = DATABASE()
  AND table_name = 'backup_emp_leave_request' AND index_name = 'UserYear') = 0,
  'CREATE INDEX UserYear ON backup_emp_leave_request (UserID, Year)', 'DO 0');
PREPARE q FROM @s; EXECUTE q; DEALLOCATE PREPARE q;

-- Everyone needs a balance row; people added by the first version had none until the yearly reset.
INSERT IGNORE INTO emp_leave_info (UserID, SLTaken, CLTaken, DLTaken, PLTaken, MLTaken)
  SELECT UserID, 0, 0, 0, 0, 0 FROM users;
-- The first version marked "no maternity leave" as -1.
UPDATE emp_leave_info SET MLTaken = 0 WHERE MLTaken IS NULL OR MLTaken < 0;
