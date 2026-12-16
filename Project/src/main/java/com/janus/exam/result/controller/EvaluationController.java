package com.janus.exam.result.controller;

import com.janus.exam.common.response.ApiResponse;
import com.janus.exam.result.dto.BulkEvaluationResponse;
import com.janus.exam.result.dto.EvaluationSummaryResponse;
import com.janus.exam.result.service.EvaluationService;
import com.janus.exam.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST endpoints for single-attempt and asynchronous bulk evaluation (ADMIN & owning FACULTY).
 */
@RestController
@RequestMapping("/api/v1")
@PreAuthorize("hasAnyRole('ADMIN', 'FACULTY')")
@Tag(name = "Evaluation", description = "Automatic MCQ/MULTI_SELECT/TRUE_FALSE scoring, negative marking, and bulk evaluation")
public class EvaluationController {

    private final EvaluationService evaluationService;

    public EvaluationController(EvaluationService evaluationService) {
        this.evaluationService = evaluationService;
    }

    @PostMapping("/attempts/{attemptId}/evaluate")
    @Operation(summary = "Evaluate a submitted or auto-submitted attempt")
    public ResponseEntity<ApiResponse<EvaluationSummaryResponse>> evaluateAttempt(@PathVariable Long attemptId) {
        EvaluationSummaryResponse summary = evaluationService.evaluateAttempt(
                attemptId, SecurityUtils.getCurrentPrincipal());
        return ResponseEntity.ok(ApiResponse.ok("Attempt evaluated successfully", summary));
    }

    @PostMapping("/tests/{testId}/evaluate")
    @Operation(summary = "Bulk evaluate all pending submitted attempts for a test using bounded CompletableFuture workers")
    public ResponseEntity<ApiResponse<BulkEvaluationResponse>> evaluateTestInBulk(@PathVariable Long testId) {
        BulkEvaluationResponse response = evaluationService.evaluateTestAttemptsInBulk(
                testId, SecurityUtils.getCurrentPrincipal());
        return ResponseEntity.ok(ApiResponse.ok("Bulk evaluation completed", response));
    }
}
