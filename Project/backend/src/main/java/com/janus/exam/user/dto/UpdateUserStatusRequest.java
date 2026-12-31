package com.janus.exam.user.dto;

import jakarta.validation.constraints.NotNull;

/**
 * Admin request payload to enable or disable an account.
 */
public record UpdateUserStatusRequest(
        @NotNull(message = "Enabled status is required")
        Boolean enabled
) {
}
