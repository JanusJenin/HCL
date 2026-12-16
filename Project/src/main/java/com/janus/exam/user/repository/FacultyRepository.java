package com.janus.exam.user.repository;

import com.janus.exam.user.entity.Faculty;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Repository for Faculty profiles.
 */
public interface FacultyRepository extends JpaRepository<Faculty, Long> {

    Optional<Faculty> findByUserId(Long userId);

    Optional<Faculty> findByEmployeeCodeIgnoreCase(String employeeCode);

    boolean existsByEmployeeCodeIgnoreCase(String employeeCode);

    @Query("SELECT f FROM Faculty f JOIN FETCH f.user u JOIN FETCH u.role WHERE u.id = :userId")
    Optional<Faculty> findByUserIdWithDetails(@Param("userId") Long userId);

    @Query(
            value = "SELECT f FROM Faculty f JOIN FETCH f.user u JOIN FETCH u.role",
            countQuery = "SELECT COUNT(f) FROM Faculty f"
    )
    Page<Faculty> findAllWithDetails(Pageable pageable);
}
