package com.janus.exam.result.dto;

import java.math.BigDecimal;

/**
 * Aggregated performance metrics for one section of a test across evaluated attempts.
 */
public record SectionAnalyticsDto(
        Long sectionId,
        String sectionTitle,
        int displayOrder,
        int questionCount,
        BigDecimal maxMarks,
        BigDecimal averageObtainedMarks,
        BigDecimal highestObtainedMarks,
        BigDecimal lowestObtainedMarks,
        BigDecimal performancePercentage,
        int evaluatedAttempts
) {
}
