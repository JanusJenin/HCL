# Day 18 - Relational Database Concepts

## Objective
Understand relational database design, keys, relationships, normalization from 1NF to 3NF, and the difference between relational and NoSQL databases.

## Folder structure
```text
Day18/
├── code/
│   ├── 01_normalization_workshop.sql
│   ├── 02_online_examination_schema.sql
│   └── 03_relationship_queries.sql
├── output/
│   ├── normalization-workshop-output.txt
│   └── project-database-design.txt
├── PROJECT-REVIEW.md
└── README.md
```

## Exercise 1 - Normalize the college registration sheet
The flat sheet repeats student, course and faculty details for every registration. The scripts split these details into:
- `student`: one row per student.
- `faculty`: one row per faculty member.
- `course`: one row per course.
- `course_offering`: course, faculty, term and fee for a specific offering.
- `registration`: the link between a student and an offering.

This design removes repeating groups (1NF), partial dependencies (2NF) and transitive dependencies (3NF).

## Exercise 2 - Project ER design
The project schema is based on the repository's Online Examination Platform (JFS-03). It includes users, questions, options, tags, tests, sections, assignments, attempts, answers and results. Junction tables represent many-to-many relationships.

## How to run
1. Install MySQL 8.x and start the MySQL server.
2. Open MySQL Workbench or a MySQL terminal.
3. Run `code/01_normalization_workshop.sql`.
4. Run `code/02_online_examination_schema.sql`.
5. Run `code/03_relationship_queries.sql` after the project schema has been created.

The first script creates the `college_registration_lab` database. The second creates the separate `online_examination` database.

## Key concepts
- **Primary key:** uniquely identifies a row.
- **Candidate key:** a minimal column set that can uniquely identify a row; `app_user.email` is a candidate key.
- **Foreign key:** references a key in another table.
- **1:1:** one row is associated with at most one row on the other side.
- **1:N:** one parent can have many child rows.
- **M:N:** represented using a junction table.
- **RDBMS vs NoSQL:** relational databases suit structured data, constraints and joins; NoSQL is useful for flexible or document-oriented data and specific scale/access patterns.

## Submission checklist
- [x] Normalized schema and sample data.
- [x] Project database schema with keys and relationships.
- [x] Join queries and sample result notes.
- [x] Relationship/cardinality documentation.
- [ ] Run the scripts in MySQL Workbench and capture your own screenshots.
