package com.janus.exam.question.dto;

/**
 * Faculty/Admin option DTO including correctness flag.
 */
public record OptionResponse(
        Long id,
        String optionText,
        boolean correct,
        int displayOrder
) {
}
