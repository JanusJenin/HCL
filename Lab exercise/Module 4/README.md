# Module 4 — SQL and Relational Databases

## Learning Outcome

Design relational data and retrieve or modify it using correct SQL.

## 1. Core Lecture Notes

### 1.1 Relational Database Basics

A relational database stores information in tables.

- A **table** stores information about one type of entity, such as students or courses.
- A **row** represents one record.
- A **column** represents an attribute of that record.
- A **data type** defines the kind of value a column can store, such as INT, VARCHAR, DATE, or DECIMAL.

Example:

| student_id | student_name | mark |
|---|---|---:|
| 1 | Asha | 82 |
| 2 | Bala | 46 |
| 3 | Charan | 91 |

Here, Student is the table, each student is a row, and student_id, student_name, and mark are columns.

### 1.2 Primary Keys and Foreign Keys

A **primary key (PK)** uniquely identifies every row in a table. It must contain unique, non-null values.

A **foreign key (FK)** refers to a primary key or another unique key in a related table. It connects tables and helps maintain referential integrity.

Example relationship:

- Student contains student_id as its primary key.
- Course contains course_id as its primary key.
- Enrollment contains student_id and course_id as foreign keys.

One student can enroll in multiple courses, and one course can have multiple students. Enrollment represents this many-to-many relationship.

### 1.3 Normalization

Normalization organizes data to reduce unnecessary duplication and prevent insertion, update, and deletion anomalies.

- **First Normal Form (1NF):** Each column contains atomic values. Do not store multiple course names in one cell.
- **Second Normal Form (2NF):** The table is in 1NF, and every non-key attribute depends on the whole candidate key. This matters when a key contains more than one column.
- **Third Normal Form (3NF):** The table is in 2NF, and non-key attributes do not depend on other non-key attributes.

For example, store course details in Course rather than repeating the course name and fee in every student enrollment row.

### 1.4 CRUD Operations

CRUD represents the four basic operations performed on data.

| Operation | SQL command | Purpose |
|---|---|---|
| Create | INSERT | Add new records |
| Read | SELECT | Retrieve records |
| Update | UPDATE | Modify existing records |
| Delete | DELETE | Remove records |

Examples:

```sql
INSERT INTO Student (student_id, student_name, mark)
VALUES (4, 'Divya', 76);

SELECT * FROM Student;

UPDATE Student
SET mark = 80
WHERE student_id = 4;

DELETE FROM Student
WHERE student_id = 4;
```

Always check the WHERE condition before running UPDATE or DELETE. Without WHERE, the command can affect every row.

### 1.5 Filtering with WHERE, IN, BETWEEN, and LIKE

- **WHERE** selects rows that satisfy a condition.
- **IN** checks whether a value matches one of the listed values.
- **BETWEEN** checks whether a value falls within an inclusive range.
- **LIKE** searches for a text pattern. The percent sign (%) matches any sequence of characters; underscore (_) matches one character.

```sql
SELECT * FROM Student
WHERE mark >= 50;

SELECT * FROM Student
WHERE student_id IN (1, 3);

SELECT * FROM Student
WHERE mark BETWEEN 50 AND 90;

SELECT * FROM Student
WHERE student_name LIKE 'A%';
```

### 1.6 JOIN Operations

A JOIN combines related rows from two or more tables using a matching condition.

- **INNER JOIN:** Returns only rows with matching values in both tables.
- **LEFT JOIN:** Returns every row from the left table and matching rows from the right table. Unmatched right-side columns contain NULL.
- **RIGHT JOIN:** Returns every row from the right table and matching rows from the left table.
- **FULL OUTER JOIN:** Returns matching rows and unmatched rows from both tables. Support varies by database system.

Example:

```sql
SELECT s.student_name, c.course_name
FROM Student s
INNER JOIN Enrollment e
    ON s.student_id = e.student_id
INNER JOIN Course c
    ON e.course_id = c.course_id;
```

Use clear table aliases and join conditions. An incorrect or missing join condition can produce duplicate or unexpectedly large results.

### 1.7 Aggregate Functions, GROUP BY, and HAVING

Aggregate functions calculate a result from multiple rows.

- COUNT() counts rows or non-null values.
- SUM() adds values.
- AVG() calculates an average.
- MIN() returns the smallest value.
- MAX() returns the largest value.

GROUP BY forms groups that share the same value. HAVING filters those groups after aggregation.

```sql
SELECT course_id, AVG(mark) AS average_mark
FROM Enrollment
GROUP BY course_id
HAVING AVG(mark) >= 60;
```

**WHERE vs HAVING:** WHERE filters individual rows before grouping. HAVING filters grouped results after aggregate calculations.

### 1.8 Constraints, Indexes, and Views

**Constraints** protect data quality.

- PRIMARY KEY: uniquely identifies a row.
- FOREIGN KEY: enforces a valid relationship.
- NOT NULL: prevents missing values.
- UNIQUE: prevents duplicate values in a column or column combination.
- CHECK: ensures values satisfy a condition.
- DEFAULT: supplies a value when one is not provided.

An **index** can make searches and joins faster, but it uses storage and can slow INSERT, UPDATE, and DELETE operations because the index must also be maintained.

A **view** is a named query that can be used like a virtual table. It can simplify repeated queries and limit which columns are exposed to users.

```sql
CREATE VIEW PassingStudents AS
SELECT student_id, student_name, mark
FROM Student
WHERE mark >= 50;
```

### 1.9 Transactions and ACID

A transaction groups database operations into one logical unit.

- **COMMIT** permanently saves the transaction's changes.
- **ROLLBACK** cancels changes made in the current uncommitted transaction.

ACID properties:

1. **Atomicity:** All operations in a transaction succeed together, or the transaction is rolled back.
2. **Consistency:** A transaction moves the database from one valid state to another while respecting constraints.
3. **Isolation:** Concurrent transactions should not interfere in ways that produce invalid results. Isolation levels control which concurrent changes can be observed.
4. **Durability:** Once committed, changes remain saved even after a system failure, subject to the database's durability guarantees.

Isolation levels commonly include Read Uncommitted, Read Committed, Repeatable Read, and Serializable. Exact behavior and supported levels vary between database systems.

### 1.10 Responsible Use of AI-Generated SQL

AI can help draft SQL, but generated queries must be checked before execution.

- Verify that JOIN conditions use the correct keys and do not multiply rows unexpectedly.
- Check that required WHERE filters are present.
- Confirm that GROUP BY and aggregate calculations match the requirement.
- Review UPDATE and DELETE statements carefully; test with SELECT first.
- Avoid exposing personal or confidential data in prompts or query output.
- Use transactions and backups when testing changes to important data.

## 2. Instructor Demonstration / Practical

### Step 1: Create a Student table

The following example uses standard SQL syntax supported by common relational databases.

```sql
CREATE TABLE Student (
    student_id INT PRIMARY KEY,
    student_name VARCHAR(100) NOT NULL,
    mark INT CHECK (mark BETWEEN 0 AND 100)
);
```

### Step 2: Insert sample records

```sql
INSERT INTO Student (student_id, student_name, mark)
VALUES
    (1, 'Asha', 82),
    (2, 'Bala', 46),
    (3, 'Charan', 91);
```

### Step 3: Retrieve students who passed the threshold

```sql
SELECT student_name, mark
FROM Student
WHERE mark >= 50
ORDER BY mark DESC;
```

Expected result:

| student_name | mark |
|---|---:|
| Charan | 91 |
| Asha | 82 |

Bala is not displayed because the mark is below 50.

### Step 4: Calculate the count and average

```sql
SELECT
    COUNT(*) AS student_count,
    AVG(mark) AS average_mark
FROM Student;
```

Expected result: student_count = 3 and average_mark = 73.

## 3. Student Lab Exercises — Completed Guidance

Use the Student table created in the instructor demonstration. Complete the following exercises in the same database.

### Exercise 1: Create Course and Enrollment tables

Create a Course table and an Enrollment table. Enrollment connects students and courses. It also stores the mark earned by a student in a course.

**Solution:**

```sql
CREATE TABLE Course (
    course_id INT PRIMARY KEY,
    course_name VARCHAR(100) NOT NULL
);

CREATE TABLE Enrollment (
    enrollment_id INT PRIMARY KEY,
    student_id INT NOT NULL,
    course_id INT NOT NULL,
    mark INT CHECK (mark BETWEEN 0 AND 100),
    FOREIGN KEY (student_id) REFERENCES Student(student_id),
    FOREIGN KEY (course_id) REFERENCES Course(course_id),
    UNIQUE (student_id, course_id)
);
```

The foreign keys prevent enrollment records from referring to students or courses that do not exist. The UNIQUE constraint prevents the same student from being enrolled in the same course more than once.

Insert sample courses and enrollments:

```sql
INSERT INTO Course (course_id, course_name)
VALUES
    (101, 'Java Programming'),
    (102, 'Database Systems'),
    (103, 'Computer Networks');

INSERT INTO Enrollment
    (enrollment_id, student_id, course_id, mark)
VALUES
    (1, 1, 101, 85),
    (2, 1, 102, 78),
    (3, 2, 101, 48),
    (4, 3, 102, 92),
    (5, 3, 103, 88);
```

### Exercise 2: Use INNER JOIN to list student names with course names

**Solution:**

```sql
SELECT
    s.student_name,
    c.course_name,
    e.mark
FROM Student s
INNER JOIN Enrollment e
    ON s.student_id = e.student_id
INNER JOIN Course c
    ON e.course_id = c.course_id
ORDER BY s.student_name, c.course_name;
```

This query displays only students who have enrollment records. It connects Student to Enrollment using student_id and Enrollment to Course using course_id.

### Exercise 3: Calculate average marks per course using GROUP BY

**Solution:**

```sql
SELECT
    c.course_name,
    COUNT(e.enrollment_id) AS enrolled_students,
    AVG(e.mark) AS average_mark
FROM Course c
INNER JOIN Enrollment e
    ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_name
ORDER BY c.course_name;
```

GROUP BY creates one group for each course. COUNT calculates the number of enrollments, and AVG calculates the average mark in each course.

To include courses with no enrollments, use LEFT JOIN instead of INNER JOIN. The average for a course with no marks will be NULL.

### Exercise 4: Demonstrate COMMIT and ROLLBACK safely

Perform this exercise only in a practice database. The example changes Bala's mark temporarily and then cancels the change.

**ROLLBACK demonstration:**

```sql
BEGIN;

UPDATE Student
SET mark = 60
WHERE student_id = 2;

SELECT * FROM Student
WHERE student_id = 2;

ROLLBACK;

SELECT * FROM Student
WHERE student_id = 2;
```

After ROLLBACK, Bala's original mark of 46 is restored.

**COMMIT demonstration:**

```sql
BEGIN;

UPDATE Student
SET mark = 50
WHERE student_id = 2;

COMMIT;

SELECT * FROM Student
WHERE student_id = 2;
```

After COMMIT, the new mark of 50 is saved.

Some database tools use different transaction-start syntax or automatically commit statements. Check the database settings and use a test database for this exercise.

## 4. Quick Knowledge Check — Answers

### 1. What is a foreign key?

A foreign key is a column or group of columns in one table that refers to a primary key or unique key in another table. It creates a relationship between tables and helps prevent records from referring to missing parent records.

### 2. How does HAVING differ from WHERE?

WHERE filters individual rows before GROUP BY and aggregate calculations. HAVING filters groups after GROUP BY, often using aggregate functions such as COUNT() or AVG().

### 3. Why can an index slow down writes?

An index needs storage and must be updated whenever related table data is inserted, modified, or deleted. This extra maintenance can make write operations slower, even though the index may improve read performance.

### 4. Explain the four ACID properties.

- Atomicity means a transaction is completed fully or rolled back fully.
- Consistency means database rules and constraints remain satisfied.
- Isolation means concurrent transactions are controlled so they do not create invalid interference.
- Durability means committed changes remain saved.

## 5. Useful SQL Commands

| Command | Purpose |
|---|---|
| CREATE TABLE | Create a new table |
| INSERT INTO | Add records |
| SELECT | Read records |
| UPDATE | Modify records |
| DELETE | Remove records |
| ALTER TABLE | Change a table structure |
| DROP TABLE | Remove a table and its data |
| BEGIN | Start a transaction in supported systems |
| COMMIT | Save transaction changes |
| ROLLBACK | Cancel uncommitted changes |

**Important:** Use SELECT to inspect the target rows before running UPDATE or DELETE. Be especially careful with DROP TABLE and DELETE without WHERE.

## 6. Verification Checklist

- [ ] Student table is created with a primary key and valid mark constraint.
- [ ] Sample student records are inserted successfully.
- [ ] SELECT with WHERE and ORDER BY returns the expected students.
- [ ] Course and Enrollment tables are created.
- [ ] Enrollment contains valid primary-key and foreign-key constraints.
- [ ] INNER JOIN displays student names and course names.
- [ ] GROUP BY calculates average marks for each course.
- [ ] ROLLBACK restores the original value.
- [ ] COMMIT saves the updated value.
- [ ] Knowledge-check answers are understood.

## 7. Requirements

- A relational database system such as PostgreSQL, MySQL, or SQLite.
- A SQL editor or database client.
- Basic understanding of tables, rows, columns, and SQL statements.

**Module 4 completed:** You have practiced relational table design, keys, constraints, filtering, joins, aggregation, and transaction control.
