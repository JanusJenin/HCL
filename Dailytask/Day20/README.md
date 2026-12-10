# Day 20 - Joins & Aggregations

## Objective
Use INNER and LEFT joins, GROUP BY, HAVING, COUNT, SUM and AVG to prepare business reports.

## Folder structure
```text
Day20/
├── code/EcommerceReports.sql
├── output/
├── PROJECT-REVIEW.md
└── README.md
```

## Exercise
Create an e-commerce database with customers, products, categories, orders and order items. Run ten reports including customers with no orders, revenue by category, order totals, units sold and customer spending.

## How to run
1. Start MySQL 8.x.
2. Run `code/EcommerceReports.sql`.
3. Review all result grids.

## Key points
- INNER JOIN returns matching rows.
- LEFT JOIN keeps every row from the left table.
- WHERE filters rows before grouping; HAVING filters groups.
- COUNT(DISTINCT ...) avoids duplicate counts after joins.

## Submission checklist
- [x] E-commerce schema and sample data.
- [x] Ten reporting queries.
- [x] LEFT JOIN query for customers without orders.
- [ ] Capture actual query screenshots.