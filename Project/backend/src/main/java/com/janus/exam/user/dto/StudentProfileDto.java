package com.janus.exam.user.dto;

/**
 * Student-specific profile details embedded inside UserProfileResponse.
 */
public record StudentProfileDto(
        Long studentId,
        String rollNumber,
        Long batchId,
        String batchCode,
        String batchName,
        Integer semester
) {
}
