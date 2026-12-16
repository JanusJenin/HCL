package com.janus.exam.attempt.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * Section-grouped student-safe questions for an Attempt.
 */
public record AttemptSectionQuestionsResponse(
        Long sectionId,
        String sectionTitle,
        String description,
        int displayOrder,
        BigDecimal sectionMarks,
        List<AttemptQuestionItemResponse> questions
) {
}
