package com.janus.exam.question.repository;

import com.janus.exam.question.entity.QuestionEntity;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Repository for question bank items, supporting dynamic filtering via Specifications.
 */
public interface QuestionRepository extends JpaRepository<QuestionEntity, Long>, JpaSpecificationExecutor<QuestionEntity> {

    @EntityGraph(attributePaths = {"options", "tags", "createdBy", "createdBy.user"})
    @Query("SELECT q FROM QuestionEntity q WHERE q.id = :id")
    Optional<QuestionEntity> findByIdWithDetails(@Param("id") Long id);

    @Query("SELECT DISTINCT q FROM QuestionEntity q LEFT JOIN FETCH q.options WHERE q.id IN :ids")
    List<QuestionEntity> findAllWithOptionsByIdIn(@Param("ids") Collection<Long> ids);

    boolean existsByTitleIgnoreCaseAndSubjectIgnoreCaseAndActiveTrue(String title, String subject);

    boolean existsByTitleIgnoreCaseAndSubjectIgnoreCaseAndActiveTrueAndIdNot(String title, String subject, Long id);

    @Query(
            value = """
                    SELECT DISTINCT q FROM QuestionEntity q
                    JOIN q.tags t
                    WHERE q.active = true AND LOWER(t.name) = LOWER(:tagName)
                    """,
            countQuery = """
                    SELECT COUNT(DISTINCT q) FROM QuestionEntity q
                    JOIN q.tags t
                    WHERE q.active = true AND LOWER(t.name) = LOWER(:tagName)
                    """
    )
    Page<QuestionEntity> findActiveByTagName(@Param("tagName") String tagName, Pageable pageable);
}
