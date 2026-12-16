package com.janus.exam.result.repository;

import com.janus.exam.result.entity.EvaluationStatus;
import com.janus.exam.result.entity.Result;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Repository for Result records.
 */
public interface ResultRepository extends JpaRepository<Result, Long>, JpaSpecificationExecutor<Result> {

    boolean existsByAttemptId(Long attemptId);

    Optional<Result> findByAttemptId(Long attemptId);

    List<Result> findByTestId(Long testId);

    @Query("""
            SELECT r FROM Result r
            JOIN FETCH r.attempt a
            JOIN FETCH r.test t
            JOIN FETCH t.createdBy f
            JOIN FETCH f.user
            JOIN FETCH r.student s
            JOIN FETCH s.user
            JOIN FETCH s.batch
            WHERE r.id = :id
            """)
    Optional<Result> findByIdWithDetails(@Param("id") Long id);

    @Query("""
            SELECT r FROM Result r
            JOIN FETCH r.attempt a
            JOIN FETCH r.test t
            JOIN FETCH t.createdBy f
            JOIN FETCH f.user
            JOIN FETCH r.student s
            JOIN FETCH s.user
            JOIN FETCH s.batch
            WHERE a.id = :attemptId
            """)
    Optional<Result> findByAttemptIdWithDetails(@Param("attemptId") Long attemptId);

    @Query("""
            SELECT r FROM Result r
            JOIN FETCH r.attempt a
            JOIN FETCH r.test t
            JOIN FETCH r.student s
            JOIN FETCH s.user
            JOIN FETCH s.batch
            WHERE t.id = :testId
            """)
    List<Result> findByTestIdWithDetails(@Param("testId") Long testId);

    List<Result> findByStudentIdAndPublishedTrueOrderByPublishedAtDesc(Long studentId);

    @Query(
            value = """
                    SELECT r FROM Result r
                    JOIN FETCH r.test t
                    JOIN FETCH r.attempt a
                    JOIN FETCH r.student s
                    JOIN FETCH s.batch
                    WHERE s.user.id = :userId AND r.published = true
                    """,
            countQuery = """
                    SELECT COUNT(r) FROM Result r
                    JOIN r.student s
                    WHERE s.user.id = :userId AND r.published = true
                    """
    )
    Page<Result> findPublishedByStudentUserId(@Param("userId") Long userId, Pageable pageable);

    @Query("""
            SELECT r FROM Result r
            JOIN FETCH r.attempt a
            JOIN FETCH r.test t
            JOIN FETCH r.student s
            JOIN FETCH s.user
            JOIN FETCH s.batch
            WHERE t.id = :testId AND r.evaluationStatus = :status
            ORDER BY r.obtainedMarks DESC, a.submittedAt ASC, s.rollNumber ASC
            """)
    List<Result> findCompletedByTestIdOrderByScoreDesc(
            @Param("testId") Long testId,
            @Param("status") EvaluationStatus status);
}
