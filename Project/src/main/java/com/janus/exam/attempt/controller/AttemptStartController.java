package com.janus.exam.attempt.controller;

import com.janus.exam.attempt.dto.AttemptOverviewResponse;
import com.janus.exam.attempt.service.AttemptService;
import com.janus.exam.common.response.ApiResponse;
import com.janus.exam.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Student endpoint to start an assigned examination attempt.
 */
@RestController
@RequestMapping("/api/v1/tests")
@Tag(name = "Examination Attempts", description = "Start, navigate, monitor timer, and mark questions for review")
public class AttemptStartController {

    private final AttemptService attemptService;

    public AttemptStartController(AttemptService attemptService) {
        this.attemptService = attemptService;
    }

    @GetMapping("/{testId}/start")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Start a new timed attempt for an assigned published examination")
    public ResponseEntity<ApiResponse<AttemptOverviewResponse>> startAttempt(@PathVariable Long testId) {
        AttemptOverviewResponse started = attemptService.startAttempt(testId, SecurityUtils.getCurrentUserId());
        return ResponseEntity.ok(ApiResponse.ok("Examination attempt started", started));
    }
}
