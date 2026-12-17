package com.janus.exam.attempt.repository;

import com.janus.exam.attempt.entity.AttemptAnswer;
import com.janus.exam.result.entity.EvaluationStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Repository for AttemptAnswer records.
 */
public interface AttemptAnswerRepository extends JpaRepository<AttemptAnswer, Long> {

    Optional<AttemptAnswer> findByAttemptIdAndTestQuestionId(Long attemptId, Long testQuestionId);

    List<AttemptAnswer> findByAttemptId(Long attemptId);

    @Query("""
            SELECT aa FROM AttemptAnswer aa
            JOIN FETCH aa.attempt a
            JOIN FETCH aa.testQuestion tq
            JOIN FETCH tq.section sec
            JOIN FETCH tq.question q
            WHERE a.test.id = :testId
              AND EXISTS (
                  SELECT r.id FROM Result r
                  WHERE r.attempt.id = a.id AND r.evaluationStatus = :status
              )
            """)
    List<AttemptAnswer> findEvaluatedAnswersByTestId(
            @Param("testId") Long testId,
            @Param("status") EvaluationStatus status);
}
