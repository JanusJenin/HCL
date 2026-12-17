package com.janus.exam.auth.dto;

import com.janus.exam.user.entity.RoleName;

/**
 * Outcome returned after verifying an email address with an OTP.
 */
public record VerifyEmailResponse(
        String email,
        RoleName role,
        boolean emailVerified,
        boolean enabled,
        String message
) {
}
