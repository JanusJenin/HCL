package com.janus.exam.user.dto;

/**
 * Public read-only active batch option returned for student registration dropdowns.
 */
public record PublicBatchOptionDto(
        Long id,
        String code,
        String name,
        String department,
        String academicYear
) {
}
