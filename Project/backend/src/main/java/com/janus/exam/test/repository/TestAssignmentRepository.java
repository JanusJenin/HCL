package com.janus.exam.test.repository;

import com.janus.exam.test.entity.TestAssignment;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Repository for TestAssignment entities mapping Tests to Batches or individual Students.
 */
public interface TestAssignmentRepository extends JpaRepository<TestAssignment, Long> {

    boolean existsByTestIdAndBatchId(Long testId, Long batchId);

    boolean existsByTestIdAndStudentId(Long testId, Long studentId);

    List<TestAssignment> findByBatchId(Long batchId);

    List<TestAssignment> findByTestId(Long testId);

    @Query("""
            SELECT ta FROM TestAssignment ta
            JOIN FETCH ta.test t
            JOIN FETCH ta.assignedBy f
            JOIN FETCH f.user
            LEFT JOIN FETCH ta.batch
            LEFT JOIN FETCH ta.student s
            LEFT JOIN FETCH s.user
            WHERE ta.test.id = :testId
            ORDER BY ta.assignedAt DESC
            """)
    List<TestAssignment> findByTestIdWithDetails(@Param("testId") Long testId);

    @Query("""
            SELECT DISTINCT ta FROM TestAssignment ta
            JOIN FETCH ta.test t
            JOIN FETCH t.createdBy cb
            JOIN FETCH cb.user
            JOIN FETCH ta.assignedBy f
            JOIN FETCH f.user
            LEFT JOIN FETCH ta.batch
            LEFT JOIN FETCH ta.student s
            LEFT JOIN FETCH s.user
            WHERE ta.student.id = :studentId OR ta.batch.id = :batchId
            ORDER BY t.startTime ASC
            """)
    List<TestAssignment> findAssignmentsForStudent(
            @Param("studentId") Long studentId,
            @Param("batchId") Long batchId
    );

    @Query("""
            SELECT COUNT(ta) > 0 FROM TestAssignment ta
            WHERE ta.test.id = :testId
              AND (ta.student.id = :studentId OR ta.batch.id = :batchId)
            """)
    boolean isTestAssignedToStudent(
            @Param("testId") Long testId,
            @Param("studentId") Long studentId,
            @Param("batchId") Long batchId
    );
}
