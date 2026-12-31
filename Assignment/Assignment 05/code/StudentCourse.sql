CREATE DATABASE IF NOT EXISTS student_course_db;

USE student_course_db;


-- Start with fresh tables
DROP TABLE IF EXISTS enrollments;
DROP TABLE IF EXISTS courses;
DROP TABLE IF EXISTS students;


-- Student details are stored separately from course details
CREATE TABLE students (
    student_id INT PRIMARY KEY,
    student_name VARCHAR(100) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    department VARCHAR(80) NOT NULL,
    admission_year YEAR NOT NULL
);


CREATE TABLE courses (
    course_id INT PRIMARY KEY,
    course_name VARCHAR(100) NOT NULL,
    course_code VARCHAR(15) NOT NULL UNIQUE,
    credits TINYINT NOT NULL,

    CHECK (credits BETWEEN 1 AND 6)
);


-- One student can join many courses.
-- One course can have many students.
CREATE TABLE enrollments (
    enrollment_id INT PRIMARY KEY,
    student_id INT NOT NULL,
    course_id INT NOT NULL,
    enrollment_date DATE NOT NULL,
    marks DECIMAL(5, 2),
    grade VARCHAR(2),

    CONSTRAINT fk_enrollment_student
        FOREIGN KEY (student_id)
        REFERENCES students(student_id),

    CONSTRAINT fk_enrollment_course
        FOREIGN KEY (course_id)
        REFERENCES courses(course_id),

    CONSTRAINT uq_student_course
        UNIQUE (student_id, course_id),

    CHECK (marks IS NULL OR marks BETWEEN 0 AND 100)
);


-- Add student records
INSERT INTO students VALUES
    (101, 'Arun Kumar', 'arun.kumar@college.test', 'EIE', 2023),
    (102, 'Meena Raj', 'meena.raj@college.test', 'CSE', 2023),
    (103, 'Kavin Das', 'kavin.das@college.test', 'ECE', 2022),
    (104, 'Priya S', 'priya.s@college.test', 'IT', 2023),
    (105, 'Ajay Kumar', 'ajay.kumar@college.test', 'EEE', 2022),
    (106, 'Nila Devi', 'nila.devi@college.test', 'EIE', 2023),
    (107, 'Rahul M', 'rahul.m@college.test', 'CSE', 2021),
    (108, 'Divya R', 'divya.r@college.test', 'ECE', 2022),
    (109, 'Sanjay P', 'sanjay.p@college.test', 'IT', 2023),
    (110, 'Harini S', 'harini.s@college.test', 'EIE', 2022);


-- Add course records
INSERT INTO courses VALUES
    (201, 'Database Management Systems', 'DBMS101', 4),
    (202, 'Java Programming', 'JAVA102', 4),
    (203, 'Computer Networks', 'CN103', 3),
    (204, 'Python Programming', 'PY104', 3),
    (205, 'Software Engineering', 'SE105', 3);


-- Add student-course enrollment details
INSERT INTO enrollments VALUES
    (1, 101, 201, '2026-07-01', 86, 'A'),
    (2, 101, 202, '2026-07-02', 78, 'B'),
    (3, 102, 201, '2026-07-01', 91, 'A'),
    (4, 102, 203, '2026-07-03', 82, 'A'),
    (5, 103, 202, '2026-07-02', 74, 'B'),
    (6, 103, 204, '2026-07-04', 88, 'A'),
    (7, 104, 201, '2026-07-01', 69, 'C'),
    (8, 104, 205, '2026-07-05', 80, 'A'),
    (9, 105, 203, '2026-07-03', 72, 'B'),
    (10, 105, 204, '2026-07-04', 65, 'C'),
    (11, 106, 201, '2026-07-01', 95, 'A'),
    (12, 106, 202, '2026-07-02', 89, 'A'),
    (13, 107, 203, '2026-07-03', 77, 'B'),
    (14, 107, 205, '2026-07-05', 84, 'A'),
    (15, 108, 204, '2026-07-04', 92, 'A'),
    (16, 108, 205, '2026-07-05', 73, 'B'),
    (17, 109, 201, '2026-07-01', 81, 'A'),
    (18, 109, 203, '2026-07-03', 68, 'C'),
    (19, 110, 202, '2026-07-02', 90, 'A'),
    (20, 110, 204, '2026-07-04', 85, 'A');


-- Check how many students and courses were added
SELECT COUNT(*) AS total_students
FROM students;

SELECT COUNT(*) AS total_courses
FROM courses;


-- 1. WHERE: students from the EIE department
SELECT student_id, student_name, department
FROM students
WHERE department = 'EIE';


-- 2. IN: students from selected departments
SELECT student_name, department
FROM students
WHERE department IN ('EIE', 'CSE', 'ECE')
ORDER BY department, student_name;


-- 3. BETWEEN: students admitted between 2022 and 2023
SELECT student_id, student_name, admission_year
FROM students
WHERE admission_year BETWEEN 2022 AND 2023;


-- 4. LIKE: find students whose names start with A
SELECT student_id, student_name
FROM students
WHERE student_name LIKE 'A%';


-- 5. INNER JOIN: show students along with their enrolled courses
SELECT
    s.student_id,
    s.student_name,
    c.course_name,
    e.marks,
    e.grade
FROM enrollments e
INNER JOIN students s
    ON s.student_id = e.student_id
INNER JOIN courses c
    ON c.course_id = e.course_id
ORDER BY s.student_id, c.course_id;


-- 6. LEFT JOIN: include students even if they have no enrollment
SELECT
    s.student_id,
    s.student_name,
    c.course_name
FROM students s
LEFT JOIN enrollments e
    ON e.student_id = s.student_id
LEFT JOIN courses c
    ON c.course_id = e.course_id
ORDER BY s.student_id, c.course_name;


-- 7. Course-wise report using COUNT and AVG
SELECT
    c.course_id,
    c.course_name,
    COUNT(e.student_id) AS enrolled_students,
    ROUND(AVG(e.marks), 2) AS average_marks
FROM courses c
LEFT JOIN enrollments e
    ON e.course_id = c.course_id
GROUP BY c.course_id, c.course_name
ORDER BY c.course_id;


-- 8. Show courses with at least four enrolled students
SELECT
    c.course_name,
    COUNT(e.student_id) AS enrolled_students,
    ROUND(AVG(e.marks), 2) AS average_marks
FROM courses c
INNER JOIN enrollments e
    ON e.course_id = c.course_id
GROUP BY c.course_id, c.course_name
HAVING COUNT(e.student_id) >= 4;


-- Transaction practice is done in a separate test database
CREATE DATABASE IF NOT EXISTS student_course_test_db;

USE student_course_test_db;

DROP TABLE IF EXISTS transaction_test;

CREATE TABLE transaction_test (
    test_id INT PRIMARY KEY,
    description VARCHAR(100) NOT NULL,
    amount DECIMAL(10, 2) NOT NULL
) ENGINE = InnoDB;


INSERT INTO transaction_test VALUES
    (1, 'Starting balance', 5000.00);


-- This record is saved permanently using COMMIT
START TRANSACTION;

INSERT INTO transaction_test VALUES
    (2, 'Committed test record', 1500.00);

COMMIT;


SELECT *
FROM transaction_test
ORDER BY test_id;


-- This record is cancelled using ROLLBACK
START TRANSACTION;

INSERT INTO transaction_test VALUES
    (3, 'Temporary record', 2500.00);

ROLLBACK;


-- The rolled-back record should not be present
SELECT *
FROM transaction_test
ORDER BY test_id;
