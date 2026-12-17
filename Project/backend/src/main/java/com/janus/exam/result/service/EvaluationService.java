package com.janus.exam.result.service;

import com.janus.exam.result.dto.BulkEvaluationResponse;
import com.janus.exam.result.dto.EvaluationSummaryResponse;
import com.janus.exam.security.UserPrincipal;

/**
 * Service contract for evaluating submitted/auto-submitted attempts and running bulk evaluations.
 */
public interface EvaluationService {

    EvaluationSummaryResponse evaluateAttempt(Long attemptId, UserPrincipal principal);

    BulkEvaluationResponse evaluateTestAttemptsInBulk(Long testId, UserPrincipal principal);
}
