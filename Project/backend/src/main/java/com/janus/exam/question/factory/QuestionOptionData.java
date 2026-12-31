package com.janus.exam.question.factory;

import com.janus.exam.common.exception.BadRequestException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Immutable domain representation of an option belonging to a Question.
 */
public record QuestionOptionData(
        Long id,
        String optionText,
        boolean correct,
        int displayOrder
) {

    public static void validateDistinctNonBlank(List<QuestionOptionData> options) {
        Set<String> seenTexts = new HashSet<>();
        Set<Integer> seenOrders = new HashSet<>();
        for (QuestionOptionData option : options) {
            if (option.optionText() == null || option.optionText().isBlank()) {
                throw new BadRequestException("Option text must not be blank");
            }
            String normalized = option.optionText().trim().toLowerCase();
            if (!seenTexts.add(normalized)) {
                throw new BadRequestException("Duplicate option text is not allowed: " + option.optionText().trim());
            }
            if (option.displayOrder() < 1) {
                throw new BadRequestException("Option display order must be at least 1");
            }
            if (!seenOrders.add(option.displayOrder())) {
                throw new BadRequestException("Duplicate option display order: " + option.displayOrder());
            }
        }
    }
}
