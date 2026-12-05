-- Day 18: Relational Database Concepts
-- Exercise 1: Convert a flat college registration sheet into 3NF.
-- Database: MySQL 8.x

CREATE DATABASE IF NOT EXISTS college_registration_lab;
USE college_registration_lab;

DROP TABLE IF EXISTS registration;
DROP TABLE IF EXISTS course_offering;
DROP TABLE IF EXISTS course;
DROP TABLE IF EXISTS faculty;
DROP TABLE IF EXISTS student;

CREATE TABLE student (
    student_id INT PRIMARY KEY,
    student_name VARCHAR(100) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE
);

CREATE TABLE faculty (
    faculty_id INT PRIMARY KEY,
    faculty_name VARCHAR(100) NOT NULL,
    department VARCHAR(80) NOT NULL
);

CREATE TABLE course (
    course_id INT PRIMARY KEY,
    course_name VARCHAR(120) NOT NULL,
    credits TINYINT NOT NULL,
    CONSTRAINT chk_course_credits CHECK (credits BETWEEN 1 AND 6)
);

-- A course can be offered by different faculty members in different terms.
-- The fee belongs to an offering, not to a student registration.
CREATE TABLE course_offering (
    offering_id INT PRIMARY KEY,
    course_id INT NOT NULL,
    faculty_id INT NOT NULL,
    academic_term VARCHAR(20) NOT NULL,
    course_fee DECIMAL(10, 2) NOT NULL,
    CONSTRAINT fk_offering_course
        FOREIGN KEY (course_id) REFERENCES course(course_id),
    CONSTRAINT fk_offering_faculty
        FOREIGN KEY (faculty_id) REFERENCES faculty(faculty_id),
    CONSTRAINT uq_course_faculty_term
        UNIQUE (course_id, faculty_id, academic_term),
    CONSTRAINT chk_course_fee CHECK (course_fee >= 0)
);

CREATE TABLE registration (
    registration_id INT PRIMARY KEY,
    student_id INT NOT NULL,
    offering_id INT NOT NULL,
    registered_on DATE NOT NULL,
    payment_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    CONSTRAINT fk_registration_student
        FOREIGN KEY (student_id) REFERENCES student(student_id),
    CONSTRAINT fk_registration_offering
        FOREIGN KEY (offering_id) REFERENCES course_offering(offering_id),
    CONSTRAINT uq_student_offering UNIQUE (student_id, offering_id),
    CONSTRAINT chk_payment_status
        CHECK (payment_status IN ('PENDING', 'PAID', 'WAIVED'))
);

INSERT INTO student (student_id, student_name, email) VALUES
    (101, 'Anu', 'anu@example.com'),
    (102, 'Bala', 'bala@example.com'),
    (103, 'Charan', 'charan@example.com');

INSERT INTO faculty (faculty_id, faculty_name, department) VALUES
    (1, 'Dr. Meena', 'Computer Science'),
    (2, 'Mr. Kumar', 'Information Technology');

INSERT INTO course (course_id, course_name, credits) VALUES
    (201, 'Java Programming', 4),
    (202, 'Database Systems', 3);

INSERT INTO course_offering
    (offering_id, course_id, faculty_id, academic_term, course_fee)
VALUES
    (301, 201, 1, '2026 Odd', 4500.00),
    (302, 202, 2, '2026 Odd', 4000.00);

INSERT INTO registration
    (registration_id, student_id, offering_id, registered_on, payment_status)
VALUES
    (401, 101, 301, '2026-12-01', 'PAID'),
    (402, 101, 302, '2026-12-01', 'PENDING'),
    (403, 102, 301, '2026-12-02', 'PAID'),
    (404, 103, 302, '2026-12-02', 'PAID');

-- View registrations without storing repeated student, course or faculty details.
SELECT
    r.registration_id,
    s.student_name,
    c.course_name,
    f.faculty_name,
    co.academic_term,
    co.course_fee,
    r.payment_status
FROM registration AS r
JOIN student AS s ON s.student_id = r.student_id
JOIN course_offering AS co ON co.offering_id = r.offering_id
JOIN course AS c ON c.course_id = co.course_id
JOIN faculty AS f ON f.faculty_id = co.faculty_id
ORDER BY r.registration_id;

-- Total registrations and collected fees by course.
SELECT
    c.course_name,
    COUNT(r.registration_id) AS registration_count,
    SUM(CASE WHEN r.payment_status = 'PAID' THEN co.course_fee ELSE 0 END)
        AS collected_fee
FROM course AS c
JOIN course_offering AS co ON co.course_id = c.course_id
LEFT JOIN registration AS r ON r.offering_id = co.offering_id
GROUP BY c.course_id, c.course_name
ORDER BY c.course_name;
