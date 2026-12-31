USE ecommerce_reporting_lab;


-- Add a unique constraint to customer details
ALTER TABLE customers
ADD CONSTRAINT uq_customer_city_email UNIQUE (city, email);


-- Product names must be unique within a category
ALTER TABLE products
ADD CONSTRAINT uq_product_category_name UNIQUE (category_id, product_name);


-- Add a delivery note with a default value
ALTER TABLE orders
ADD COLUMN delivery_note VARCHAR(200) NOT NULL DEFAULT 'Standard delivery';


-- Prevent orders with an invalid date
ALTER TABLE orders
ADD CONSTRAINT chk_order_date CHECK (order_date >= '2020-01-01');


-- Create indexes for frequently used search columns
CREATE INDEX idx_orders_customer_date
ON orders (customer_id, order_date);

CREATE INDEX idx_products_category_price
ON products (category_id, unit_price);

CREATE INDEX idx_order_items_product
ON order_items (product_id);


-- Check the query plan for order searches
EXPLAIN
SELECT order_id, order_date, order_status
FROM orders
WHERE customer_id = 2
    AND order_date BETWEEN '2026-11-01' AND '2026-11-30';


-- Check the query plan for product searches
EXPLAIN
SELECT product_id, product_name, unit_price
FROM products
WHERE category_id = 1
ORDER BY unit_price;


-- Create a view for category-wise sales
CREATE OR REPLACE VIEW category_sales_summary AS
SELECT
    cat.category_id,
    cat.category_name,
    COUNT(DISTINCT o.order_id) AS order_count,
    SUM(oi.quantity * oi.unit_price) AS gross_sales
FROM categories cat
JOIN products p
    ON p.category_id = cat.category_id
JOIN order_items oi
    ON oi.product_id = p.product_id
JOIN orders o
    ON o.order_id = oi.order_id
WHERE o.order_status <> 'CANCELLED'
GROUP BY cat.category_id, cat.category_name;


-- View the category sales report
SELECT *
FROM category_sales_summary
ORDER BY gross_sales DESC;


-- Check the indexes on the main tables
SHOW INDEX FROM orders;
SHOW INDEX FROM products;


-- List the constraints created in this database
SELECT
    TABLE_NAME,
    CONSTRAINT_NAME,
    CONSTRAINT_TYPE
FROM information_schema.TABLE_CONSTRAINTS
WHERE TABLE_SCHEMA = DATABASE()
ORDER BY TABLE_NAME, CONSTRAINT_TYPE;


-- Display index details
SELECT
    INDEX_NAME,
    COLUMN_NAME,
    SEQ_IN_INDEX,
    NON_UNIQUE
FROM information_schema.STATISTICS
WHERE TABLE_SCHEMA = DATABASE()
ORDER BY TABLE_NAME, INDEX_NAME, SEQ_IN_INDEX;


-- Find categories with gross sales above 1000
SELECT *
FROM category_sales_summary
WHERE gross_sales > 1000;
