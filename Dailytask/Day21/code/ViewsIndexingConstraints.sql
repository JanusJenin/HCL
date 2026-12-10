USE ecommerce_reporting_lab;
ALTER TABLE customers ADD CONSTRAINT uq_customer_city_email UNIQUE(city,email);
ALTER TABLE products ADD CONSTRAINT uq_product_category_name UNIQUE(category_id,product_name);
ALTER TABLE orders ADD COLUMN delivery_note VARCHAR(200) NOT NULL DEFAULT 'Standard delivery';
ALTER TABLE orders ADD CONSTRAINT chk_order_date CHECK(order_date>='2020-01-01');
CREATE INDEX idx_orders_customer_date ON orders(customer_id,order_date);
CREATE INDEX idx_products_category_price ON products(category_id,unit_price);
CREATE INDEX idx_order_items_product ON order_items(product_id);
EXPLAIN SELECT order_id,order_date,order_status FROM orders WHERE customer_id=2 AND order_date BETWEEN '2026-11-01' AND '2026-11-30';
EXPLAIN SELECT product_id,product_name,unit_price FROM products WHERE category_id=1 ORDER BY unit_price;
CREATE OR REPLACE VIEW category_sales_summary AS
SELECT cat.category_id,cat.category_name,COUNT(DISTINCT o.order_id) AS order_count,SUM(oi.quantity*oi.unit_price) AS gross_sales
FROM categories cat JOIN products p ON p.category_id=cat.category_id JOIN order_items oi ON oi.product_id=p.product_id JOIN orders o ON o.order_id=oi.order_id
WHERE o.order_status<>'CANCELLED'
GROUP BY cat.category_id,cat.category_name;
SELECT * FROM category_sales_summary ORDER BY gross_sales DESC;
SHOW INDEX FROM orders;
SHOW INDEX FROM products;
SELECT TABLE_NAME,CONSTRAINT_NAME,CONSTRAINT_TYPE FROM information_schema.TABLE_CONSTRAINTS WHERE TABLE_SCHEMA=DATABASE() ORDER BY TABLE_NAME,CONSTRAINT_TYPE;
SELECT INDEX_NAME,COLUMN_NAME,SEQ_IN_INDEX,NON_UNIQUE FROM information_schema.STATISTICS WHERE TABLE_SCHEMA=DATABASE() ORDER BY TABLE_NAME,INDEX_NAME,SEQ_IN_INDEX;
SELECT * FROM category_sales_summary WHERE gross_sales>1000;