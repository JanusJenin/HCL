package com.janus.exam.result.dto;

import java.time.Instant;
import java.util.List;

/**
 * Summary returned after publishing evaluated test results.
 */
public record PublishResultsResponse(
        Long testId,
        String testTitle,
        int publishedCount,
        int alreadyPublishedCount,
        Instant publishedAt,
        List<ResultSummaryResponse> publishedResults
) {
}
