package com.janus.exam.result.dto;

/**
 * Immutable holder for a downloadable UTF-8 CSV report.
 */
public record CsvExportFile(
        String filename,
        byte[] content
) {
}
