# Day 21 - Project Review

## Work completed
- Added uniqueness constraints for customer email within city and product names within categories.
- Added a default delivery note and an order-date check.
- Created indexes for customer/date, category/price and order-item product lookups.
- Prepared EXPLAIN statements for the indexed search patterns.
- Created category_sales_summary for reporting.
- Added information_schema queries to inspect constraints and indexes.

## Design decisions
The composite indexes match the sample filters and sorting. Indexes improve selected reads but add storage and write overhead, so each index should support a real query.

## Review notes
Run Day20 first because this task extends its database. EXPLAIN output depends on MySQL version, table statistics and data volume. The optimizer may choose a table scan for a small sample.