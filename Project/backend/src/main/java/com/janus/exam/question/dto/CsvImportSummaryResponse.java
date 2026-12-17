package com.janus.exam.question.dto;

import java.util.List;

/**
 * Summary returned after bulk CSV question import.
 */
public record CsvImportSummaryResponse(
        int totalRows,
        int importedCount,
        int failedCount,
        List<Long> importedQuestionIds,
        List<CsvRowError> errors
) {
}
