package com.janus.exam.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request payload for changing the authenticated user's password.
 */
public record ChangePasswordRequest(
        @NotBlank(message = "Current password is required")
        String currentPassword,

        @NotBlank(message = "New password is required")
        @Size(min = 8, max = 100, message = "New password must be between 8 and 100 characters")
        String newPassword,

        @Size(max = 100, message = "Confirmation password must not exceed 100 characters")
        String confirmNewPassword
) {
    public ChangePasswordRequest(String currentPassword, String newPassword) {
        this(currentPassword, newPassword, null);
    }
}
