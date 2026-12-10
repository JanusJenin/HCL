CREATE DATABASE IF NOT EXISTS online_course_db;
USE online_course_db;

-- 1. Create the required tables.

CREATE TABLE Student (
    student_id INT PRIMARY KEY,
    student_name VARCHAR(100) NOT NULL,
    department VARCHAR(50) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    admission_date DATE NOT NULL
);

CREATE TABLE Course (
    course_id INT PRIMARY KEY,
    course_name VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL,
    course_fee DECIMAL(10, 2) NOT NULL,
    CONSTRAINT chk_course_fee CHECK (course_fee >= 0)
);

CREATE TABLE Enrollment (
    enrollment_id INT PRIMARY KEY,
    student_id INT NOT NULL,
    course_id INT NOT NULL,
    enrollment_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL,
    CONSTRAINT fk_enrollment_student
        FOREIGN KEY (student_id) REFERENCES Student(student_id),
    CONSTRAINT fk_enrollment_course
        FOREIGN KEY (course_id) REFERENCES Course(course_id),
    CONSTRAINT chk_enrollment_status
        CHECK (status IN ('ENROLLED', 'COMPLETED', 'CANCELLED'))
);

CREATE TABLE Payment (
    payment_id INT PRIMARY KEY,
    enrollment_id INT NOT NULL,
    amount DECIMAL(10, 2) NOT NULL,
    payment_date DATE NOT NULL,
    payment_status VARCHAR(20) NOT NULL,
    CONSTRAINT fk_payment_enrollment
        FOREIGN KEY (enrollment_id) REFERENCES Enrollment(enrollment_id),
    CONSTRAINT chk_payment_amount CHECK (amount >= 0),
    CONSTRAINT chk_payment_status
        CHECK (payment_status IN ('SUCCESS', 'PENDING', 'FAILED'))
);

-- 2. Insert at least 10 students and 5 courses.

INSERT INTO Student
    (student_id, student_name, department, email, admission_date)
VALUES
    (1, 'Arun Kumar', 'CSE', 'arun@example.com', '2024-06-10'),
    (2, 'Bala Murugan', 'ECE', 'bala@example.com', '2024-06-11'),
    (3, 'Charan Raj', 'EIE', 'charan@example.com', '2024-06-12'),
    (4, 'Divya Sri', 'CSE', 'divya@example.com', '2024-06-13'),
    (5, 'Elakkiya M', 'EEE', 'elakkiya@example.com', '2024-06-14'),
    (6, 'Farhan Ali', 'ECE', 'farhan@example.com', '2024-06-15'),
    (7, 'Gokul S', 'IT', 'gokul@example.com', '2024-06-16'),
    (8, 'Harini R', 'EIE', 'harini@example.com', '2024-06-17'),
    (9, 'Irfan A', 'CSE', 'irfan@example.com', '2024-06-18'),
    (10, 'Janani P', 'IT', 'janani@example.com', '2024-06-19');

INSERT INTO Course
    (course_id, course_name, category, course_fee)
VALUES
    (101, 'Java Programming', 'Programming', 12000.00),
    (102, 'Database Management', 'Database', 8500.00),
    (103, 'Python Development', 'Programming', 15000.00),
    (104, 'Web Development', 'Development', 18000.00),
    (105, 'Data Analytics', 'Analytics', 20000.00);

-- 15 enrollment records.

INSERT INTO Enrollment
    (enrollment_id, student_id, course_id, enrollment_date, status)
VALUES
    (1001, 1, 101, '2025-01-05', 'COMPLETED'),
    (1002, 1, 102, '2025-01-06', 'ENROLLED'),
    (1003, 2, 101, '2025-01-07', 'ENROLLED'),
    (1004, 2, 103, '2025-01-08', 'COMPLETED'),
    (1005, 3, 102, '2025-01-09', 'ENROLLED'),
    (1006, 3, 104, '2025-01-10', 'ENROLLED'),
    (1007, 4, 101, '2025-01-11', 'COMPLETED'),
    (1008, 4, 105, '2025-01-12', 'ENROLLED'),
    (1009, 5, 103, '2025-01-13', 'ENROLLED'),
    (1010, 5, 104, '2025-01-14', 'COMPLETED'),
    (1011, 6, 102, '2025-01-15', 'ENROLLED'),
    (1012, 7, 105, '2025-01-16', 'ENROLLED'),
    (1013, 8, 101, '2025-01-17', 'ENROLLED'),
    (1014, 9, 103, '2025-01-18', 'COMPLETED'),
    (1015, 10, 104, '2025-01-19', 'ENROLLED');

-- Corresponding payment records.

INSERT INTO Payment
    (payment_id, enrollment_id, amount, payment_date, payment_status)
VALUES
    (2001, 1001, 12000.00, '2025-01-05', 'SUCCESS'),
    (2002, 1002, 8500.00, '2025-01-06', 'PENDING'),
    (2003, 1003, 12000.00, '2025-01-07', 'SUCCESS'),
    (2004, 1004, 15000.00, '2025-01-08', 'SUCCESS'),
    (2005, 1005, 8500.00, '2025-01-09', 'FAILED'),
    (2006, 1006, 18000.00, '2025-01-10', 'SUCCESS'),
    (2007, 1007, 12000.00, '2025-01-11', 'SUCCESS'),
    (2008, 1008, 20000.00, '2025-01-12', 'PENDING'),
    (2009, 1009, 15000.00, '2025-01-13', 'SUCCESS'),
    (2010, 1010, 18000.00, '2025-01-14', 'SUCCESS'),
    (2011, 1011, 8500.00, '2025-01-15', 'PENDING'),
    (2012, 1012, 20000.00, '2025-01-16', 'SUCCESS'),
    (2013, 1013, 12000.00, '2025-01-17', 'SUCCESS'),
    (2014, 1014, 15000.00, '2025-01-18', 'FAILED'),
    (2015, 1015, 18000.00, '2025-01-19', 'PENDING');

-- 3. Students belonging to a particular department.

SELECT *
FROM Student
WHERE department = 'CSE';

-- 4. Courses with fees between 5,000 and 20,000.

SELECT course_id, course_name, course_fee
FROM Course
WHERE course_fee BETWEEN 5000 AND 20000;

-- 5. Students enrolled in multiple courses.

SELECT
    s.student_id,
    s.student_name,
    COUNT(DISTINCT e.course_id) AS course_count
FROM Student s
INNER JOIN Enrollment e
    ON s.student_id = e.student_id
GROUP BY s.student_id, s.student_name
HAVING COUNT(DISTINCT e.course_id) > 1;

-- 6. All students, including students without enrollments.

SELECT
    s.student_id,
    s.student_name,
    e.enrollment_id,
    e.course_id,
    e.status
FROM Student s
LEFT JOIN Enrollment e
    ON s.student_id = e.student_id
ORDER BY s.student_id;

-- 7. Course-wise enrollment report.

SELECT
    c.course_id,
    c.course_name,
    COUNT(e.enrollment_id) AS total_enrollments
FROM Course c
LEFT JOIN Enrollment e
    ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_name
ORDER BY total_enrollments DESC;

-- 8. Courses having more than three enrollments.

SELECT
    c.course_name,
    COUNT(e.enrollment_id) AS total_enrollments
FROM Course c
INNER JOIN Enrollment e
    ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_name
HAVING COUNT(e.enrollment_id) > 3;

-- 9. Total revenue from successful payments.

SELECT
    SUM(amount) AS total_revenue
FROM Payment
WHERE payment_status = 'SUCCESS';

-- 10. View showing student, course, enrollment and payment details.

CREATE OR REPLACE VIEW StudentCoursePaymentView AS
SELECT
    s.student_name,
    c.course_name,
    e.enrollment_date,
    p.payment_status
FROM Student s
INNER JOIN Enrollment e
    ON s.student_id = e.student_id
INNER JOIN Course c
    ON e.course_id = c.course_id
LEFT JOIN Payment p
    ON e.enrollment_id = p.enrollment_id;

SELECT *
FROM StudentCoursePaymentView;

-- 11. Index to improve student enrollment searches.

CREATE INDEX idx_enrollment_student_id
ON Enrollment(student_id);

-- 12. Demonstrate COMMIT and ROLLBACK in a transaction.

START TRANSACTION;

INSERT INTO Student
    (student_id, student_name, department, email, admission_date)
VALUES
    (11, 'Kavin Kumar', 'CSE', 'kavin@example.com', '2025-02-01');

COMMIT;

START TRANSACTION;

INSERT INTO Student
    (student_id, student_name, department, email, admission_date)
VALUES
    (12, 'Test Student', 'IT', 'teststudent@example.com', '2025-02-02');

ROLLBACK;

-- Confirm that the committed row exists and the rolled-back row does not.

SELECT *
FROM Student
WHERE student_id IN (11, 12);

-- 13. Students who enrolled but have not completed payment.

SELECT
    s.student_id,
    s.student_name,
    c.course_name,
    e.enrollment_id,
    COALESCE(p.payment_status, 'NOT PAID') AS payment_status
FROM Student s
INNER JOIN Enrollment e
    ON s.student_id = e.student_id
INNER JOIN Course c
    ON e.course_id = c.course_id
LEFT JOIN Payment p
    ON e.enrollment_id = p.enrollment_id
WHERE p.payment_id IS NULL
   OR p.payment_status <> 'SUCCESS'
ORDER BY s.student_id;
