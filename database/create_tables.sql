-- =====================================================================
-- Academic ERP - Modify Student Details
-- 1 of 3: create_tables.sql   (tables, primary keys, column types)
-- Run order: create_tables.sql -> alter_tables.sql -> insert_data.sql
-- Foreign keys, unique keys and checks are added in alter_tables.sql.
-- =====================================================================

CREATE DATABASE IF NOT EXISTS academic_erp
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE academic_erp;

-- Re-runnable: drop in any order while FK checks are off
SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS students;
DROP TABLE IF EXISTS placement;
DROP TABLE IF EXISTS organisations;
DROP TABLE IF EXISTS specialisation;
DROP TABLE IF EXISTS domains;
DROP TABLE IF EXISTS employees;
DROP TABLE IF EXISTS departments;
SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE departments (
    department_id INT          NOT NULL AUTO_INCREMENT,
    name          VARCHAR(100) NOT NULL,
    capacity      INT          NULL,
    CONSTRAINT pk_departments PRIMARY KEY (department_id)
) ENGINE = InnoDB;

CREATE TABLE employees (
    employee_id     INT          NOT NULL AUTO_INCREMENT,
    first_name      VARCHAR(50)  NOT NULL,
    last_name       VARCHAR(50)  NULL,
    email           VARCHAR(120) NOT NULL,
    title           VARCHAR(50)  NULL,
    photograph_path VARCHAR(255) NULL,
    department      INT          NULL,
    CONSTRAINT pk_employees PRIMARY KEY (employee_id)
) ENGINE = InnoDB;

CREATE TABLE domains (
    domain_id     INT          NOT NULL AUTO_INCREMENT,
    program       VARCHAR(100) NOT NULL,
    batch         VARCHAR(20)  NOT NULL,
    capacity      INT          NOT NULL,
    qualification VARCHAR(255) NULL,
    CONSTRAINT pk_domains PRIMARY KEY (domain_id)
) ENGINE = InnoDB;

CREATE TABLE specialisation (
    specialisation_id INT          NOT NULL AUTO_INCREMENT,
    code              VARCHAR(20)  NOT NULL,
    name              VARCHAR(100) NOT NULL,
    description       VARCHAR(255) NULL,
    year              INT          NULL,
    credits_required  INT          NULL,
    CONSTRAINT pk_specialisation PRIMARY KEY (specialisation_id)
) ENGINE = InnoDB;

CREATE TABLE organisations (
    id      INT          NOT NULL AUTO_INCREMENT,
    name    VARCHAR(100) NOT NULL,
    address VARCHAR(255) NULL,
    CONSTRAINT pk_organisations PRIMARY KEY (id)
) ENGINE = InnoDB;

CREATE TABLE placement (
    id            INT           NOT NULL AUTO_INCREMENT,
    organisation  INT           NOT NULL,
    profile       VARCHAR(100)  NOT NULL,
    description   VARCHAR(255)  NULL,
    intake        INT           NULL,
    minimum_grade DECIMAL(4, 2) NULL,
    CONSTRAINT pk_placement PRIMARY KEY (id)
) ENGINE = InnoDB;

CREATE TABLE students (
    student_id      INT           NOT NULL AUTO_INCREMENT,
    roll_number     VARCHAR(20)   NOT NULL,
    first_name      VARCHAR(50)   NOT NULL,
    last_name       VARCHAR(50)   NULL,
    email           VARCHAR(120)  NOT NULL,
    photograph_path VARCHAR(255)  NULL,      -- file path of the photo, not a BLOB
    cgpa            DECIMAL(4, 2) NULL,
    total_credits   INT           NULL,
    graduation_year INT           NULL,
    domain          INT           NOT NULL,  -- FK1 -> domains
    specialisation  INT           NULL,      -- FK2 -> specialisation
    placement_id    INT           NULL,      -- FK3 -> placement
    CONSTRAINT pk_students PRIMARY KEY (student_id)
) ENGINE = InnoDB;
