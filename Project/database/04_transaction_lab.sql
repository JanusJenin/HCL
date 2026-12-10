USE online_examination;

START TRANSACTION;
UPDATE exam_test
SET status = 'PUBLISHED'
WHERE test_id = 101 AND status = 'DRAFT';
COMMIT;

START TRANSACTION;
UPDATE exam_test
SET title = 'Temporary Test Title'
WHERE test_id = 101;
SELECT test_id, title FROM exam_test WHERE test_id = 101;
ROLLBACK;
SELECT test_id, title FROM exam_test WHERE test_id = 101;

-- Run in a dedicated session and release the lock with COMMIT or ROLLBACK.
START TRANSACTION;
SELECT attempt_id, status
FROM exam_attempt
WHERE attempt_id = 5001
FOR UPDATE;
ROLLBACK;
