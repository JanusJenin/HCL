package com.janus.exam.question.service;

import com.janus.exam.question.entity.DifficultyLevel;
import com.janus.exam.question.entity.QuestionEntity;
import com.janus.exam.question.entity.QuestionType;
import com.janus.exam.question.entity.Tag;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.jpa.domain.Specification;

/**
 * Builds dynamic, SQL-injection-safe JPA Criteria queries for searching and filtering questions.
 */
public final class QuestionSpecification {

    private QuestionSpecification() {
    }

    public static Specification<QuestionEntity> filterBy(
            String keyword,
            QuestionType questionType,
            DifficultyLevel difficulty,
            String subject,
            String tag,
            Boolean activeOnly
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (!Boolean.FALSE.equals(activeOnly)) {
                predicates.add(cb.isTrue(root.get("active")));
            }
            if (keyword != null && !keyword.isBlank()) {
                String pattern = "%" + keyword.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("title")), pattern),
                        cb.like(cb.lower(root.get("description")), pattern),
                        cb.like(cb.lower(root.get("topic")), pattern)
                ));
            }
            if (questionType != null) {
                predicates.add(cb.equal(root.get("questionType"), questionType));
            }
            if (difficulty != null) {
                predicates.add(cb.equal(root.get("difficulty"), difficulty));
            }
            if (subject != null && !subject.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("subject")), subject.trim().toLowerCase()));
            }
            if (tag != null && !tag.isBlank()) {
                query.distinct(true);
                Join<QuestionEntity, Tag> tagJoin = root.join("tags", JoinType.INNER);
                predicates.add(cb.equal(cb.lower(tagJoin.get("name")), tag.trim().toLowerCase()));
            }

            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }
}
