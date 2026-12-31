package com.janus.exam.attempt.service;

import com.janus.exam.attempt.dto.AttemptHistoryItemResponse;
import com.janus.exam.attempt.dto.AttemptOverviewResponse;
import com.janus.exam.attempt.dto.AttemptQuestionItemResponse;
import com.janus.exam.attempt.dto.AttemptSectionQuestionsResponse;
import com.janus.exam.attempt.dto.AttemptSubmissionResponse;
import com.janus.exam.attempt.dto.AttemptTimerResponse;
import com.janus.exam.attempt.dto.SaveAnswersRequest;
import com.janus.exam.attempt.dto.SaveAnswersResponse;
import com.janus.exam.security.UserPrincipal;
import java.util.List;

/**
 * Service contract for starting, navigating, timing, saving, resuming, submitting, and reviewing attempts.
 */
public interface AttemptService {

    AttemptOverviewResponse startAttempt(Long testId, Long currentUserId);

    AttemptOverviewResponse getAttemptOverview(Long attemptId, UserPrincipal principal);

    AttemptOverviewResponse resumeAttempt(Long attemptId, Long currentUserId);

    List<AttemptHistoryItemResponse> getAttemptHistory(Long currentUserId);

    SaveAnswersResponse saveAnswers(Long attemptId, Long currentUserId, SaveAnswersRequest request);

    AttemptSubmissionResponse submitAttempt(Long attemptId, Long currentUserId);

    List<AttemptQuestionItemResponse> getAttemptQuestions(Long attemptId, UserPrincipal principal);

    AttemptQuestionItemResponse getAttemptQuestion(Long attemptId, Long testQuestionId, UserPrincipal principal);

    List<AttemptSectionQuestionsResponse> getAttemptSections(Long attemptId, UserPrincipal principal);

    AttemptTimerResponse getTimer(Long attemptId, UserPrincipal principal);

    AttemptQuestionItemResponse setQuestionReviewStatus(
            Long attemptId,
            Long testQuestionId,
            Long currentUserId,
            boolean markedForReview
    );
}
