package com.janus.exam.user.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.janus.exam.user.entity.RoleName;
import java.time.Instant;

/**
 * Safe user profile response DTO (never exposes passwordHash or tokenVersion).
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record UserProfileResponse(
        Long id,
        String email,
        String fullName,
        String phone,
        RoleName role,
        boolean enabled,
        boolean emailVerified,
        Instant emailVerifiedAt,
        Instant createdAt,
        StudentProfileDto studentProfile,
        FacultyProfileDto facultyProfile
) {
}
