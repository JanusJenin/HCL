package com.janus.exam.test.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * Response DTO representing a section and its mapped questions inside a Test.
 */
public record TestSectionResponse(
        Long id,
        String title,
        String description,
        int displayOrder,
        BigDecimal sectionMarks,
        BigDecimal configuredQuestionsMarks,
        int questionCount,
        List<TestQuestionResponse> questions
) {
}
