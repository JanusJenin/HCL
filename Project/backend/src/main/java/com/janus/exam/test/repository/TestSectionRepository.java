package com.janus.exam.test.repository;

import com.janus.exam.test.entity.TestSection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository for TestSection entities.
 */
public interface TestSectionRepository extends JpaRepository<TestSection, Long> {

    List<TestSection> findByTestIdOrderByDisplayOrderAsc(Long testId);

    Optional<TestSection> findByIdAndTestId(Long id, Long testId);

    boolean existsByTestIdAndDisplayOrder(Long testId, int displayOrder);

    boolean existsByTestIdAndDisplayOrderAndIdNot(Long testId, int displayOrder, Long id);
}
