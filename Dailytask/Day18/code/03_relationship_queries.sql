-- Day 18: Relationship and join practice for the Online Examination Platform.
USE online_examination;

-- 1:N: one faculty user can create many questions.
SELECT
    u.full_name AS faculty_name,
    COUNT(q.question_id) AS question_count
FROM app_user AS u
LEFT JOIN question AS q ON q.created_by = u.user_id
WHERE u.user_role = 'FACULTY'
GROUP BY u.user_id, u.full_name;

-- M:N: questions can have many tags and tags can describe many questions.
SELECT
    q.question_id,
    q.question_text,
    GROUP_CONCAT(t.tag_name ORDER BY t.tag_name SEPARATOR ', ') AS tags
FROM question AS q
LEFT JOIN question_tag AS qt ON qt.question_id = q.question_id
LEFT JOIN tag AS t ON t.tag_id = qt.tag_id
GROUP BY q.question_id, q.question_text;

-- Student progress: assignment, attempt and result in one report.
SELECT
    student.full_name AS student_name,
    test.title AS test_title,
    a.attempt_status,
    result.marks_obtained,
    result.total_marks
FROM test_assignment AS assignment
JOIN app_user AS student ON student.user_id = assignment.student_id
JOIN exam_test AS test ON test.test_id = assignment.test_id
LEFT JOIN attempt AS a ON a.assignment_id = assignment.assignment_id
LEFT JOIN exam_result AS result ON result.attempt_id = a.attempt_id
ORDER BY student.full_name, test.title;

-- Relationship summary:
-- app_user 1:N question (faculty creates questions)
-- app_user 1:N exam_test (faculty creates tests)
-- exam_test 1:N test_section
-- exam_test 1:N test_assignment
-- test_section M:N question through section_question
-- question M:N tag through question_tag
-- test_assignment 1:N attempt
-- attempt 1:N attempt_answer
-- attempt 1:0..1 exam_result
-- question 1:N question_option
