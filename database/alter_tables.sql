-- =====================================================================
-- Academic ERP - Modify Student Details
-- 2 of 3: alter_tables.sql   (unique keys, foreign keys, check constraints)
-- Run after create_tables.sql
-- =====================================================================

USE academic_erp;

-- ---------- Unique keys ----------
ALTER TABLE departments    ADD CONSTRAINT uk_departments_name          UNIQUE (name);
ALTER TABLE employees      ADD CONSTRAINT uk_employees_email           UNIQUE (email);
ALTER TABLE domains        ADD CONSTRAINT uk_domains_program_batch     UNIQUE (program, batch);
ALTER TABLE specialisation ADD CONSTRAINT uk_specialisation_code       UNIQUE (code);
ALTER TABLE students       ADD CONSTRAINT uk_students_roll_number      UNIQUE (roll_number);
ALTER TABLE students       ADD CONSTRAINT uk_students_email            UNIQUE (email);

-- ---------- Foreign keys ----------
ALTER TABLE employees
    ADD CONSTRAINT fk_employees_department
        FOREIGN KEY (department) REFERENCES departments (department_id)
        ON UPDATE CASCADE ON DELETE SET NULL;

ALTER TABLE placement
    ADD CONSTRAINT fk_placement_organisation
        FOREIGN KEY (organisation) REFERENCES organisations (id)
        ON UPDATE CASCADE ON DELETE RESTRICT;

-- FK1: a student must belong to a domain; a domain with students cannot be deleted
ALTER TABLE students
    ADD CONSTRAINT fk_students_domain
        FOREIGN KEY (domain) REFERENCES domains (domain_id)
        ON UPDATE CASCADE ON DELETE RESTRICT;

-- FK2: deleting a specialisation leaves the student without one
ALTER TABLE students
    ADD CONSTRAINT fk_students_specialisation
        FOREIGN KEY (specialisation) REFERENCES specialisation (specialisation_id)
        ON UPDATE CASCADE ON DELETE SET NULL;

-- FK3: deleting a placement leaves the student unplaced
ALTER TABLE students
    ADD CONSTRAINT fk_students_placement
        FOREIGN KEY (placement_id) REFERENCES placement (id)
        ON UPDATE CASCADE ON DELETE SET NULL;

-- ---------- Check constraints (MySQL 8.0.16+) ----------
ALTER TABLE students
    ADD CONSTRAINT chk_students_cgpa            CHECK (cgpa IS NULL OR cgpa BETWEEN 0 AND 4),
    ADD CONSTRAINT chk_students_total_credits   CHECK (total_credits IS NULL OR total_credits >= 0),
    ADD CONSTRAINT chk_students_graduation_year CHECK (graduation_year IS NULL OR graduation_year BETWEEN 2000 AND 2100);

ALTER TABLE domains
    ADD CONSTRAINT chk_domains_capacity CHECK (capacity > 0);

ALTER TABLE placement
    ADD CONSTRAINT chk_placement_intake        CHECK (intake IS NULL OR intake > 0),
    ADD CONSTRAINT chk_placement_minimum_grade CHECK (minimum_grade IS NULL OR minimum_grade BETWEEN 0 AND 4);

ALTER TABLE specialisation
    ADD CONSTRAINT chk_specialisation_credits CHECK (credits_required IS NULL OR credits_required >= 0);

-- ---------- Indexes for search ----------
CREATE INDEX idx_students_name ON students (first_name, last_name);
