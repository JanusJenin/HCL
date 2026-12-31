CREATE DATABASE IF NOT EXISTS day23_reports;
USE day23_reports;

DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS customers;

CREATE TABLE customers (
    customer_id INT PRIMARY KEY,
    customer_name VARCHAR(60) NOT NULL
);

CREATE TABLE orders (
    order_id INT PRIMARY KEY,
    customer_id INT NOT NULL,
    category VARCHAR(40) NOT NULL,
    amount DECIMAL(10, 2) NOT NULL,
    status VARCHAR(20) NOT NULL,
    FOREIGN KEY (customer_id) REFERENCES customers(customer_id)
);

INSERT INTO customers VALUES
(1, 'Arun'), (2, 'Meena'), (3, 'Kavin');

INSERT INTO orders VALUES
(101, 1, 'Books', 150.00, 'COMPLETED'),
(102, 2, 'Electronics', 200.00, 'COMPLETED'),
(103, 1, 'Books', 100.00, 'PENDING');

-- Revenue by category for completed orders.
SELECT category, SUM(amount) AS revenue
FROM orders
WHERE status = 'COMPLETED'
GROUP BY category;

-- Count completed orders.
SELECT COUNT(*) AS completed_orders
FROM orders
WHERE status = 'COMPLETED';

-- Average completed order value.
SELECT AVG(amount) AS average_order_value
FROM orders
WHERE status = 'COMPLETED';

-- Customers who have not placed an order.
SELECT c.customer_name
FROM customers c
LEFT JOIN orders o ON o.customer_id = c.customer_id
WHERE o.order_id IS NULL;
