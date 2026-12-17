package com.janus.exam.auth.repository;

import com.janus.exam.auth.entity.EmailVerificationOtp;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Persistence operations for hashed email verification OTP records.
 */
public interface EmailVerificationOtpRepository extends JpaRepository<EmailVerificationOtp, Long> {

    Optional<EmailVerificationOtp> findTopByUserIdOrderByCreatedAtDesc(Long userId);

    Optional<EmailVerificationOtp> findTopByUserIdAndConsumedFalseAndInvalidatedFalseOrderByCreatedAtDesc(Long userId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            UPDATE EmailVerificationOtp o
            SET o.invalidated = true
            WHERE o.user.id = :userId
              AND o.consumed = false
              AND o.invalidated = false
            """)
    int invalidateActiveOtpsForUser(@Param("userId") Long userId);

    void deleteByUserId(Long userId);
}
