-- Phase 6: Allow test_assignment to target either a batch or an individual student
ALTER TABLE test_assignment
    MODIFY COLUMN batch_id BIGINT NULL;

ALTER TABLE test_assignment
    ADD COLUMN student_id BIGINT NULL;

ALTER TABLE test_assignment
    ADD CONSTRAINT fk_test_assignment_student FOREIGN KEY (student_id) REFERENCES student (id);

ALTER TABLE test_assignment
    ADD CONSTRAINT uk_test_assignment_test_student UNIQUE (test_id, student_id);

CREATE INDEX idx_test_assignment_student_id ON test_assignment (student_id);
