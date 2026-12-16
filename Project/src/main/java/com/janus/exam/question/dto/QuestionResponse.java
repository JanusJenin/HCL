package com.janus.exam.question.dto;

import com.janus.exam.question.entity.DifficultyLevel;
import com.janus.exam.question.entity.QuestionType;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Set;

/**
 * Full question DTO returned only to ADMIN and FACULTY users.
 */
public record QuestionResponse(
        Long id,
        String title,
        String description,
        QuestionType questionType,
        String subject,
        String topic,
        DifficultyLevel difficulty,
        BigDecimal marks,
        BigDecimal negativeMarks,
        String explanation,
        String scoringSummary,
        boolean active,
        String createdByName,
        List<OptionResponse> options,
        Set<String> tags,
        Instant createdAt,
        Instant updatedAt
) {
}
