-- Phase 2: Seed core platform roles safely
INSERT INTO role (name, description, created_at)
VALUES
    ('ADMIN', 'Platform administrator with full user and system management access', CURRENT_TIMESTAMP(6)),
    ('FACULTY', 'Faculty member who manages questions, tests, evaluations, and analytics', CURRENT_TIMESTAMP(6)),
    ('STUDENT', 'Student who attends assigned examinations and views published results', CURRENT_TIMESTAMP(6));
