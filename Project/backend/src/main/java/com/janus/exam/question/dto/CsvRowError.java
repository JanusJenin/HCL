package com.janus.exam.question.dto;

/**
 * Describes a single failed CSV row during bulk question import.
 */
public record CsvRowError(
        int rowNumber,
        String title,
        String message
) {
}
