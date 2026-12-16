package com.janus.exam.user.repository;

import com.janus.exam.user.entity.AppUser;
import com.janus.exam.user.entity.RoleName;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Repository for AppUser persistence and email lookups.
 */
public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    Optional<AppUser> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    @Query("SELECT u FROM AppUser u JOIN FETCH u.role WHERE LOWER(u.email) = LOWER(:email)")
    Optional<AppUser> findByEmailWithRole(@Param("email") String email);

    @Query("SELECT u FROM AppUser u JOIN FETCH u.role WHERE u.id = :id")
    Optional<AppUser> findByIdWithRole(@Param("id") Long id);

    @Query(
            value = """
                    SELECT u FROM AppUser u JOIN FETCH u.role r
                    WHERE (:roleName IS NULL OR r.name = :roleName)
                      AND (:enabled IS NULL OR u.enabled = :enabled)
                      AND (:search IS NULL OR LOWER(u.fullName) LIKE LOWER(CONCAT('%', :search, '%'))
                           OR LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%')))
                    """,
            countQuery = """
                    SELECT COUNT(u) FROM AppUser u JOIN u.role r
                    WHERE (:roleName IS NULL OR r.name = :roleName)
                      AND (:enabled IS NULL OR u.enabled = :enabled)
                      AND (:search IS NULL OR LOWER(u.fullName) LIKE LOWER(CONCAT('%', :search, '%'))
                           OR LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%')))
                    """
    )
    Page<AppUser> searchUsers(
            @Param("roleName") RoleName roleName,
            @Param("enabled") Boolean enabled,
            @Param("search") String search,
            Pageable pageable
    );

    long countByRoleName(RoleName roleName);
}
