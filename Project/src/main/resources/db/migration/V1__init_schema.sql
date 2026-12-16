-- Phase 2: Initial Relational Schema for JFS-03 Online Examination & Assessment Platform
-- 16 Tables: role, app_user, batch, student, faculty, question, option, tag, question_tag,
--            test, test_section, test_question, test_assignment, attempt, attempt_answer, result

CREATE TABLE role (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(30) NOT NULL,
    description VARCHAR(255),
    created_at DATETIME(6) NOT NULL,
    CONSTRAINT pk_role PRIMARY KEY (id),
    CONSTRAINT uk_role_name UNIQUE (name)
);

CREATE TABLE app_user (
    id BIGINT NOT NULL AUTO_INCREMENT,
    email VARCHAR(150) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(120) NOT NULL,
    phone VARCHAR(20),
    role_id BIGINT NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    token_version INT NOT NULL DEFAULT 0,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    CONSTRAINT pk_app_user PRIMARY KEY (id),
    CONSTRAINT uk_app_user_email UNIQUE (email),
    CONSTRAINT fk_app_user_role FOREIGN KEY (role_id) REFERENCES role (id)
);

CREATE INDEX idx_app_user_role_id ON app_user (role_id);

CREATE TABLE batch (
    id BIGINT NOT NULL AUTO_INCREMENT,
    code VARCHAR(40) NOT NULL,
    name VARCHAR(120) NOT NULL,
    department VARCHAR(100) NOT NULL,
    academic_year VARCHAR(20) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    CONSTRAINT pk_batch PRIMARY KEY (id),
    CONSTRAINT uk_batch_code UNIQUE (code)
);

CREATE TABLE student (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    roll_number VARCHAR(50) NOT NULL,
    batch_id BIGINT NOT NULL,
    semester INT,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    CONSTRAINT pk_student PRIMARY KEY (id),
    CONSTRAINT uk_student_user_id UNIQUE (user_id),
    CONSTRAINT uk_student_roll_number UNIQUE (roll_number),
    CONSTRAINT fk_student_user FOREIGN KEY (user_id) REFERENCES app_user (id),
    CONSTRAINT fk_student_batch FOREIGN KEY (batch_id) REFERENCES batch (id)
);

CREATE INDEX idx_student_batch_id ON student (batch_id);

CREATE TABLE faculty (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    employee_code VARCHAR(50) NOT NULL,
    department VARCHAR(100) NOT NULL,
    designation VARCHAR(100),
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    CONSTRAINT pk_faculty PRIMARY KEY (id),
    CONSTRAINT uk_faculty_user_id UNIQUE (user_id),
    CONSTRAINT uk_faculty_employee_code UNIQUE (employee_code),
    CONSTRAINT fk_faculty_user FOREIGN KEY (user_id) REFERENCES app_user (id)
);

CREATE TABLE question (
    id BIGINT NOT NULL AUTO_INCREMENT,
    title VARCHAR(255) NOT NULL,
    description TEXT NOT NULL,
    question_type VARCHAR(30) NOT NULL,
    subject VARCHAR(100) NOT NULL,
    topic VARCHAR(120) NOT NULL,
    difficulty VARCHAR(20) NOT NULL,
    marks DECIMAL(6, 2) NOT NULL,
    negative_marks DECIMAL(6, 2) NOT NULL DEFAULT 0.00,
    explanation TEXT,
    created_by BIGINT NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    CONSTRAINT pk_question PRIMARY KEY (id),
    CONSTRAINT fk_question_faculty FOREIGN KEY (created_by) REFERENCES faculty (id)
);

CREATE INDEX idx_question_subject_topic ON question (subject, topic);
CREATE INDEX idx_question_difficulty ON question (difficulty);
CREATE INDEX idx_question_type ON question (question_type);
CREATE INDEX idx_question_created_by ON question (created_by);

CREATE TABLE `option` (
    id BIGINT NOT NULL AUTO_INCREMENT,
    question_id BIGINT NOT NULL,
    option_text TEXT NOT NULL,
    is_correct BOOLEAN NOT NULL DEFAULT FALSE,
    display_order INT NOT NULL,
    CONSTRAINT pk_option PRIMARY KEY (id),
    CONSTRAINT uk_option_question_order UNIQUE (question_id, display_order),
    CONSTRAINT fk_option_question FOREIGN KEY (question_id) REFERENCES question (id) ON DELETE CASCADE
);

CREATE INDEX idx_option_question_id ON `option` (question_id);

CREATE TABLE tag (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(60) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    CONSTRAINT pk_tag PRIMARY KEY (id),
    CONSTRAINT uk_tag_name UNIQUE (name)
);

CREATE TABLE question_tag (
    question_id BIGINT NOT NULL,
    tag_id BIGINT NOT NULL,
    CONSTRAINT pk_question_tag PRIMARY KEY (question_id, tag_id),
    CONSTRAINT fk_question_tag_question FOREIGN KEY (question_id) REFERENCES question (id) ON DELETE CASCADE,
    CONSTRAINT fk_question_tag_tag FOREIGN KEY (tag_id) REFERENCES tag (id) ON DELETE CASCADE
);

CREATE INDEX idx_question_tag_tag_id ON question_tag (tag_id);

CREATE TABLE test (
    id BIGINT NOT NULL AUTO_INCREMENT,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    subject VARCHAR(100) NOT NULL,
    duration_minutes INT NOT NULL,
    start_time DATETIME(6) NOT NULL,
    end_time DATETIME(6) NOT NULL,
    total_marks DECIMAL(8, 2) NOT NULL,
    passing_marks DECIMAL(8, 2) NOT NULL,
    negative_marking_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    randomize_questions BOOLEAN NOT NULL DEFAULT FALSE,
    randomize_options BOOLEAN NOT NULL DEFAULT FALSE,
    status VARCHAR(30) NOT NULL,
    results_published BOOLEAN NOT NULL DEFAULT FALSE,
    results_published_at DATETIME(6),
    created_by BIGINT NOT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    CONSTRAINT pk_test PRIMARY KEY (id),
    CONSTRAINT fk_test_faculty FOREIGN KEY (created_by) REFERENCES faculty (id)
);

CREATE INDEX idx_test_status_window ON test (status, start_time, end_time);
CREATE INDEX idx_test_created_by ON test (created_by);

CREATE TABLE test_section (
    id BIGINT NOT NULL AUTO_INCREMENT,
    test_id BIGINT NOT NULL,
    title VARCHAR(150) NOT NULL,
    description TEXT,
    display_order INT NOT NULL,
    section_marks DECIMAL(8, 2) NOT NULL,
    CONSTRAINT pk_test_section PRIMARY KEY (id),
    CONSTRAINT uk_test_section_order UNIQUE (test_id, display_order),
    CONSTRAINT fk_test_section_test FOREIGN KEY (test_id) REFERENCES test (id) ON DELETE CASCADE
);

CREATE TABLE test_question (
    id BIGINT NOT NULL AUTO_INCREMENT,
    test_id BIGINT NOT NULL,
    section_id BIGINT NOT NULL,
    question_id BIGINT NOT NULL,
    marks DECIMAL(6, 2) NOT NULL,
    negative_marks DECIMAL(6, 2) NOT NULL DEFAULT 0.00,
    display_order INT NOT NULL,
    CONSTRAINT pk_test_question PRIMARY KEY (id),
    CONSTRAINT uk_test_question_unique UNIQUE (test_id, question_id),
    CONSTRAINT uk_test_question_section_order UNIQUE (section_id, display_order),
    CONSTRAINT fk_test_question_test FOREIGN KEY (test_id) REFERENCES test (id) ON DELETE CASCADE,
    CONSTRAINT fk_test_question_section FOREIGN KEY (section_id) REFERENCES test_section (id) ON DELETE CASCADE,
    CONSTRAINT fk_test_question_question FOREIGN KEY (question_id) REFERENCES question (id)
);

CREATE INDEX idx_test_question_section_id ON test_question (section_id);
CREATE INDEX idx_test_question_question_id ON test_question (question_id);

CREATE TABLE test_assignment (
    id BIGINT NOT NULL AUTO_INCREMENT,
    test_id BIGINT NOT NULL,
    batch_id BIGINT NOT NULL,
    assigned_by BIGINT NOT NULL,
    assigned_at DATETIME(6) NOT NULL,
    CONSTRAINT pk_test_assignment PRIMARY KEY (id),
    CONSTRAINT uk_test_assignment_test_batch UNIQUE (test_id, batch_id),
    CONSTRAINT fk_test_assignment_test FOREIGN KEY (test_id) REFERENCES test (id) ON DELETE CASCADE,
    CONSTRAINT fk_test_assignment_batch FOREIGN KEY (batch_id) REFERENCES batch (id),
    CONSTRAINT fk_test_assignment_faculty FOREIGN KEY (assigned_by) REFERENCES faculty (id)
);

CREATE INDEX idx_test_assignment_batch_id ON test_assignment (batch_id);

CREATE TABLE attempt (
    id BIGINT NOT NULL AUTO_INCREMENT,
    test_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    status VARCHAR(30) NOT NULL,
    started_at DATETIME(6) NOT NULL,
    expires_at DATETIME(6) NOT NULL,
    submitted_at DATETIME(6),
    last_saved_at DATETIME(6),
    question_order_json TEXT,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_attempt PRIMARY KEY (id),
    CONSTRAINT uk_attempt_test_student UNIQUE (test_id, student_id),
    CONSTRAINT fk_attempt_test FOREIGN KEY (test_id) REFERENCES test (id),
    CONSTRAINT fk_attempt_student FOREIGN KEY (student_id) REFERENCES student (id)
);

CREATE INDEX idx_attempt_status_expires ON attempt (status, expires_at);
CREATE INDEX idx_attempt_student_id ON attempt (student_id);

CREATE TABLE attempt_answer (
    id BIGINT NOT NULL AUTO_INCREMENT,
    attempt_id BIGINT NOT NULL,
    test_question_id BIGINT NOT NULL,
    selected_option_ids VARCHAR(500),
    marked_for_review BOOLEAN NOT NULL DEFAULT FALSE,
    is_correct BOOLEAN,
    marks_awarded DECIMAL(6, 2),
    saved_at DATETIME(6) NOT NULL,
    CONSTRAINT pk_attempt_answer PRIMARY KEY (id),
    CONSTRAINT uk_attempt_answer_unique UNIQUE (attempt_id, test_question_id),
    CONSTRAINT fk_attempt_answer_attempt FOREIGN KEY (attempt_id) REFERENCES attempt (id) ON DELETE CASCADE,
    CONSTRAINT fk_attempt_answer_test_question FOREIGN KEY (test_question_id) REFERENCES test_question (id)
);

CREATE INDEX idx_attempt_answer_attempt_id ON attempt_answer (attempt_id);

CREATE TABLE result (
    id BIGINT NOT NULL AUTO_INCREMENT,
    attempt_id BIGINT NOT NULL,
    test_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    total_questions INT NOT NULL,
    attempted_questions INT NOT NULL,
    correct_answers INT NOT NULL,
    incorrect_answers INT NOT NULL,
    unanswered_questions INT NOT NULL,
    obtained_marks DECIMAL(8, 2) NOT NULL,
    total_marks DECIMAL(8, 2) NOT NULL,
    percentage DECIMAL(5, 2) NOT NULL,
    passed BOOLEAN NOT NULL,
    evaluation_status VARCHAR(30) NOT NULL,
    published BOOLEAN NOT NULL DEFAULT FALSE,
    evaluated_at DATETIME(6),
    published_at DATETIME(6),
    CONSTRAINT pk_result PRIMARY KEY (id),
    CONSTRAINT uk_result_attempt_id UNIQUE (attempt_id),
    CONSTRAINT fk_result_attempt FOREIGN KEY (attempt_id) REFERENCES attempt (id),
    CONSTRAINT fk_result_test FOREIGN KEY (test_id) REFERENCES test (id),
    CONSTRAINT fk_result_student FOREIGN KEY (student_id) REFERENCES student (id)
);

CREATE INDEX idx_result_test_id ON result (test_id);
CREATE INDEX idx_result_student_id ON result (student_id);
CREATE INDEX idx_result_test_published ON result (test_id, published);
