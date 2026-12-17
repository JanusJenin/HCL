-- Phase 19: Email OTP verification columns and OTP audit/verification store

ALTER TABLE app_user ADD COLUMN email_verified BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE app_user ADD COLUMN email_verified_at DATETIME(6) NULL;

-- Preserve login access for existing ADMIN accounts (bootstrap/admin-created) without locking them out.
-- Existing FACULTY and STUDENT accounts keep email_verified = FALSE unless verified by OTP or approved by Admin.
UPDATE app_user
SET email_verified = TRUE,
    email_verified_at = CURRENT_TIMESTAMP(6)
WHERE role_id IN (SELECT id FROM role WHERE name = 'ADMIN');

CREATE TABLE email_verification_otp (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    otp_hash VARCHAR(255) NOT NULL,
    purpose VARCHAR(40) NOT NULL,
    expires_at DATETIME(6) NOT NULL,
    attempts INT NOT NULL DEFAULT 0,
    max_attempts INT NOT NULL DEFAULT 5,
    consumed BOOLEAN NOT NULL DEFAULT FALSE,
    consumed_at DATETIME(6) NULL,
    invalidated BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME(6) NOT NULL,
    CONSTRAINT pk_email_verification_otp PRIMARY KEY (id),
    CONSTRAINT fk_email_verification_otp_user FOREIGN KEY (user_id) REFERENCES app_user (id)
);

CREATE INDEX idx_email_otp_user_active ON email_verification_otp (user_id, consumed, invalidated, created_at);
