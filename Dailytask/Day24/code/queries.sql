USE day24_assessment;

-- 1. Display all employees.
SELECT * FROM employees;

-- 2. Salary range.
SELECT * FROM employees WHERE salary BETWEEN 40000 AND 60000;

-- 3. Names beginning with A.
SELECT * FROM employees WHERE employee_name LIKE 'A%';

-- 4. Employees in Engineering or Sales.
SELECT * FROM employees WHERE department_id IN (1, 2);

-- 5. Highest-paid employees first.
SELECT * FROM employees ORDER BY salary DESC;

-- 6. Employee count by department.
SELECT d.department_name, COUNT(e.employee_id) AS employee_count
FROM departments d
LEFT JOIN employees e ON e.department_id = d.department_id
GROUP BY d.department_id, d.department_name;

-- 7. Departments with average salary above 45000.
SELECT department_id, AVG(salary) AS average_salary
FROM employees
GROUP BY department_id
HAVING AVG(salary) > 45000;

-- 8. Completed order total by employee.
SELECT e.employee_name, SUM(o.order_amount) AS completed_total
FROM employees e
JOIN orders o ON o.employee_id = e.employee_id
WHERE o.status = 'COMPLETED'
GROUP BY e.employee_id, e.employee_name;

-- 9. Employees without orders.
SELECT e.employee_name
FROM employees e
LEFT JOIN orders o ON o.employee_id = e.employee_id
WHERE o.order_id IS NULL;

-- 10. Transaction rollback demonstration.
START TRANSACTION;
UPDATE employees SET salary = salary + 1000 WHERE employee_id = 101;
SELECT * FROM employees WHERE employee_id = 101;
ROLLBACK;
SELECT * FROM employees WHERE employee_id = 101;
