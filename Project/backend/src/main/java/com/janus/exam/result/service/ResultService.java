package com.janus.exam.result.service;

import com.janus.exam.result.dto.PublishResultsResponse;
import com.janus.exam.result.dto.ResultDetailResponse;
import com.janus.exam.result.dto.ResultSummaryResponse;
import com.janus.exam.security.UserPrincipal;
import com.janus.exam.user.dto.PagedResponse;
import org.springframework.data.domain.Pageable;

/**
 * Service contract for result management, publishing, and student result viewing.
 */
public interface ResultService {

    PagedResponse<ResultSummaryResponse> searchResultsForStaff(
            Long testId,
            Long studentId,
            Long batchId,
            Boolean passed,
            Boolean published,
            UserPrincipal principal,
            Pageable pageable
    );

    PagedResponse<ResultSummaryResponse> getResultsForTest(
            Long testId,
            Long batchId,
            Boolean passed,
            Boolean published,
            UserPrincipal principal,
            Pageable pageable
    );

    ResultDetailResponse getResultDetailForStaff(Long resultId, UserPrincipal principal);

    PublishResultsResponse publishTestResults(Long testId, UserPrincipal principal);

    PagedResponse<ResultSummaryResponse> getMyPublishedResults(Long currentUserId, Pageable pageable);

    ResultDetailResponse getMyPublishedResultDetail(Long resultId, Long currentUserId);

    ResultDetailResponse getMyPublishedResultByAttempt(Long attemptId, Long currentUserId);
}
