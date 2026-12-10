USE online_examination;

INSERT INTO app_user (user_id, full_name, email, password_hash, role, batch_code) VALUES
(1, 'Platform Admin', 'admin@example.com', 'REPLACE_WITH_HASH', 'ADMIN', NULL),
(2, 'Faculty One', 'faculty@example.com', 'REPLACE_WITH_HASH', 'FACULTY', NULL),
(101, 'Arun Kumar', 'arun@example.com', 'REPLACE_WITH_HASH', 'STUDENT', 'BIT-2027'),
(102, 'Bala Devi', 'bala@example.com', 'REPLACE_WITH_HASH', 'STUDENT', 'BIT-2027'),
(103, 'Charan Raj', 'charan@example.com', 'REPLACE_WITH_HASH', 'STUDENT', 'BIT-2027'),
(104, 'Divya S', 'divya@example.com', 'REPLACE_WITH_HASH', 'STUDENT', 'BIT-2027'),
(105, 'Elakkiya M', 'elakkiya@example.com', 'REPLACE_WITH_HASH', 'STUDENT', 'BIT-2027');

INSERT INTO tag (tag_id, tag_name) VALUES
(1, 'java'), (2, 'sql'), (3, 'collections'), (4, 'database-design');

INSERT INTO question (question_id, question_text, question_type, difficulty, marks, created_by) VALUES
(1, 'Which Java feature creates immutable data carriers?', 'MCQ', 2, 2, 2),
(2, 'Which are Java collection interfaces?', 'MULTI_SELECT', 3, 3, 2),
(3, 'A sealed interface restricts its permitted implementations.', 'TRUE_FALSE', 2, 2, 2),
(4, 'Which SQL clause filters groups?', 'MCQ', 2, 2, 2),
(5, 'Which statements about primary keys are correct?', 'MULTI_SELECT', 4, 3, 2),
(6, 'A foreign key can reference a primary key in another table.', 'TRUE_FALSE', 1, 1, 2);

INSERT INTO question_option (question_id, option_text, is_correct) VALUES
(1, 'Interface', FALSE), (1, 'Record', TRUE), (1, 'Thread', FALSE), (1, 'Package', FALSE),
(2, 'List', TRUE), (2, 'ArrayList', FALSE), (2, 'Set', TRUE), (2, 'HashMap', FALSE),
(3, 'True', TRUE), (3, 'False', FALSE),
(4, 'WHERE', FALSE), (4, 'ORDER BY', FALSE), (4, 'HAVING', TRUE), (4, 'LIMIT', FALSE),
(5, 'A primary key is unique', TRUE), (5, 'A primary key can be NULL', FALSE),
(5, 'A table has one primary key constraint', TRUE), (5, 'A primary key identifies a row', TRUE),
(6, 'True', TRUE), (6, 'False', FALSE);

INSERT INTO question_tag (question_id, tag_id) VALUES
(1, 1), (2, 1), (2, 3), (3, 1), (4, 2), (5, 4), (6, 4);

INSERT INTO exam_test (test_id, title, batch_code, created_by, opens_at, closes_at, negative_mark, status) VALUES
(101, 'Java and SQL Assessment', 'BIT-2027', 2,
 DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_ADD(NOW(), INTERVAL 7 DAY), 1, 'PUBLISHED');

INSERT INTO test_section (section_id, test_id, title, duration_minutes, section_order) VALUES
(11, 101, 'Java Fundamentals', 15, 1),
(12, 101, 'SQL and Database', 15, 2);

INSERT INTO test_question (section_id, question_id, question_order) VALUES
(11, 1, 1), (11, 2, 2), (11, 3, 3),
(12, 4, 1), (12, 5, 2), (12, 6, 3);

INSERT INTO test_assignment (test_id, batch_code) VALUES (101, 'BIT-2027');
