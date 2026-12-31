# Assignment 5 – SQL and Database

## Aim

Create a small student-course database and practise table relationships, SQL queries, joins, reports and transactions.

## Folder structure

```text
Assignment 5/
├── code/
│   └── StudentCourse.sql
├── schema/
│   └── schema-diagram.md
├── output/
│   └── query-output.txt
├── README.md
└── NORMALIZATION-AND-TRANSACTIONS.md
```

## Database details

The database contains three related tables:

- `students` – student information.
- `courses` – course information.
- `enrollments` – connects students with the courses they take and stores their marks.

The script inserts 10 students, 5 courses and 20 enrollment records. It includes the requested filtering queries, INNER JOIN, LEFT JOIN and a course-wise report using GROUP BY, HAVING, COUNT and AVG.

## How to run

Open MySQL Workbench or the MySQL command line and run the complete script:

`code/StudentCourse.sql`

The script creates the main database and a separate test database for COMMIT and ROLLBACK practice.

## Files

- [SQL script](code/StudentCourse.sql)
- [Schema diagram](schema/schema-diagram.md)
- [Sample query output](output/query-output.txt)
- [Normalization and transaction notes](NORMALIZATION-AND-TRANSACTIONS.md)

The output file contains expected sample results for reference. Replace or supplement it with your own MySQL Workbench screenshots or terminal output after running the script.
