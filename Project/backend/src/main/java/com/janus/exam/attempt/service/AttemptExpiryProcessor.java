package com.janus.exam.attempt.service;

import com.janus.exam.attempt.entity.Attempt;
import com.janus.exam.attempt.entity.AttemptStatus;
import com.janus.exam.attempt.repository.AttemptRepository;
import java.time.Instant;
import java.util.Optional;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Performs isolated, lock-protected expiry transitions (IN_PROGRESS -> AUTO_SUBMITTED)
 * in a dedicated transaction so outer read/validation errors never roll back expiry persistence.
 */
@Component
public class AttemptExpiryProcessor {

    private final AttemptRepository attemptRepository;

    public AttemptExpiryProcessor(AttemptRepository attemptRepository) {
        this.attemptRepository = attemptRepository;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public boolean autoSubmitIfExpired(Long attemptId, Instant now) {
        Optional<Attempt> lockedOpt = attemptRepository.findByIdForUpdate(attemptId);
        if (lockedOpt.isEmpty()) {
            return false;
        }
        Attempt attempt = lockedOpt.get();
        if (attempt.getStatus() != AttemptStatus.IN_PROGRESS || now.isBefore(attempt.getExpiresAt())) {
            return false;
        }
        attempt.setStatus(AttemptStatus.AUTO_SUBMITTED);
        attempt.setSubmittedAt(attempt.getExpiresAt());
        attemptRepository.save(attempt);
        return true;
    }
}
