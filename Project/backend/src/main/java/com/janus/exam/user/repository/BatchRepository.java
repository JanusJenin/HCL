package com.janus.exam.user.repository;

import com.janus.exam.user.entity.Batch;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository for academic Batch records.
 */
public interface BatchRepository extends JpaRepository<Batch, Long> {

    Optional<Batch> findByCodeIgnoreCase(String code);

    boolean existsByCodeIgnoreCase(String code);

    Page<Batch> findByActiveTrue(Pageable pageable);

    List<Batch> findByActiveTrueOrderByNameAscCodeAsc();
}
