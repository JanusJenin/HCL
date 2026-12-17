package com.janus.exam.auth.entity;

/**
 * Supported verification purposes for email OTP tokens.
 */
public enum VerificationPurpose {
    STUDENT_REGISTRATION,
    FACULTY_VERIFICATION,
    ADMIN_RESEND
}
