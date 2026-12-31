package com.janus.exam.result.controller;

import com.janus.exam.common.response.ApiResponse;
import com.janus.exam.result.dto.PublishResultsResponse;
import com.janus.exam.result.dto.ResultDetailResponse;
import com.janus.exam.result.dto.ResultSummaryResponse;
import com.janus.exam.result.service.ResultService;
import com.janus.exam.security.SecurityUtils;
import com.janus.exam.user.dto.PagedResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST endpoints for faculty/admin result management, transactional result publishing,
 * and student viewing of published results with post-publication answer reviews.
 */
@RestController
@RequestMapping("/api/v1")
@Tag(name = "Results & Publishing", description = "Manage evaluated results, publish test results, and review published answers")
public class ResultController {

    private final ResultService resultService;

    public ResultController(ResultService resultService) {
        this.resultService = resultService;
    }

    @GetMapping("/results")
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY')")
    @Operation(summary = "List and filter evaluated results (ADMIN sees all; FACULTY sees own tests)")
    public ResponseEntity<ApiResponse<PagedResponse<ResultSummaryResponse>>> searchResults(
            @RequestParam(required = false) Long testId,
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) Long batchId,
            @RequestParam(required = false) Boolean passed,
            @RequestParam(required = false) Boolean published,
            @PageableDefault(size = 20, sort = "evaluatedAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(ApiResponse.ok(resultService.searchResultsForStaff(
                testId, studentId, batchId, passed, published, SecurityUtils.getCurrentPrincipal(), pageable)));
    }

    @GetMapping("/tests/{testId}/results")
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY')")
    @Operation(summary = "List evaluated results for a specific examination")
    public ResponseEntity<ApiResponse<PagedResponse<ResultSummaryResponse>>> getResultsForTest(
            @PathVariable Long testId,
            @RequestParam(required = false) Long batchId,
            @RequestParam(required = false) Boolean passed,
            @RequestParam(required = false) Boolean published,
            @PageableDefault(size = 20, sort = "obtainedMarks", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(ApiResponse.ok(resultService.getResultsForTest(
                testId, batchId, passed, published, SecurityUtils.getCurrentPrincipal(), pageable)));
    }

    @GetMapping("/results/{resultId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY')")
    @Operation(summary = "View detailed result with question-wise evaluation and answer keys (ADMIN or owning FACULTY)")
    public ResponseEntity<ApiResponse<ResultDetailResponse>> getResultDetailForStaff(@PathVariable Long resultId) {
        return ResponseEntity.ok(ApiResponse.ok(
                resultService.getResultDetailForStaff(resultId, SecurityUtils.getCurrentPrincipal())));
    }

    @PostMapping("/tests/{testId}/results/publish")
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY')")
    @Operation(summary = "Publish evaluated results for a test so students can view scores and answer reviews")
    public ResponseEntity<ApiResponse<PublishResultsResponse>> publishTestResults(@PathVariable Long testId) {
        PublishResultsResponse published = resultService.publishTestResults(
                testId, SecurityUtils.getCurrentPrincipal());
        return ResponseEntity.ok(ApiResponse.ok("Test results published successfully", published));
    }

    @GetMapping("/results/my")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "List the logged-in student's published examination results")
    public ResponseEntity<ApiResponse<PagedResponse<ResultSummaryResponse>>> getMyPublishedResults(
            @PageableDefault(size = 20, sort = "publishedAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(ApiResponse.ok(
                resultService.getMyPublishedResults(SecurityUtils.getCurrentUserId(), pageable)));
    }

    @GetMapping("/results/my/{resultId}")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "View a published result and post-publication answer review for the logged-in student")
    public ResponseEntity<ApiResponse<ResultDetailResponse>> getMyResultDetail(@PathVariable Long resultId) {
        return ResponseEntity.ok(ApiResponse.ok(
                resultService.getMyPublishedResultDetail(resultId, SecurityUtils.getCurrentUserId())));
    }

    @GetMapping("/results/my/attempt/{attemptId}")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "View a published result by attemptId for the logged-in student")
    public ResponseEntity<ApiResponse<ResultDetailResponse>> getMyResultByAttempt(@PathVariable Long attemptId) {
        return ResponseEntity.ok(ApiResponse.ok(
                resultService.getMyPublishedResultByAttempt(attemptId, SecurityUtils.getCurrentUserId())));
    }
}
