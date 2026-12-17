package com.janus.exam.question.dto;

/**
 * Student-facing option DTO that intentionally omits the correctness flag (NFR-P4).
 */
public record StudentOptionResponse(
        Long id,
        String optionText,
        int displayOrder
) {
}
