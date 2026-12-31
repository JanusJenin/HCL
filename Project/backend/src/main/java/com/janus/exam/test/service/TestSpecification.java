package com.janus.exam.test.service;

import com.janus.exam.test.entity.Test;
import com.janus.exam.test.entity.TestStatus;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.jpa.domain.Specification;

/**
 * Builds dynamic, SQL-injection-safe JPA Criteria queries for searching and filtering tests.
 */
public final class TestSpecification {

    private TestSpecification() {
    }

    public static Specification<Test> filterBy(String keyword, String subject, TestStatus status) {
        return filterBy(keyword, subject, status, null);
    }

    public static Specification<Test> filterBy(
            String keyword,
            String subject,
            TestStatus status,
            Long ownerUserId
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (keyword != null && !keyword.isBlank()) {
                String pattern = "%" + keyword.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("title")), pattern),
                        cb.like(cb.lower(root.get("subject")), pattern)
                ));
            }
            if (subject != null && !subject.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("subject")), subject.trim().toLowerCase()));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (ownerUserId != null) {
                predicates.add(cb.equal(root.get("createdBy").get("user").get("id"), ownerUserId));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }
}
