package com.janus.exam.question.factory;

import com.janus.exam.question.dto.OptionRequest;
import com.janus.exam.question.dto.QuestionRequest;
import com.janus.exam.question.entity.DifficultyLevel;
import com.janus.exam.question.entity.QuestionEntity;
import com.janus.exam.question.entity.QuestionOption;
import com.janus.exam.question.entity.QuestionType;
import com.janus.exam.question.entity.Tag;
import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

/**
 * Factory creating and validating typed Question domain instances (Mcq, MultiSelect, TrueFalse).
 */
@Component
public class QuestionFactory {

    public Question createAndValidate(QuestionRequest request) {
        List<OptionRequest> rawOptions = request.options() == null ? List.of() : request.options();
        List<QuestionOptionData> optionData = rawOptions.stream()
                .map(opt -> new QuestionOptionData(
                        null,
                        opt.optionText() == null ? "" : opt.optionText().trim(),
                        Boolean.TRUE.equals(opt.correct()),
                        opt.displayOrder() == null ? 0 : opt.displayOrder()
                ))
                .toList();

        Set<String> normalizedTags = normalizeTags(request.tags());
        BigDecimal negativeMarks = request.negativeMarks() != null ? request.negativeMarks() : BigDecimal.ZERO;

        Question question = instantiate(
                null,
                request.questionType(),
                request.title(),
                request.description(),
                request.subject(),
                request.topic(),
                request.difficulty(),
                request.marks(),
                negativeMarks,
                request.explanation(),
                optionData,
                normalizedTags
        );
        question.validate();
        return question;
    }

    public Question fromEntity(QuestionEntity entity) {
        List<QuestionOptionData> optionData = entity.getOptions().stream()
                .map(opt -> new QuestionOptionData(
                        opt.getId(),
                        opt.getOptionText(),
                        opt.isCorrect(),
                        opt.getDisplayOrder()
                ))
                .toList();
        Set<String> tags = entity.getTags().stream()
                .map(Tag::getName)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        return instantiate(
                entity.getId(),
                entity.getQuestionType(),
                entity.getTitle(),
                entity.getDescription(),
                entity.getSubject(),
                entity.getTopic(),
                entity.getDifficulty(),
                entity.getMarks(),
                entity.getNegativeMarks(),
                entity.getExplanation(),
                optionData,
                tags
        );
    }

    /**
     * Pattern-matching switch over the sealed Question hierarchy returning a concise validation/scoring summary.
     */
    public String describeScoringMode(Question question) {
        return switch (question) {
            case Mcq q -> "Single-choice MCQ with " + q.options().size() + " options";
            case MultiSelect q -> "Multi-select with " + q.options().stream().filter(QuestionOptionData::correct).count() + " correct answers";
            case TrueFalse q -> "Boolean True/False question";
        };
    }

    private Question instantiate(
            Long id,
            QuestionType type,
            String title,
            String description,
            String subject,
            String topic,
            DifficultyLevel difficulty,
            BigDecimal marks,
            BigDecimal negativeMarks,
            String explanation,
            List<QuestionOptionData> options,
            Set<String> tags
    ) {
        if (type == null) {
            throw new IllegalArgumentException("Question type is required");
        }
        String cleanTitle = title == null ? null : title.trim();
        String cleanDescription = description == null ? null : description.trim();
        String cleanSubject = subject == null ? null : subject.trim();
        String cleanTopic = topic == null ? null : topic.trim();
        String cleanExplanation = explanation == null || explanation.isBlank() ? null : explanation.trim();

        return switch (type) {
            case MCQ -> new Mcq(
                    id, cleanTitle, cleanDescription, cleanSubject, cleanTopic,
                    difficulty, marks, negativeMarks, cleanExplanation, options, tags
            );
            case MULTI_SELECT -> new MultiSelect(
                    id, cleanTitle, cleanDescription, cleanSubject, cleanTopic,
                    difficulty, marks, negativeMarks, cleanExplanation, options, tags
            );
            case TRUE_FALSE -> new TrueFalse(
                    id, cleanTitle, cleanDescription, cleanSubject, cleanTopic,
                    difficulty, marks, negativeMarks, cleanExplanation, options, tags
            );
        };
    }

    private Set<String> normalizeTags(Set<String> tags) {
        if (tags == null || tags.isEmpty()) {
            return Set.of();
        }
        return tags.stream()
                .filter(t -> t != null && !t.isBlank())
                .map(t -> t.trim().toLowerCase())
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }
}
