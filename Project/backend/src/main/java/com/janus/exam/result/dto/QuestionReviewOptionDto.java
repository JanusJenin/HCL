package com.janus.exam.result.dto;

/**
 * Option details shown in faculty evaluation views and post-publication student answer reviews.
 */
public record QuestionReviewOptionDto(
        Long id,
        String optionText,
        boolean correct,
        boolean selected,
        int displayOrder
) {
}
