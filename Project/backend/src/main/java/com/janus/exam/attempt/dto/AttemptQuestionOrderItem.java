package com.janus.exam.attempt.dto;

import java.util.List;

/**
 * Persisted inside Attempt.questionOrderJson so question and option order stays identical across refreshes.
 */
public record AttemptQuestionOrderItem(
        Long testQuestionId,
        Long sectionId,
        List<Long> optionIds
) {
}
