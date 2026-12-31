package com.janus.exam.auth.dto;

import com.janus.exam.user.entity.RoleName;

/**
 * Safe registration response returned after creating an unverified student account and sending an OTP email.
 * Never exposes JWT tokens or OTP codes before email verification.
 */
public record RegisterStudentResponse(
        String email,
        String fullName,
        RoleName role,
        boolean emailVerified,
        boolean verificationRequired,
        long otpExpiresInSeconds,
        long resendCooldownSeconds,
        String message
) {
}
