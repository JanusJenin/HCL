package com.janus.exam.user.dto;

import jakarta.validation.constraints.NotNull;

/**
 * Admin request payload to explicitly mark an existing account's email as verified or pending.
 */
public record AdminVerificationUpdateRequest(
        @NotNull(message = "verified flag is required")
        Boolean verified
) {
}
