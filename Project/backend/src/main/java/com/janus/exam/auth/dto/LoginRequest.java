package com.janus.exam.auth.dto;

import com.janus.exam.user.entity.RoleName;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Request payload for user login, optionally scoped to an expected login portal role.
 */
public record LoginRequest(
        @NotBlank(message = "Email is required")
        @Email(message = "Email must be valid")
        String email,

        @NotBlank(message = "Password is required")
        String password,

        RoleName expectedRole
) {
    public LoginRequest(String email, String password) {
        this(email, password, null);
    }
}
