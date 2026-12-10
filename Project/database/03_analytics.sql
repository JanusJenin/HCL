USE online_examination;

SELECT u.user_id, u.full_name, r.total_score, r.maximum_marks,
       r.percentage, r.grade, r.published_at
FROM exam_result r
JOIN exam_attempt a ON a.attempt_id = r.attempt_id
JOIN app_user u ON u.user_id = a.student_id
WHERE r.published_at IS NOT NULL
ORDER BY r.percentage DESC, u.full_name;

SELECT u.user_id, u.full_name, u.email
FROM app_user u
JOIN test_assignment ta ON ta.batch_code = u.batch_code
LEFT JOIN exam_attempt a
       ON a.student_id = u.user_id AND a.test_id = ta.test_id
WHERE u.role = 'STUDENT' AND ta.test_id = 101 AND a.attempt_id IS NULL
ORDER BY u.full_name;

SELECT question_type, difficulty, COUNT(*) AS question_count,
       AVG(marks) AS average_marks
FROM question
GROUP BY question_type, difficulty
HAVING COUNT(*) >= 1
ORDER BY question_type, difficulty;

SELECT q.question_id, q.question_text,
       GROUP_CONCAT(t.tag_name ORDER BY t.tag_name SEPARATOR ', ') AS tags
FROM question q
LEFT JOIN question_tag qt ON qt.question_id = q.question_id
LEFT JOIN tag t ON t.tag_id = qt.tag_id
GROUP BY q.question_id, q.question_text
ORDER BY q.question_id;

SELECT u.user_id, u.full_name, ta.test_id,
       COUNT(a.attempt_id) AS attempt_count
FROM test_assignment ta
JOIN app_user u ON u.batch_code = ta.batch_code AND u.role = 'STUDENT'
LEFT JOIN exam_attempt a
       ON a.test_id = ta.test_id AND a.student_id = u.user_id
GROUP BY u.user_id, u.full_name, ta.test_id
ORDER BY u.full_name;

CREATE OR REPLACE VIEW published_result_summary AS
SELECT r.result_id, a.test_id, a.student_id, u.full_name,
       r.total_score, r.maximum_marks, r.percentage, r.grade, r.published_at
FROM exam_result r
JOIN exam_attempt a ON a.attempt_id = r.attempt_id
JOIN app_user u ON u.user_id = a.student_id
WHERE r.published_at IS NOT NULL;

SELECT * FROM published_result_summary ORDER BY percentage DESC;
