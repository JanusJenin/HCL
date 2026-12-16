package com.janus.exam.test.repository;

import com.janus.exam.test.entity.Test;
import com.janus.exam.test.entity.TestStatus;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Repository for Test entities with dynamic filtering and eager detail fetch.
 */
public interface TestRepository extends JpaRepository<Test, Long>, JpaSpecificationExecutor<Test> {

    @Query("""
            SELECT DISTINCT t FROM Test t
            JOIN FETCH t.createdBy f
            JOIN FETCH f.user
            LEFT JOIN FETCH t.sections
            WHERE t.id = :id
            """)
    Optional<Test> findByIdWithSections(@Param("id") Long id);

    boolean existsByTitleIgnoreCaseAndSubjectIgnoreCaseAndStatusNot(String title, String subject, TestStatus excludedStatus);

    boolean existsByTitleIgnoreCaseAndSubjectIgnoreCaseAndStatusNotAndIdNot(
            String title, String subject, TestStatus excludedStatus, Long id);
}
