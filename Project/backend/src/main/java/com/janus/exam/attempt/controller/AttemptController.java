package com.janus.exam.attempt.controller;

import com.janus.exam.attempt.dto.AttemptHistoryItemResponse;
import com.janus.exam.attempt.dto.AttemptOverviewResponse;
import com.janus.exam.attempt.dto.AttemptQuestionItemResponse;
import com.janus.exam.attempt.dto.AttemptSectionQuestionsResponse;
import com.janus.exam.attempt.dto.AttemptSubmissionResponse;
import com.janus.exam.attempt.dto.AttemptTimerResponse;
import com.janus.exam.attempt.dto.SaveAnswersRequest;
import com.janus.exam.attempt.dto.SaveAnswersResponse;
import com.janus.exam.attempt.service.AttemptService;
import com.janus.exam.common.response.ApiResponse;
import com.janus.exam.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST endpoints for retrieving an attempt, navigating questions/sections, checking server time,
 * and toggling mark-for-review state.
 */
@RestController
@RequestMapping("/api/v1/attempts")
@Tag(name = "Examination Attempts", description = "Start, navigate, monitor timer, and mark questions for review")
public class AttemptController {

    private final AttemptService attemptService;

    public AttemptController(AttemptService attemptService) {
        this.attemptService = attemptService;
    }

    @GetMapping("/history")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "List the logged-in student's examination attempt history")
    public ResponseEntity<ApiResponse<List<AttemptHistoryItemResponse>>> getAttemptHistory() {
        return ResponseEntity.ok(ApiResponse.ok(
                attemptService.getAttemptHistory(SecurityUtils.getCurrentUserId())));
    }

    @GetMapping("/{attemptId}")
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN', 'FACULTY')")
    @Operation(summary = "Retrieve attempt overview and remaining server time")
    public ResponseEntity<ApiResponse<AttemptOverviewResponse>> getAttempt(@PathVariable Long attemptId) {
        return ResponseEntity.ok(ApiResponse.ok(
                attemptService.getAttemptOverview(attemptId, SecurityUtils.getCurrentPrincipal())));
    }

    @GetMapping("/{attemptId}/resume")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Resume an in-progress attempt with all saved answers and server remaining time")
    public ResponseEntity<ApiResponse<AttemptOverviewResponse>> resumeAttempt(@PathVariable Long attemptId) {
        return ResponseEntity.ok(ApiResponse.ok("Attempt resumed successfully",
                attemptService.resumeAttempt(attemptId, SecurityUtils.getCurrentUserId())));
    }

    @PutMapping("/{attemptId}/answers")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Save or autosave one or more answers for an active attempt")
    public ResponseEntity<ApiResponse<SaveAnswersResponse>> saveAnswers(
            @PathVariable Long attemptId,
            @Valid @RequestBody SaveAnswersRequest request
    ) {
        SaveAnswersResponse response = attemptService.saveAnswers(
                attemptId, SecurityUtils.getCurrentUserId(), request);
        return ResponseEntity.ok(ApiResponse.ok("Answers saved successfully", response));
    }

    @PostMapping("/{attemptId}/submit")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Manually submit an active examination attempt")
    public ResponseEntity<ApiResponse<AttemptSubmissionResponse>> submitAttempt(@PathVariable Long attemptId) {
        AttemptSubmissionResponse response = attemptService.submitAttempt(
                attemptId, SecurityUtils.getCurrentUserId());
        return ResponseEntity.ok(ApiResponse.ok("Examination submitted successfully", response));
    }

    @GetMapping("/{attemptId}/questions")
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN', 'FACULTY')")
    @Operation(summary = "Retrieve all questions for an active attempt in their persisted order")
    public ResponseEntity<ApiResponse<List<AttemptQuestionItemResponse>>> getAttemptQuestions(
            @PathVariable Long attemptId
    ) {
        return ResponseEntity.ok(ApiResponse.ok(
                attemptService.getAttemptQuestions(attemptId, SecurityUtils.getCurrentPrincipal())));
    }

    @GetMapping("/{attemptId}/questions/{questionId}")
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN', 'FACULTY')")
    @Operation(summary = "Retrieve a specific question by its attempt-specific testQuestionId with prev/next links")
    public ResponseEntity<ApiResponse<AttemptQuestionItemResponse>> getAttemptQuestion(
            @PathVariable Long attemptId,
            @Parameter(description = "Attempt-specific testQuestionId (not bank questionId)") @PathVariable Long questionId
    ) {
        return ResponseEntity.ok(ApiResponse.ok(
                attemptService.getAttemptQuestion(attemptId, questionId, SecurityUtils.getCurrentPrincipal())));
    }

    @GetMapping("/{attemptId}/sections")
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN', 'FACULTY')")
    @Operation(summary = "Retrieve section-wise questions for an active attempt")
    public ResponseEntity<ApiResponse<List<AttemptSectionQuestionsResponse>>> getAttemptSections(
            @PathVariable Long attemptId
    ) {
        return ResponseEntity.ok(ApiResponse.ok(
                attemptService.getAttemptSections(attemptId, SecurityUtils.getCurrentPrincipal())));
    }

    @GetMapping("/{attemptId}/timer")
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN', 'FACULTY')")
    @Operation(summary = "Retrieve server-calculated remaining time and expiry status")
    public ResponseEntity<ApiResponse<AttemptTimerResponse>> getTimer(@PathVariable Long attemptId) {
        return ResponseEntity.ok(ApiResponse.ok(
                attemptService.getTimer(attemptId, SecurityUtils.getCurrentPrincipal())));
    }

    @PutMapping("/{attemptId}/questions/{questionId}/review")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Mark a question for review during an active attempt")
    public ResponseEntity<ApiResponse<AttemptQuestionItemResponse>> markForReview(
            @PathVariable Long attemptId,
            @Parameter(description = "Attempt-specific testQuestionId") @PathVariable Long questionId
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Question marked for review",
                attemptService.setQuestionReviewStatus(
                        attemptId, questionId, SecurityUtils.getCurrentUserId(), true)));
    }

    @DeleteMapping("/{attemptId}/questions/{questionId}/review")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Remove mark-for-review status from a question")
    public ResponseEntity<ApiResponse<AttemptQuestionItemResponse>> unmarkForReview(
            @PathVariable Long attemptId,
            @Parameter(description = "Attempt-specific testQuestionId") @PathVariable Long questionId
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Review mark removed",
                attemptService.setQuestionReviewStatus(
                        attemptId, questionId, SecurityUtils.getCurrentUserId(), false)));
    }
}
