package com.janus.exam.user.repository;

import com.janus.exam.user.entity.Student;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Repository for Student profiles.
 */
public interface StudentRepository extends JpaRepository<Student, Long> {

    Optional<Student> findByUserId(Long userId);

    Optional<Student> findByRollNumberIgnoreCase(String rollNumber);

    boolean existsByRollNumberIgnoreCase(String rollNumber);

    @Query("SELECT s FROM Student s JOIN FETCH s.user u JOIN FETCH u.role JOIN FETCH s.batch WHERE u.id = :userId")
    Optional<Student> findByUserIdWithDetails(@Param("userId") Long userId);

    @Query(
            value = "SELECT s FROM Student s JOIN FETCH s.user u JOIN FETCH u.role JOIN FETCH s.batch b " +
                    "WHERE (:batchId IS NULL OR b.id = :batchId)",
            countQuery = "SELECT COUNT(s) FROM Student s WHERE (:batchId IS NULL OR s.batch.id = :batchId)"
    )
    Page<Student> findAllWithDetails(@Param("batchId") Long batchId, Pageable pageable);
}
