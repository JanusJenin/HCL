CREATE DATABASE IF NOT EXISTS employee_crud_lab;

USE employee_crud_lab;


-- Start with a clean set of tables
DROP TABLE IF EXISTS employees;
DROP TABLE IF EXISTS departments;


CREATE TABLE departments (
    department_id INT PRIMARY KEY,
    department_name VARCHAR(80) NOT NULL UNIQUE,
    location VARCHAR(80) NOT NULL
);


CREATE TABLE employees (
    employee_id INT PRIMARY KEY,
    employee_name VARCHAR(100) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    department_id INT NOT NULL,
    job_title VARCHAR(80) NOT NULL,
    salary DECIMAL(10, 2) NOT NULL,
    joining_date DATE NOT NULL,

    CONSTRAINT fk_employee_department
        FOREIGN KEY (department_id)
        REFERENCES departments(department_id),

    CONSTRAINT chk_salary
        CHECK (salary > 0)
);


-- Add the department details
INSERT INTO departments VALUES
    (1, 'Engineering', 'Chennai'),
    (2, 'Human Resources', 'Coimbatore'),
    (3, 'Finance', 'Bengaluru'),
    (4, 'Sales', 'Hyderabad'),
    (5, 'Support', 'Pune');


-- Add 30 sample employees
INSERT INTO employees VALUES
    (101, 'Arun Kumar', 'arun.kumar@example.com', 1, 'Java Developer', 52000, '2024-01-15'),
    (102, 'Meena Raj', 'meena.raj@example.com', 1, 'Backend Developer', 61000, '2023-08-10'),
    (103, 'Kavin Das', 'kavin.das@example.com', 2, 'HR Executive', 38000, '2024-03-12'),
    (104, 'Priya S', 'priya.s@example.com', 3, 'Accountant', 45000, '2022-11-20'),
    (105, 'Ajay Kumar', 'ajay.kumar@example.com', 4, 'Sales Executive', 42000, '2023-05-08'),
    (106, 'Nila Devi', 'nila.devi@example.com', 5, 'Support Engineer', 36000, '2024-06-01'),
    (107, 'Rahul M', 'rahul.m@example.com', 1, 'QA Engineer', 48000, '2022-07-18'),
    (108, 'Divya R', 'divya.r@example.com', 2, 'Recruiter', 40000, '2023-02-14'),
    (109, 'Sanjay P', 'sanjay.p@example.com', 3, 'Financial Analyst', 57000, '2021-09-09'),
    (110, 'Karthik V', 'karthik.v@example.com', 4, 'Sales Manager', 68000, '2020-04-22'),
    (111, 'Anitha K', 'anitha.k@example.com', 5, 'Support Lead', 51000, '2021-12-05'),
    (112, 'Vijay N', 'vijay.n@example.com', 1, 'Java Developer', 55000, '2024-02-19'),
    (113, 'Harini S', 'harini.s@example.com', 3, 'Accountant', 43000, '2024-07-11'),
    (114, 'Mohan R', 'mohan.r@example.com', 4, 'Sales Executive', 39000, '2022-10-03'),
    (115, 'Sneha P', 'sneha.p@example.com', 2, 'HR Executive', 41000, '2022-01-25'),
    (116, 'Gokul T', 'gokul.t@example.com', 1, 'UI Developer', 47000, '2023-04-16'),
    (117, 'Lavanya M', 'lavanya.m@example.com', 5, 'Support Engineer', 37000, '2024-05-21'),
    (118, 'Praveen S', 'praveen.s@example.com', 3, 'Financial Analyst', 59000, '2020-08-30'),
    (119, 'Keerthi R', 'keerthi.r@example.com', 4, 'Sales Executive', 44000, '2023-09-13'),
    (120, 'Dinesh K', 'dinesh.k@example.com', 1, 'QA Engineer', 49000, '2021-06-17'),
    (121, 'Monisha A', 'monisha.a@example.com', 2, 'Recruiter', 39000, '2024-01-08'),
    (122, 'Suresh B', 'suresh.b@example.com', 5, 'Support Engineer', 35000, '2023-03-27'),
    (123, 'Pavithra N', 'pavithra.n@example.com', 3, 'Accountant', 46000, '2022-12-19'),
    (124, 'Naveen R', 'naveen.r@example.com', 4, 'Sales Manager', 70000, '2019-11-04'),
    (125, 'Aishwarya T', 'aishwarya.t@example.com', 1, 'Backend Developer', 63000, '2020-02-10'),
    (126, 'Bharath M', 'bharath.m@example.com', 2, 'HR Executive', 37000, '2023-06-23'),
    (127, 'Chitra S', 'chitra.s@example.com', 5, 'Support Lead', 53000, '2020-09-15'),
    (128, 'Deepak V', 'deepak.v@example.com', 3, 'Financial Analyst', 56000, '2021-04-28'),
    (129, 'Ezhil K', 'ezhil.k@example.com', 4, 'Sales Executive', 41000, '2024-08-02'),
    (130, 'Farah N', 'farah.n@example.com', 1, 'Java Developer', 54000, '2023-10-12');


-- Basic record count
SELECT COUNT(*) AS employee_count
FROM employees;


-- Find employees within a salary range
SELECT *
FROM employees
WHERE salary BETWEEN 40000 AND 60000
ORDER BY salary DESC;


-- Find employees whose names start with A
SELECT *
FROM employees
WHERE employee_name LIKE 'A%';


-- Employees from selected departments
SELECT *
FROM employees
WHERE department_id IN (1, 3, 5);


-- Employees who joined between two dates
SELECT *
FROM employees
WHERE joining_date BETWEEN '2022-01-01' AND '2023-12-31';


-- Display the five highest-paid employees
SELECT *
FROM employees
WHERE salary > 50000
ORDER BY salary DESC
LIMIT 5;


-- Count employees in each department
SELECT department_id, COUNT(*)
FROM employees
GROUP BY department_id;


-- Insert a new employee
INSERT INTO employees VALUES
    (131, 'Geetha P', 'geetha.p@example.com', 2, 'HR Assistant', 34000, '2025-01-10');


-- Update the employee salary
UPDATE employees
SET salary = salary + 2000
WHERE employee_id = 131;


-- Practice a transaction and undo the change
START TRANSACTION;

UPDATE employees
SET salary = salary + 1000
WHERE employee_id = 131;

ROLLBACK;


-- Delete the temporary employee record
DELETE FROM employees
WHERE employee_id = 131;


-- Check that the temporary record was deleted
SELECT *
FROM employees
WHERE employee_id = 131;
