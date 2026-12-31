package com.janus.exam.user.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.janus.exam.user.entity.RoleName;
import java.time.Instant;

/**
 * Safe administrative view of a user's email verification state and latest active OTP metadata.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record UserVerificationStatusResponse(
        Long userId,
        String email,
        String fullName,
        RoleName role,
        boolean enabled,
        boolean emailVerified,
        Instant emailVerifiedAt,
        boolean hasActiveOtp,
        Instant otpExpiresAt,
        Instant latestOtpCreatedAt
) {
}
