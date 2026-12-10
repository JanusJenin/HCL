CREATE DATABASE IF NOT EXISTS ecommerce_reporting_lab;

USE ecommerce_reporting_lab;


-- Remove old tables so the script can be run again
DROP TABLE IF EXISTS order_items;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS products;
DROP TABLE IF EXISTS categories;
DROP TABLE IF EXISTS customers;


CREATE TABLE customers (
    customer_id INT PRIMARY KEY,
    customer_name VARCHAR(100) NOT NULL,
    city VARCHAR(80) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE
);


CREATE TABLE categories (
    category_id INT PRIMARY KEY,
    category_name VARCHAR(80) NOT NULL UNIQUE
);


CREATE TABLE products (
    product_id INT PRIMARY KEY,
    product_name VARCHAR(120) NOT NULL,
    category_id INT NOT NULL,
    unit_price DECIMAL(10, 2) NOT NULL,

    FOREIGN KEY (category_id)
        REFERENCES categories(category_id),

    CHECK (unit_price > 0)
);


CREATE TABLE orders (
    order_id INT PRIMARY KEY,
    customer_id INT NOT NULL,
    order_date DATE NOT NULL,
    order_status VARCHAR(20) NOT NULL,

    FOREIGN KEY (customer_id)
        REFERENCES customers(customer_id),

    CHECK (order_status IN ('PLACED', 'SHIPPED', 'DELIVERED', 'CANCELLED'))
);


CREATE TABLE order_items (
    order_id INT NOT NULL,
    product_id INT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10, 2) NOT NULL,

    PRIMARY KEY (order_id, product_id),

    FOREIGN KEY (order_id)
        REFERENCES orders(order_id),

    FOREIGN KEY (product_id)
        REFERENCES products(product_id),

    CHECK (quantity > 0),
    CHECK (unit_price > 0)
);


-- Customer details
INSERT INTO customers VALUES
    (1, 'Arun', 'Chennai', 'arun@shop.test'),
    (2, 'Meena', 'Coimbatore', 'meena@shop.test'),
    (3, 'Kavin', 'Madurai', 'kavin@shop.test'),
    (4, 'Priya', 'Chennai', 'priya@shop.test'),
    (5, 'Nila', 'Salem', 'nila@shop.test'),
    (6, 'Rahul', 'Trichy', 'rahul@shop.test');


-- Product categories
INSERT INTO categories VALUES
    (1, 'Electronics'),
    (2, 'Books'),
    (3, 'Home'),
    (4, 'Stationery');


-- Products available in the store
INSERT INTO products VALUES
    (101, 'Wireless Mouse', 1, 650),
    (102, 'Keyboard', 1, 1200),
    (103, 'Java Basics', 2, 450),
    (104, 'SQL Guide', 2, 550),
    (105, 'Desk Lamp', 3, 900),
    (106, 'Notebook Pack', 4, 180),
    (107, 'USB Hub', 1, 800),
    (108, 'Water Bottle', 3, 300);


-- Sample customer orders
INSERT INTO orders VALUES
    (1001, 1, '2026-11-01', 'DELIVERED'),
    (1002, 2, '2026-11-02', 'SHIPPED'),
    (1003, 1, '2026-11-05', 'DELIVERED'),
    (1004, 3, '2026-11-07', 'PLACED'),
    (1005, 4, '2026-11-08', 'CANCELLED'),
    (1006, 5, '2026-11-10', 'DELIVERED'),
    (1007, 2, '2026-11-12', 'PLACED'),
    (1008, 6, '2026-11-15', 'SHIPPED');


-- Products included in each order
INSERT INTO order_items VALUES
    (1001, 101, 2, 650),
    (1001, 103, 1, 450),
    (1002, 102, 1, 1200),
    (1002, 106, 3, 180),
    (1003, 107, 1, 800),
    (1003, 104, 2, 550),
    (1004, 105, 1, 900),
    (1004, 108, 2, 300),
    (1005, 101, 1, 650),
    (1006, 106, 5, 180),
    (1006, 105, 1, 900),
    (1007, 103, 2, 450),
    (1008, 102, 1, 1200),
    (1008, 107, 2, 800);


-- 1. Display orders with customer details (INNER JOIN)
SELECT
    o.order_id,
    c.customer_name,
    o.order_date,
    o.order_status
FROM orders o
INNER JOIN customers c
    ON c.customer_id = o.customer_id
ORDER BY o.order_id;


-- 2. Find customers who have not placed an order (LEFT JOIN)
SELECT
    c.customer_id,
    c.customer_name
FROM customers c
LEFT JOIN orders o
    ON o.customer_id = c.customer_id
WHERE o.order_id IS NULL;


-- 3. Calculate sales for each category
SELECT
    cat.category_name,
    SUM(oi.quantity * oi.unit_price) AS revenue
FROM categories cat
JOIN products p
    ON p.category_id = cat.category_id
JOIN order_items oi
    ON oi.product_id = p.product_id
JOIN orders o
    ON o.order_id = oi.order_id
WHERE o.order_status <> 'CANCELLED'
GROUP BY cat.category_id, cat.category_name
ORDER BY revenue DESC;


-- 4. Find categories with an average item price above 500
SELECT
    cat.category_name,
    AVG(oi.unit_price) AS average_price
FROM categories cat
JOIN products p
    ON p.category_id = cat.category_id
JOIN order_items oi
    ON oi.product_id = p.product_id
GROUP BY cat.category_id, cat.category_name
HAVING AVG(oi.unit_price) > 500;


-- 5. Count orders placed by each customer
SELECT
    c.customer_name,
    COUNT(DISTINCT o.order_id) AS order_count
FROM customers c
LEFT JOIN orders o
    ON o.customer_id = c.customer_id
GROUP BY c.customer_id, c.customer_name
ORDER BY order_count DESC;


-- 6. Find orders with a total value above 1000
SELECT
    o.order_id,
    SUM(oi.quantity * oi.unit_price) AS order_total
FROM orders o
JOIN order_items oi
    ON oi.order_id = o.order_id
GROUP BY o.order_id
HAVING SUM(oi.quantity * oi.unit_price) > 1000;


-- 7. Calculate the number of units sold for each product
SELECT
    p.product_name,
    SUM(oi.quantity) AS units_sold
FROM products p
LEFT JOIN order_items oi
    ON oi.product_id = p.product_id
GROUP BY p.product_id, p.product_name
ORDER BY units_sold DESC;


-- 8. Compare customers and orders by city
SELECT
    c.city,
    COUNT(DISTINCT c.customer_id) AS customers,
    COUNT(DISTINCT o.order_id) AS orders
FROM customers c
LEFT JOIN orders o
    ON o.customer_id = c.customer_id
GROUP BY c.city;


-- 9. Display order items with customer and product details
SELECT
    o.order_id,
    c.customer_name,
    p.product_name,
    oi.quantity,
    oi.unit_price
FROM orders o
JOIN customers c
    ON c.customer_id = o.customer_id
JOIN order_items oi
    ON oi.order_id = o.order_id
JOIN products p
    ON p.product_id = oi.product_id
ORDER BY o.order_id;


-- 10. Calculate the total amount spent by each customer
SELECT
    c.customer_name,
    SUM(oi.quantity * oi.unit_price) AS total_spent
FROM customers c
JOIN orders o
    ON o.customer_id = c.customer_id
JOIN order_items oi
    ON oi.order_id = o.order_id
WHERE o.order_status IN ('SHIPPED', 'DELIVERED')
GROUP BY c.customer_id, c.customer_name
ORDER BY total_spent DESC;
