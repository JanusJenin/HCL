package com.janus.exam.auth.service;

import com.janus.exam.auth.entity.VerificationPurpose;

/**
 * Sends transactional verification emails without exposing OTPs or credentials.
 */
public interface EmailService {

    boolean isConfigured();

    void assertConfigured();

    void sendVerificationOtpEmail(
            String recipientEmail,
            String recipientName,
            String otpCode,
            VerificationPurpose purpose,
            long expirySeconds
    );
}
