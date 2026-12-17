package com.janus.exam.test.repository;

import com.janus.exam.test.entity.TestQuestion;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Repository for TestQuestion mappings.
 */
public interface TestQuestionRepository extends JpaRepository<TestQuestion, Long> {

    List<TestQuestion> findByTestIdOrderBySectionDisplayOrderAscDisplayOrderAsc(Long testId);

    @Query("""
            SELECT tq FROM TestQuestion tq
            JOIN FETCH tq.section s
            JOIN FETCH tq.question q
            WHERE tq.test.id = :testId
            ORDER BY s.displayOrder ASC, tq.displayOrder ASC
            """)
    List<TestQuestion> findByTestIdWithQuestion(@Param("testId") Long testId);

    Optional<TestQuestion> findByIdAndTestId(Long id, Long testId);

    boolean existsByQuestionId(Long questionId);

    boolean existsByTestIdAndQuestionId(Long testId, Long questionId);

    boolean existsBySectionIdAndDisplayOrder(Long sectionId, int displayOrder);

    @Query("SELECT COALESCE(MAX(tq.displayOrder), 0) FROM TestQuestion tq WHERE tq.section.id = :sectionId")
    int findMaxDisplayOrderBySectionId(@Param("sectionId") Long sectionId);
}
