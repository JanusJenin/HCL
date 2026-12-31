package com.janus.exam.result.service;

import com.janus.exam.result.entity.Result;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.jpa.domain.Specification;

/**
 * Builds dynamic JPA Criteria queries for filtering evaluated results by test, student, batch,
 * pass/fail status, publication status, and faculty ownership.
 */
public final class ResultSpecification {

    private ResultSpecification() {
    }

    public static Specification<Result> filterBy(
            Long testId,
            Long studentId,
            Long batchId,
            Boolean passed,
            Boolean published,
            Long ownerFacultyUserId
    ) {
        return (root, query, cb) -> {
            if (Long.class != query.getResultType() && long.class != query.getResultType()) {
                root.fetch("test", JoinType.INNER);
                root.fetch("attempt", JoinType.INNER);
                var studentFetch = root.fetch("student", JoinType.INNER);
                studentFetch.fetch("user", JoinType.INNER);
                studentFetch.fetch("batch", JoinType.INNER);
            }

            List<Predicate> predicates = new ArrayList<>();
            if (testId != null) {
                predicates.add(cb.equal(root.get("test").get("id"), testId));
            }
            if (studentId != null) {
                predicates.add(cb.equal(root.get("student").get("id"), studentId));
            }
            if (batchId != null) {
                predicates.add(cb.equal(root.get("student").get("batch").get("id"), batchId));
            }
            if (passed != null) {
                predicates.add(cb.equal(root.get("passed"), passed));
            }
            if (published != null) {
                predicates.add(cb.equal(root.get("published"), published));
            }
            if (ownerFacultyUserId != null) {
                predicates.add(cb.equal(root.get("test").get("createdBy").get("user").get("id"), ownerFacultyUserId));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }
}
