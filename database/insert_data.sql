-- =====================================================================
-- Academic ERP - Modify Student Details
-- 3 of 3: insert_data.sql   (sample data)
-- Run after alter_tables.sql
--
-- >>> CHANGE THESE TWO EMAILS to the Google accounts you will log in with <<<
--   @admin_email   -> gets the ADMIN role (employee in the Admin department)
--   @student_email -> gets the USER role (student MT2026073)
-- =====================================================================

USE academic_erp;

SET @admin_email   = 'pratheeksh.729@gmail.com';
SET @student_email = 'alphadark29@gmail.com';

-- ---------- Departments ----------
INSERT INTO departments (department_id, name, capacity) VALUES
    (1, 'Admin',          10),
    (2, 'Academics',      80),
    (3, 'Accounts',       15),
    (4, 'Placement Cell', 8);

-- ---------- Employees ----------
-- Only employees of the 'Admin' department get the ADMIN role.
-- The faculty member below can sign in but is refused (not an admin, not a student).
INSERT INTO employees (employee_id, first_name, last_name, email, title, photograph_path, department) VALUES
    (1, 'ERP',    'Administrator', @admin_email,              'Academic Office Admin', NULL, 1),
    (2, 'Ananya', 'Rao',           'ananya.rao@iiitb.ac.in',  'Assistant Professor',   NULL, 2);

-- ---------- Domains (drop-down values) ----------
-- 'M.Tech AI 2026' has capacity 2 and is already full -> used to demo the "domain is full" error.
INSERT INTO domains (domain_id, program, batch, capacity, qualification) VALUES
    (1, 'M.Tech CSE',          '2026', 60,  'B.Tech / B.E. in CS or related'),
    (2, 'M.Tech ECE',          '2026', 30,  'B.Tech / B.E. in ECE or related'),
    (3, 'M.Tech AI',           '2026', 2,   'B.Tech / B.E. with mathematics'),
    (4, 'Integrated M.Tech',   '2022', 120, 'Class XII with mathematics'),
    (5, 'M.Sc Digital Society','2026', 20,  'Any bachelor''s degree');

-- ---------- Specialisation ----------
INSERT INTO specialisation (specialisation_id, code, name, description, year, credits_required) VALUES
    (1, 'AIML', 'Artificial Intelligence and Machine Learning', 'ML, deep learning, NLP',             2026, 16),
    (2, 'DS',   'Data Science',                                 'Statistics, data engineering',       2026, 16),
    (3, 'TS',   'Theory and Systems',                           'Algorithms, OS, distributed systems', 2026, 16),
    (4, 'NC',   'Networking and Communication',                 'Networks, wireless, security',        2026, 16),
    (5, 'VLSI', 'VLSI Systems',                                 'Digital and analog VLSI design',      2026, 16);

-- ---------- Organisations ----------
INSERT INTO organisations (id, name, address) VALUES
    (1, 'Google',    'Bagmane Tech Park, Bengaluru'),
    (2, 'Microsoft', 'Prestige Ferns Galaxy, Bengaluru'),
    (3, 'Flipkart',  'Embassy Tech Village, Bengaluru'),
    (4, 'Infosys',   'Electronic City, Bengaluru');

-- ---------- Placement ----------
-- Google SWE: intake 1 and already filled -> demo "no vacancy".
-- Minimum grades demo the "CGPA below minimum grade" error.
INSERT INTO placement (id, organisation, profile, description, intake, minimum_grade) VALUES
    (1, 1, 'Software Engineer',      'Full-time SWE, Bengaluru',     1,  3.50),
    (2, 2, 'Software Development Engineer', 'SDE-1, Hyderabad / Bengaluru', 3, 3.20),
    (3, 3, 'SDE',                    'SDE-1, Bengaluru',             5,  3.00),
    (4, 4, 'Systems Engineer',       'Mass recruitment',             50, 2.50);

-- ---------- Students ----------
INSERT INTO students (student_id, roll_number, first_name, last_name, email, photograph_path,
                      cgpa, total_credits, graduation_year, domain, specialisation, placement_id) VALUES
    (1, 'MT2026073', 'Pratheeksh', 'B',       @student_email,               NULL, 3.45, 24, 2028, 1, 1,    NULL),
    (2, 'MT2026001', 'Aarav',      'Sharma',  'aarav.sharma@iiitb.ac.in',   NULL, 3.80, 24, 2028, 1, 2,    NULL),
    (3, 'MT2026002', 'Diya',       'Patel',   'diya.patel@iiitb.ac.in',     NULL, 3.10, 20, 2028, 1, 3,    NULL),
    (4, 'MT2026101', 'Rohan',      'Iyer',    'rohan.iyer@iiitb.ac.in',     NULL, 3.65, 24, 2028, 3, 1,    NULL),
    (5, 'MT2026102', 'Sneha',      'Reddy',   'sneha.reddy@iiitb.ac.in',    NULL, 3.92, 24, 2028, 3, 1,    NULL),
    (6, 'MT2026201', 'Kabir',      'Singh',   'kabir.singh@iiitb.ac.in',    NULL, 2.95, 22, 2028, 2, 5,    NULL),
    (7, 'IMT2022045','Meera',      'Nair',    'meera.nair@iiitb.ac.in',     NULL, 3.72, 180, 2027, 4, 2,   1),
    (8, 'IMT2022046','Arjun',      'Menon',   'arjun.menon@iiitb.ac.in',    NULL, 3.30, 176, 2027, 4, 3,   3);

-- Keep AUTO_INCREMENT after the explicit ids
ALTER TABLE departments    AUTO_INCREMENT = 5;
ALTER TABLE employees      AUTO_INCREMENT = 3;
ALTER TABLE domains        AUTO_INCREMENT = 6;
ALTER TABLE specialisation AUTO_INCREMENT = 6;
ALTER TABLE organisations  AUTO_INCREMENT = 5;
ALTER TABLE placement      AUTO_INCREMENT = 5;
ALTER TABLE students       AUTO_INCREMENT = 9;
