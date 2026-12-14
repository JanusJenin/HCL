USE online_examination;

-- Spring Data JPA stores the domain snapshots in these tables.
-- The application also creates or updates them through Hibernate ddl-auto=update.
CREATE TABLE IF NOT EXISTS exam_test_store (
    id BIGINT PRIMARY KEY,
    payload LONGTEXT NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS exam_attempt_store (
    id BIGINT PRIMARY KEY,
    payload LONGTEXT NOT NULL
) ENGINE=InnoDB;

-- Ensure existing installations also use LONGTEXT for complete attempt snapshots.
ALTER TABLE exam_attempt_store
    MODIFY COLUMN payload LONGTEXT NOT NULL;
