# Day 20 - Project Review

## Work completed
- Created customer, category, product, order and order-item tables.
- Inserted six customers, eight products and eight orders.
- Prepared ten reports using INNER JOIN, LEFT JOIN, GROUP BY, HAVING, COUNT, SUM and AVG.

## Query decisions
LEFT JOIN with IS NULL identifies customers without orders. Revenue excludes cancelled orders. COUNT(DISTINCT ...) prevents duplicate counts after joins. Order totals use quantity multiplied by the selling price stored in each order item.

## Review notes
The scripts target MySQL 8.x. Run the file and capture actual result screenshots; output values should be verified against the live database.