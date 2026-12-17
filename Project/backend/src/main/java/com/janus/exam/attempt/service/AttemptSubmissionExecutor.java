package com.janus.exam.attempt.service;

import com.janus.exam.attempt.dto.AttemptOverviewResponse;
import com.janus.exam.attempt.dto.AttemptQuestionItemResponse;
import com.janus.exam.attempt.dto.AttemptSectionQuestionsResponse;
import com.janus.exam.attempt.dto.AttemptSubmissionResponse;
import com.janus.exam.attempt.dto.AttemptTimerResponse;
import com.janus.exam.attempt.entity.Attempt;
import com.janus.exam.attempt.entity.AttemptAnswer;
import com.janus.exam.attempt.entity.AttemptStatus;
import com.janus.exam.attempt.repository.AttemptAnswerRepository;
import com.janus.exam.attempt.repository.AttemptRepository;
import com.janus.exam.common.exception.BadRequestException;
import com.janus.exam.common.exception.DuplicateResourceException;
import com.janus.exam.common.exception.ForbiddenOperationException;
import com.janus.exam.common.exception.ResourceNotFoundException;
import com.janus.exam.test.entity.Test;
import com.janus.exam.test.repository.TestQuestionRepository;
import java.time.Instant;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Executes pessimistic-locked manual submission in its own transaction boundary.
 */
@Component
class AttemptSubmissionExecutor {

    private final AttemptRepository attemptRepository;
    private final AttemptAnswerRepository answerRepository;
    private final TestQuestionRepository testQuestionRepository;

    AttemptSubmissionExecutor(
            AttemptRepository attemptRepository,
            AttemptAnswerRepository answerRepository,
            TestQuestionRepository testQuestionRepository
    ) {
        this.attemptRepository = attemptRepository;
        this.answerRepository = answerRepository;
        this.testQuestionRepository = testQuestionRepository;
    }

    @Transactional
    AttemptSubmissionResponse executeManualSubmit(Long attemptId, Long currentUserId) {
        Attempt attempt = attemptRepository.findByIdForUpdate(attemptId)
                .orElseThrow(() -> new ResourceNotFoundException("Attempt not found: " + attemptId));

        if (!attempt.getStudent().getUser().getId().equals(currentUserId)) {
            throw new ForbiddenOperationException("You do not have permission to submit another student's attempt");
        }
        if (attempt.getStatus() != AttemptStatus.IN_PROGRESS) {
            throw new DuplicateResourceException(
                    "Examination attempt has already been submitted (status: " + attempt.getStatus() + ")");
        }

        Instant now = Instant.now();
        if (!now.isBefore(attempt.getExpiresAt())) {
            throw new BadRequestException("Examination timer has expired; attempt will be auto-submitted");
        }

        attempt.setStatus(AttemptStatus.SUBMITTED);
        attempt.setSubmittedAt(now);
        Attempt saved = attemptRepository.save(attempt);

        Test test = saved.getTest();
        int totalQuestions = testQuestionRepository.findByTestIdOrderBySectionDisplayOrderAscDisplayOrderAsc(test.getId()).size();
        Map<Long, AttemptAnswer> answerMap = answerRepository.findByAttemptId(attemptId).stream()
                .collect(Collectors.toMap(a -> a.getTestQuestion().getId(), Function.identity()));

        int answeredCount = (int) answerMap.values().stream()
                .filter(a -> a.getSelectedOptionIds() != null && !a.getSelectedOptionIds().isBlank())
                .count();
        int markedForReviewCount = (int) answerMap.values().stream()
                .filter(AttemptAnswer::isMarkedForReview)
                .count();

        return new AttemptSubmissionResponse(
                saved.getId(),
                test.getId(),
                test.getTitle(),
                saved.getStatus(),
                saved.getStartedAt(),
                saved.getExpiresAt(),
                saved.getSubmittedAt(),
                totalQuestions,
                answeredCount,
                Math.max(0, totalQuestions - answeredCount),
                markedForReviewCount
        );
    }
}
