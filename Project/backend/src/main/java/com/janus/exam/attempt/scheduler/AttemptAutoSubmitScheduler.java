package com.janus.exam.attempt.scheduler;

import com.janus.exam.attempt.entity.AttemptStatus;
import com.janus.exam.attempt.repository.AttemptRepository;
import com.janus.exam.attempt.service.AttemptExpiryProcessor;
import java.time.Instant;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Periodically detects expired IN_PROGRESS examination attempts using server time
 * and transitions them in safe batches to AUTO_SUBMITTED.
 */
@Component
public class AttemptAutoSubmitScheduler {

    private static final Logger log = LoggerFactory.getLogger(AttemptAutoSubmitScheduler.class);
    private static final int MAX_BATCHES_PER_RUN = 100;

    private final AttemptRepository attemptRepository;
    private final AttemptExpiryProcessor expiryProcessor;
    private final int batchSize;

    public AttemptAutoSubmitScheduler(
            AttemptRepository attemptRepository,
            AttemptExpiryProcessor expiryProcessor,
            @Value("${app.attempt.auto-submit-batch-size:50}") int batchSize
    ) {
        this.attemptRepository = attemptRepository;
        this.expiryProcessor = expiryProcessor;
        this.batchSize = Math.max(1, batchSize);
    }

    @Scheduled(fixedDelayString = "${app.attempt.auto-submit-fixed-delay-ms:15000}")
    public void scheduledAutoSubmit() {
        int count = autoSubmitExpiredAttempts();
        if (count > 0) {
            log.info("Auto-submitted {} expired examination attempt(s)", count);
        }
    }

    /**
     * Processes expired IN_PROGRESS attempts in batches and returns the number transitioned.
     */
    public int autoSubmitExpiredAttempts() {
        Instant now = Instant.now();
        int totalTransitioned = 0;

        for (int batch = 0; batch < MAX_BATCHES_PER_RUN; batch++) {
            List<Long> expiredIds = attemptRepository.findExpiredAttemptIds(
                    AttemptStatus.IN_PROGRESS,
                    now,
                    PageRequest.of(0, batchSize)
            );
            if (expiredIds.isEmpty()) {
                break;
            }
            int transitionedInBatch = 0;
            for (Long attemptId : expiredIds) {
                try {
                    if (expiryProcessor.autoSubmitIfExpired(attemptId, now)) {
                        transitionedInBatch++;
                        totalTransitioned++;
                    }
                } catch (RuntimeException ex) {
                    log.warn("Failed to auto-submit attempt {}: {}", attemptId, ex.getMessage());
                }
            }
            if (transitionedInBatch == 0 || expiredIds.size() < batchSize) {
                break;
            }
        }
        return totalTransitioned;
    }
}
