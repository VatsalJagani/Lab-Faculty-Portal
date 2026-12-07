-- Sample data with made-up people, for trying the portal and for the tests.
-- Every sample account's password is: demo-portal-2027
-- Load it after db/schema.sql:  mysql -u root -p faculty_portal < db/sample-data.sql

INSERT INTO departments (DepID, DepName, ShortName) VALUES
(1, 'Computer Engineering', 'CE'),
(2, 'Information Technology', 'IT');

INSERT INTO leave_info (LID, LeaveName, LeaveShortName, Allowed) VALUES
(1, 'Casual Leave', 'CL', 12),
(2, 'Sick Leave', 'SL', 10),
(3, 'Duty Leave', 'DL', NULL),
(4, 'Privilege Leave', 'PL', 30),
(5, 'Maternity Leave', 'ML', 90);

INSERT INTO employees (ID, Salutation, FirstName, MiddleName, LastName, BirthDate, JoinDate, Working, Gender, DepID, Designation, Category, Type) VALUES
(1, 'Prof.', 'Meera', 'K', 'Iyer', '1978-04-12', '2006-07-01', 1, 'F', 1, 'Professor', 'GIA', 'Permanent'),
(2, 'Prof.', 'Arjun', 'S', 'Rao', '1982-09-30', '2010-06-15', 1, 'M', 1, 'Associate Professor', 'GIA', 'Permanent'),
(3, 'Dr.', 'Kavya', 'N', 'Shah', '1988-01-22', '2015-07-01', 1, 'F', 1, 'Assistant Professor', 'SFI', 'Permanent'),
(4, 'Prof.', 'Rohan', 'P', 'Mehta', '1990-11-05', '2018-01-10', 1, 'M', 1, 'Assistant Professor', 'SFI', 'Permanent'),
(5, 'Ms.', 'Nisha', 'D', 'Patel', '1992-03-17', '2019-08-01', 1, 'F', 1, 'Non-Technical Staff', 'GIA', 'Permanent'),
(6, 'Prof.', 'Dev', 'A', 'Joshi', '1975-06-08', '2004-07-01', 1, 'M', 2, 'Professor', 'GIA', 'Permanent'),
(7, 'Prof.', 'Ira', 'B', 'Nair', '1991-12-19', '2020-07-01', 1, 'F', 2, 'Assistant Professor', 'SFI', 'Permanent');

INSERT INTO users (UserName, Password, UserID, UserType, Initials) VALUES
('cemki', 'pbkdf2_sha256$600000$nKCzvncGeTU7TbxWJuj8uQ$U3Mcbst9rrXukvwGhlJOyIdycnFHg4j1qYWv8Td/W+g', 1, 'admin', 'MKI'),
('ceasr', 'pbkdf2_sha256$600000$nKCzvncGeTU7TbxWJuj8uQ$U3Mcbst9rrXukvwGhlJOyIdycnFHg4j1qYWv8Td/W+g', 2, 'admin_sp', 'ASR'),
('cekns', 'pbkdf2_sha256$600000$nKCzvncGeTU7TbxWJuj8uQ$U3Mcbst9rrXukvwGhlJOyIdycnFHg4j1qYWv8Td/W+g', 3, 'normal', 'KNS'),
('cerpm', 'pbkdf2_sha256$600000$nKCzvncGeTU7TbxWJuj8uQ$U3Mcbst9rrXukvwGhlJOyIdycnFHg4j1qYWv8Td/W+g', 4, 'normal', 'RPM'),
('cendp', 'pbkdf2_sha256$600000$nKCzvncGeTU7TbxWJuj8uQ$U3Mcbst9rrXukvwGhlJOyIdycnFHg4j1qYWv8Td/W+g', 5, 'nontech', 'NDP'),
('itdaj', 'pbkdf2_sha256$600000$nKCzvncGeTU7TbxWJuj8uQ$U3Mcbst9rrXukvwGhlJOyIdycnFHg4j1qYWv8Td/W+g', 6, 'admin', 'DAJ'),
('itibn', 'pbkdf2_sha256$600000$nKCzvncGeTU7TbxWJuj8uQ$U3Mcbst9rrXukvwGhlJOyIdycnFHg4j1qYWv8Td/W+g', 7, 'normal', 'IBN');

INSERT INTO emp_leave_info (UserID, SLTaken, CLTaken, DLTaken, PLTaken, MLTaken) VALUES
(1, 0, 2, 1, 0, 0), (2, 1, 3, 0, 0, 0), (3, 0, 1, 2, 0, 0), (4, 2, 4, 0, 0, 0),
(5, 0, 1, 0, 5, 0), (6, 0, 0, 0, 0, 0), (7, 0, 0, 0, 0, 0);

INSERT INTO subject_preference_settings (DepID, SemType) VALUES (1, 'odd'), (2, 'null');

INSERT INTO subjects_master (SubID, SubName, SubCode, SubShortName) VALUES
(1, 'Elements of Linux OS & C Programming I', 'CT 116', 'ELCP'),
(2, 'C Programming II', 'CT 215', 'CP II'),
(3, 'Electronic Workshop', 'CT 216', 'EW'),
(4, 'Data Structures & Algorithms', 'CE 310', 'DSA'),
(5, 'Object Oriented Programming with Java', 'CE 311', 'OOPJ'),
(6, 'Digital & Analog Communication Systems', 'CE 312', 'DACS'),
(7, 'Design of Digital Circuits', 'CE 308', 'DDC'),
(8, 'Design and Analysis of Algorithms', 'CE 414', 'DAA'),
(9, 'Computer System Architecture', 'CE 417', 'CSA'),
(10, 'Computer Peripherals', 'CE 409', 'CPI'),
(11, 'Discrete Mathematics', 'CE 415', 'DM'),
(12, 'Java Technologies', 'CE 410', 'JT'),
(13, 'Visual Technologies', 'CE 411', 'VT'),
(14, 'Web Development in .Net', 'CE 509', 'WDDN'),
(15, 'Software Engineering', 'CE 510', 'SE'),
(16, 'Database Systems', 'CE 508', 'DBS'),
(17, 'Operating Systems', 'CE 513', 'OS'),
(18, 'Microprocessor Fundamentals & Prog.', 'CE 502', 'MFP'),
(19, 'Theory of Automata & Formal Languages', 'CT 614', 'TAFL'),
(20, 'Service Oriented Architecture', 'CE 617', 'SOA'),
(21, 'Object Oriented Software Engineering', 'CE 620', 'OOSE'),
(22, 'Computer Networks', 'CE 611', 'CN'),
(23, 'System Design Practice', 'CE 621', 'SDP'),
(24, 'Advanced Computer Architecture', 'CE 610', 'ACA'),
(25, 'Network & Information Security', 'CE 618', 'NIS'),
(26, 'Artificial Intelligence', 'CE 701', 'AI'),
(27, 'Language Processor', 'CE 703', 'LP'),
(28, 'Embedded Systems', 'CE 710', 'ES'),
(29, 'Computer Graphics', 'CE 702', 'CG'),
(30, 'Advanced Computer Networks', 'CE 713', 'ACN'),
(31, 'Distributed Operating Systems', 'CE 716', 'DOS'),
(32, 'Image Processing', 'CE 714', 'IP'),
(33, 'Knowledge Discovery', 'CE 715', 'KD'),
(34, 'Mobile Application Development', 'CE 717', 'MAD'),
(35, 'Advanced Compiler Techniques', 'MT 117', 'ACT'),
(36, 'Advanced Computer Networks', 'MT 114', 'ACN (M.Tech.)'),
(37, 'Object Oriented Analysis & Design', 'MT 112', 'OOAD'),
(38, 'Digital Image Processing', 'MT 119', 'DIP'),
(39, 'Advanced Software Engineering', 'MT 115', 'ASE'),
(40, 'OS Design and Implementation', 'MT 118', 'OSDI'),
(41, 'Mobile Communication & Computing', 'MT 217', 'MCC'),
(42, 'Distributed Computing', 'MT 218', 'DC'),
(43, 'Design & Analysis of Algorithms (M.Tech.)', 'MT 215', 'DAA (M.Tech.)'),
(44, 'Data Warehousing & Data Mining', 'MT 214', 'DWDM'),
(45, 'Soft Computing', 'MT 211', 'SC'),
(46, 'Machine Learning', 'CE 514', 'ML'),
(47, 'Generative AI and Large Language Models', 'CE 718', 'GenAI'),
(48, 'Cloud Computing and DevOps', 'CE 719', 'CCD'),
(49, 'Agentic AI Systems', 'MT 120', 'AAS');

INSERT INTO semester_wise_subjects (Semester, SubID, Offered, SemNo) VALUES
('B.Tech. 1', 1, 1, 1),
('B.Tech. 2', 2, 1, 2),
('B.Tech. 2', 3, 1, 2),
('B.Tech. 3', 4, 1, 3),
('B.Tech. 3', 5, 1, 3),
('B.Tech. 3', 6, 1, 3),
('B.Tech. 3', 7, 1, 3),
('B.Tech. 4', 8, 1, 4),
('B.Tech. 4', 9, 1, 4),
('B.Tech. 4', 10, 1, 4),
('B.Tech. 4', 11, 1, 4),
('B.Tech. 4', 12, 1, 4),
('B.Tech. 4', 13, 0, 4),
('B.Tech. 5', 14, 1, 5),
('B.Tech. 5', 15, 1, 5),
('B.Tech. 5', 16, 1, 5),
('B.Tech. 5', 17, 1, 5),
('B.Tech. 5', 18, 1, 5),
('B.Tech. 6', 19, 1, 6),
('B.Tech. 6', 20, 1, 6),
('B.Tech. 6', 21, 1, 6),
('B.Tech. 6', 22, 1, 6),
('B.Tech. 6', 23, 0, 6),
('B.Tech. 6', 24, 1, 6),
('B.Tech. 6', 25, 1, 6),
('B.Tech. 7', 26, 1, 7),
('B.Tech. 7', 27, 1, 7),
('B.Tech. 7', 28, 0, 7),
('B.Tech. 7', 29, 0, 7),
('B.Tech. 7', 30, 1, 7),
('B.Tech. 7', 31, 0, 7),
('B.Tech. 7', 32, 1, 7),
('B.Tech. 7', 33, 1, 7),
('B.Tech. 7', 34, 1, 7),
('M.Tech. 1', 35, 1, 9),
('M.Tech. 1', 36, 1, 9),
('M.Tech. 1', 37, 1, 9),
('M.Tech. 1', 38, 1, 9),
('M.Tech. 1', 39, 0, 9),
('M.Tech. 1', 40, 1, 9),
('M.Tech. 2', 41, 1, 10),
('M.Tech. 2', 42, 1, 10),
('M.Tech. 2', 43, 1, 10),
('M.Tech. 2', 44, 1, 10),
('M.Tech. 2', 45, 1, 10),
('B.Tech. 5', 46, 1, 5),
('B.Tech. 7', 47, 1, 7),
('B.Tech. 7', 48, 1, 7),
('M.Tech. 1', 49, 1, 9);

INSERT INTO subject_preferences (UserID, SubID) VALUES (3, 26), (3, 46), (3, 47), (4, 16), (4, 17), (4, 22);
INSERT INTO slot_preference (UserID, Slot) VALUES (3, 'Morning'), (4, 'Any');
