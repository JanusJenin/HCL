package com.janus.exam.auth.dto;

import com.janus.exam.user.entity.RoleName;

/**
 * Compact summary of an authenticated user returned alongside JWT tokens.
 */
public record UserSummaryResponse(
        Long id,
        String email,
        String fullName,
        RoleName role,
        boolean enabled,
        boolean emailVerified
) {
}
