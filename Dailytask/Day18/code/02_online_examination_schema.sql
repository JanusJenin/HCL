-- Day 18: Project ER design for the Online Examination Platform (JFS-03).
-- Database: MySQL 8.x
-- Run this script in a fresh database.

CREATE DATABASE IF NOT EXISTS online_examination;
USE online_examination;

CREATE TABLE app_user (
    user_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    user_role VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_user_role
        CHECK (user_role IN ('ADMIN', 'FACULTY', 'STUDENT'))
);

CREATE TABLE tag (
    tag_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    tag_name VARCHAR(60) NOT NULL UNIQUE
);

CREATE TABLE question (
    question_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    created_by BIGINT NOT NULL,
    question_text TEXT NOT NULL,
    question_type VARCHAR(20) NOT NULL,
    marks DECIMAL(6, 2) NOT NULL DEFAULT 1.00,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_question_creator
        FOREIGN KEY (created_by) REFERENCES app_user(user_id),
    CONSTRAINT chk_question_type
        CHECK (question_type IN ('MCQ', 'MULTI_SELECT', 'TRUE_FALSE')),
    CONSTRAINT chk_question_marks CHECK (marks > 0)
);

CREATE TABLE question_option (
    option_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    question_id BIGINT NOT NULL,
    option_text VARCHAR(500) NOT NULL,
    is_correct BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_option_question
        FOREIGN KEY (question_id) REFERENCES question(question_id)
        ON DELETE CASCADE,
    CONSTRAINT uq_question_option UNIQUE (question_id, option_id)
);

CREATE TABLE question_tag (
    question_id BIGINT NOT NULL,
    tag_id BIGINT NOT NULL,
    PRIMARY KEY (question_id, tag_id),
    CONSTRAINT fk_question_tag_question
        FOREIGN KEY (question_id) REFERENCES question(question_id)
        ON DELETE CASCADE,
    CONSTRAINT fk_question_tag_tag
        FOREIGN KEY (tag_id) REFERENCES tag(tag_id)
        ON DELETE CASCADE
);

CREATE TABLE exam_test (
    test_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    created_by BIGINT NOT NULL,
    title VARCHAR(160) NOT NULL,
    duration_minutes SMALLINT NOT NULL,
    available_from DATETIME NOT NULL,
    available_until DATETIME NOT NULL,
    test_status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    CONSTRAINT fk_test_creator
        FOREIGN KEY (created_by) REFERENCES app_user(user_id),
    CONSTRAINT chk_test_duration CHECK (duration_minutes > 0),
    CONSTRAINT chk_test_window CHECK (available_until > available_from),
    CONSTRAINT chk_test_status
        CHECK (test_status IN ('DRAFT', 'PUBLISHED', 'CLOSED'))
);

CREATE TABLE test_section (
    section_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    test_id BIGINT NOT NULL,
    section_name VARCHAR(100) NOT NULL,
    display_order SMALLINT NOT NULL,
    CONSTRAINT fk_section_test
        FOREIGN KEY (test_id) REFERENCES exam_test(test_id)
        ON DELETE CASCADE,
    CONSTRAINT uq_test_section_order UNIQUE (test_id, display_order)
);

CREATE TABLE test_assignment (
    assignment_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    test_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    assigned_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_assignment_test
        FOREIGN KEY (test_id) REFERENCES exam_test(test_id)
        ON DELETE CASCADE,
    CONSTRAINT fk_assignment_student
        FOREIGN KEY (student_id) REFERENCES app_user(user_id),
    CONSTRAINT uq_test_student UNIQUE (test_id, student_id)
);

CREATE TABLE attempt (
    attempt_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    assignment_id BIGINT NOT NULL,
    started_at DATETIME NOT NULL,
    submitted_at DATETIME NULL,
    attempt_status VARCHAR(20) NOT NULL DEFAULT 'IN_PROGRESS',
    CONSTRAINT fk_attempt_assignment
        FOREIGN KEY (assignment_id) REFERENCES test_assignment(assignment_id),
    CONSTRAINT chk_attempt_status
        CHECK (attempt_status IN ('IN_PROGRESS', 'SUBMITTED', 'AUTO_SUBMITTED'))
);

CREATE TABLE attempt_answer (
    answer_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    attempt_id BIGINT NOT NULL,
    question_id BIGINT NOT NULL,
    selected_option_id BIGINT NULL,
    answer_text TEXT NULL,
    answered_at DATETIME NULL,
    CONSTRAINT fk_answer_attempt
        FOREIGN KEY (attempt_id) REFERENCES attempt(attempt_id)
        ON DELETE CASCADE,
    CONSTRAINT fk_answer_question
        FOREIGN KEY (question_id) REFERENCES question(question_id),
    CONSTRAINT fk_answer_option
        FOREIGN KEY (selected_option_id) REFERENCES question_option(option_id),
    CONSTRAINT uq_attempt_question UNIQUE (attempt_id, question_id)
);

CREATE TABLE exam_result (
    result_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    attempt_id BIGINT NOT NULL UNIQUE,
    total_marks DECIMAL(8, 2) NOT NULL,
    marks_obtained DECIMAL(8, 2) NOT NULL,
    published_at DATETIME NULL,
    CONSTRAINT fk_result_attempt
        FOREIGN KEY (attempt_id) REFERENCES attempt(attempt_id),
    CONSTRAINT chk_result_marks
        CHECK (marks_obtained >= 0 AND total_marks >= marks_obtained)
);

CREATE INDEX idx_question_creator ON question(created_by);
CREATE INDEX idx_test_status_window
    ON exam_test(test_status, available_from, available_until);
CREATE INDEX idx_assignment_student ON test_assignment(student_id);
CREATE INDEX idx_attempt_status ON attempt(attempt_status);
CREATE INDEX idx_answer_question ON attempt_answer(question_id);

-- A section-question junction is included to support multiple questions per section
-- and reuse of a question in more than one test section.
CREATE TABLE section_question (
    section_id BIGINT NOT NULL,
    question_id BIGINT NOT NULL,
    display_order SMALLINT NOT NULL,
    PRIMARY KEY (section_id, question_id),
    CONSTRAINT fk_section_question_section
        FOREIGN KEY (section_id) REFERENCES test_section(section_id)
        ON DELETE CASCADE,
    CONSTRAINT fk_section_question_question
        FOREIGN KEY (question_id) REFERENCES question(question_id),
    CONSTRAINT uq_section_question_order UNIQUE (section_id, display_order)
);
