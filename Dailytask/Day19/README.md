# Day 19 - CRUD Operations

## Objective
Practise CREATE, INSERT, UPDATE, DELETE and SELECT with WHERE, IN, BETWEEN, LIKE, ORDER BY and LIMIT.

## Folder structure
```text
Day19/
├── code/EmployeeCrudLab.sql
├── output/
├── PROJECT-REVIEW.md
└── README.md
```

## Exercise
Create an employee and department database in MySQL with 30 employee records. Run filtering and sorting queries, insert one employee, update it, test ROLLBACK, and delete the test record.

## How to run
1. Start MySQL 8.x.
2. Run `code/EmployeeCrudLab.sql` in MySQL Workbench.
3. Review each result grid and verify the final lookup for employee 131 returns no rows.

## Safety
Always use a WHERE condition with UPDATE and DELETE. Use transactions for changes that may need to be undone.

## Submission checklist
- [x] Department and employee tables with keys.
- [x] 30 employee records.
- [x] CRUD and filtering queries.
- [x] Safe update and rollback example.
- [ ] Capture actual MySQL screenshots.