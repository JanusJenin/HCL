package com.janus.exam.user.dto;

/**
 * Faculty-specific profile details embedded inside UserProfileResponse.
 */
public record FacultyProfileDto(
        Long facultyId,
        String employeeCode,
        String department,
        String designation
) {
}
