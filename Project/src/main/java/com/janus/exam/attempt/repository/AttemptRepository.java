package com.janus.exam.attempt.repository;

import com.janus.exam.attempt.entity.Attempt;
import com.janus.exam.attempt.entity.AttemptStatus;
import jakarta.persistence.LockModeType;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Repository for student examination Attempt records.
 */
public interface AttemptRepository extends JpaRepository<Attempt, Long> {

    Optional<Attempt> findByTestIdAndStudentId(Long testId, Long studentId);

    @Query("""
            SELECT a FROM Attempt a
            JOIN FETCH a.test t
            JOIN FETCH t.createdBy f
            JOIN FETCH f.user
            JOIN FETCH a.student s
            JOIN FETCH s.user
            WHERE a.id = :id
            """)
    Optional<Attempt> findByIdWithDetails(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT a FROM Attempt a
            JOIN FETCH a.test t
            JOIN FETCH t.createdBy f
            JOIN FETCH f.user
            JOIN FETCH a.student s
            JOIN FETCH s.user
            WHERE a.id = :id
            """)
    Optional<Attempt> findByIdForUpdate(@Param("id") Long id);

    boolean existsByTestId(Long testId);

    boolean existsByTestIdAndStudentId(Long testId, Long studentId);

    boolean existsByTestIdAndStudentBatchId(Long testId, Long batchId);

    List<Attempt> findByStudentIdOrderByStartedAtDesc(Long studentId);

    @Query("""
            SELECT a FROM Attempt a
            JOIN FETCH a.test t
            WHERE a.student.id = :studentId
            ORDER BY a.startedAt DESC
            """)
    List<Attempt> findByStudentIdWithTestOrderByStartedAtDesc(@Param("studentId") Long studentId);

    List<Attempt> findByStatusAndExpiresAtBefore(AttemptStatus status, Instant cutoff);

    @Query("""
            SELECT a.id FROM Attempt a
            WHERE a.status = :status AND a.expiresAt <= :cutoff
            ORDER BY a.expiresAt ASC
            """)
    List<Long> findExpiredAttemptIds(
            @Param("status") AttemptStatus status,
            @Param("cutoff") Instant cutoff,
            Pageable pageable
    );

    @Query("""
            SELECT a.id FROM Attempt a
            WHERE a.test.id = :testId
              AND a.status IN :statuses
              AND NOT EXISTS (SELECT r.id FROM Result r WHERE r.attempt.id = a.id)
            ORDER BY a.submittedAt ASC, a.id ASC
            """)
    List<Long> findUnevaluatedAttemptIdsByTestId(
            @Param("testId") Long testId,
            @Param("statuses") List<AttemptStatus> statuses
    );
}
