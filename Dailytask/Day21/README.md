# Day 21 - Views, Indexing & Constraints

## Objective
Use UNIQUE, CHECK, NOT NULL and DEFAULT constraints. Create indexes, inspect query plans with EXPLAIN, and build a reporting view.

## Folder structure
```text
Day21/
├── code/ViewsIndexingConstraints.sql
├── output/
├── PROJECT-REVIEW.md
└── README.md
```

## Exercise
Continue with the `ecommerce_reporting_lab` database from Day20. Add business-rule constraints, create composite indexes, compare query plans using EXPLAIN, and create a category sales view.

## How to run
1. Complete Day20 database setup first.
2. Run `code/ViewsIndexingConstraints.sql`.
3. Review the EXPLAIN plans, view output and index metadata.

## Key points
- UNIQUE prevents duplicate values for a constrained column set.
- CHECK validates a condition before a row is stored.
- DEFAULT supplies a value when an insert omits that column.
- Composite indexes support queries using their leading columns.
- A view presents the result of a stored query definition.

## Submission checklist
- [x] Added constraints and default value.
- [x] Created composite indexes and a lookup index.
- [x] Added EXPLAIN statements and metadata checks.
- [x] Created a reporting view.
- [ ] Capture actual EXPLAIN plans and constraint-test evidence.