# Normalization and Transaction Notes

## 1. Normalization

I kept student details, course details and enrollment details in separate tables instead of storing everything in one large table.

### Students table

The student ID is the primary key. Student name, email, department and admission year depend on that student ID. The email is also unique.

### Courses table

The course ID is the primary key. Course name, course code and credits are stored once for each course. The course code is unique.

### Enrollments table

This table connects a student with a course. The student ID and course ID are foreign keys. Marks, grade and enrollment date belong to that particular enrollment.

This design avoids repeating the same student or course details for every enrollment. It also makes updates easier and reduces unnecessary duplicate data.

The tables follow the basic idea of 1NF, 2NF and 3NF:

- **1NF:** Each column stores a single value, and each row can be identified by a primary key.
- **2NF:** Student and course details are kept in their own tables. Enrollment details are stored against the enrollment record, not repeated as student or course attributes.
- **3NF:** Non-key student details depend on the student ID, and non-key course details depend on the course ID. They are not stored in the enrollment table.

## 2. Transaction behaviour

The transaction examples use a separate database named `student_course_test_db` and an InnoDB table.

### COMMIT

The first transaction inserts a test record and then runs COMMIT. The inserted row is saved and remains in the table.

### ROLLBACK

The second transaction inserts a temporary row and then runs ROLLBACK. That insert is cancelled, so the temporary row does not appear in the final SELECT result.

### Why transactions are useful

A transaction groups related database changes into one unit. COMMIT saves the changes, while ROLLBACK cancels changes made in the current transaction. This helps keep data consistent when an operation does not finish as expected.
