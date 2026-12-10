package com.janus.exam.model;

import java.util.Objects;

public record AppUser(long id, String name, String email, UserRole role, String batch) {
    public AppUser {
        if (id <= 0) {
            throw new IllegalArgumentException("User ID must be positive.");
        }
        name = Objects.requireNonNull(name, "Name is required.").strip();
        email = Objects.requireNonNull(email, "Email is required.").strip().toLowerCase();
        Objects.requireNonNull(role, "Role is required.");
        if (name.isBlank() || !email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new IllegalArgumentException("Enter a valid name and email.");
        }
        batch = batch == null ? "" : batch.strip();
    }
}
