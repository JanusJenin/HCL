package com.janus.exam.auth.dto;

/**
 * Authentication response containing the signed JWT Bearer token and user summary.
 */
public record AuthResponse(
        String accessToken,
        String tokenType,
        long expiresInMs,
        UserSummaryResponse user
) {
}
