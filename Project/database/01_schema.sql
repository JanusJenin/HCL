CREATE DATABASE IF NOT EXISTS online_examination;
USE online_examination;

CREATE TABLE app_user (
    user_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(160) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('ADMIN', 'FACULTY', 'STUDENT') NOT NULL,
    batch_code VARCHAR(40),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE question (
    question_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    question_text TEXT NOT NULL,
    question_type ENUM('MCQ', 'MULTI_SELECT', 'TRUE_FALSE') NOT NULL,
    difficulty TINYINT NOT NULL CHECK (difficulty BETWEEN 1 AND 5),
    marks DECIMAL(6,2) NOT NULL CHECK (marks > 0),
    created_by BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_question_faculty FOREIGN KEY (created_by) REFERENCES app_user(user_id)
) ENGINE=InnoDB;

CREATE TABLE question_option (
    option_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    question_id BIGINT NOT NULL,
    option_text VARCHAR(500) NOT NULL,
    is_correct BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_option_question FOREIGN KEY (question_id)
        REFERENCES question(question_id) ON DELETE CASCADE,
    CONSTRAINT uq_question_option UNIQUE (question_id, option_text)
) ENGINE=InnoDB;

CREATE TABLE tag (
    tag_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    tag_name VARCHAR(80) NOT NULL UNIQUE
) ENGINE=InnoDB;

CREATE TABLE question_tag (
    question_id BIGINT NOT NULL,
    tag_id BIGINT NOT NULL,
    PRIMARY KEY (question_id, tag_id),
    FOREIGN KEY (question_id) REFERENCES question(question_id) ON DELETE CASCADE,
    FOREIGN KEY (tag_id) REFERENCES tag(tag_id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE exam_test (
    test_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(160) NOT NULL,
    batch_code VARCHAR(40) NOT NULL,
    created_by BIGINT NOT NULL,
    opens_at DATETIME NOT NULL,
    closes_at DATETIME NOT NULL,
    negative_mark DECIMAL(5,2) NOT NULL DEFAULT 0 CHECK (negative_mark >= 0),
    status ENUM('DRAFT', 'PUBLISHED', 'CLOSED') NOT NULL DEFAULT 'DRAFT',
    FOREIGN KEY (created_by) REFERENCES app_user(user_id),
    CHECK (closes_at > opens_at)
) ENGINE=InnoDB;

CREATE TABLE test_section (
    section_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    test_id BIGINT NOT NULL,
    title VARCHAR(120) NOT NULL,
    duration_minutes INT NOT NULL CHECK (duration_minutes > 0),
    section_order INT NOT NULL,
    FOREIGN KEY (test_id) REFERENCES exam_test(test_id) ON DELETE CASCADE,
    UNIQUE (test_id, section_order)
) ENGINE=InnoDB;

CREATE TABLE test_question (
    section_id BIGINT NOT NULL,
    question_id BIGINT NOT NULL,
    question_order INT NOT NULL,
    PRIMARY KEY (section_id, question_id),
    UNIQUE (section_id, question_order),
    FOREIGN KEY (section_id) REFERENCES test_section(section_id) ON DELETE CASCADE,
    FOREIGN KEY (question_id) REFERENCES question(question_id)
) ENGINE=InnoDB;

CREATE TABLE test_assignment (
    assignment_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    test_id BIGINT NOT NULL,
    batch_code VARCHAR(40) NOT NULL,
    assigned_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (test_id) REFERENCES exam_test(test_id) ON DELETE CASCADE,
    UNIQUE (test_id, batch_code)
) ENGINE=InnoDB;

CREATE TABLE exam_attempt (
    attempt_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    test_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    started_at DATETIME NOT NULL,
    deadline_at DATETIME NOT NULL,
    submitted_at DATETIME,
    status ENUM('IN_PROGRESS', 'SUBMITTED', 'AUTO_SUBMITTED') NOT NULL DEFAULT 'IN_PROGRESS',
    question_order JSON NOT NULL,
    FOREIGN KEY (test_id) REFERENCES exam_test(test_id),
    FOREIGN KEY (student_id) REFERENCES app_user(user_id),
    CHECK (deadline_at > started_at),
    INDEX idx_attempt_student_test (student_id, test_id),
    INDEX idx_attempt_deadline_status (status, deadline_at)
) ENGINE=InnoDB;

CREATE TABLE attempt_answer (
    attempt_id BIGINT NOT NULL,
    question_id BIGINT NOT NULL,
    selected_options JSON NOT NULL,
    saved_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (attempt_id, question_id),
    FOREIGN KEY (attempt_id) REFERENCES exam_attempt(attempt_id) ON DELETE CASCADE,
    FOREIGN KEY (question_id) REFERENCES question(question_id)
) ENGINE=InnoDB;

CREATE TABLE exam_result (
    result_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    attempt_id BIGINT NOT NULL UNIQUE,
    total_score DECIMAL(8,2) NOT NULL,
    maximum_marks DECIMAL(8,2) NOT NULL,
    percentage DECIMAL(6,2) NOT NULL,
    grade VARCHAR(30) NOT NULL,
    published_at DATETIME,
    FOREIGN KEY (attempt_id) REFERENCES exam_attempt(attempt_id)
) ENGINE=InnoDB;

CREATE INDEX idx_question_type_difficulty ON question(question_type, difficulty);
CREATE INDEX idx_test_batch_window ON exam_test(batch_code, status, opens_at, closes_at);
CREATE INDEX idx_question_text_prefix ON question(question_text(100));
