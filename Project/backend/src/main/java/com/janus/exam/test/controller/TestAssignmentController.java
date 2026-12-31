package com.janus.exam.test.controller;

import com.janus.exam.common.response.ApiResponse;
import com.janus.exam.security.SecurityUtils;
import com.janus.exam.test.dto.AssignTestRequest;
import com.janus.exam.test.dto.AssignedTestSummaryResponse;
import com.janus.exam.test.dto.TestAssignmentResponse;
import com.janus.exam.test.service.TestAssignmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST endpoints for assigning published examinations to batches/students and listing student-assigned exams.
 */
@RestController
@RequestMapping("/api/v1/tests")
@Tag(name = "Examination Assignment", description = "Assign published tests to batches or students and view active assignments")
public class TestAssignmentController {

    private final TestAssignmentService assignmentService;

    public TestAssignmentController(TestAssignmentService assignmentService) {
        this.assignmentService = assignmentService;
    }

    @PostMapping("/{id}/assign")
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY')")
    @Operation(summary = "Assign a published examination to batch(es) and/or individual student(s)")
    public ResponseEntity<ApiResponse<List<TestAssignmentResponse>>> assignTest(
            @PathVariable Long id,
            @Valid @RequestBody AssignTestRequest request
    ) {
        List<TestAssignmentResponse> created = assignmentService.assignTest(
                id, SecurityUtils.getCurrentPrincipal(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Test assigned successfully", created));
    }

    @GetMapping("/{id}/assignments")
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY')")
    @Operation(summary = "View all batch and student assignments for a test")
    public ResponseEntity<ApiResponse<List<TestAssignmentResponse>>> getAssignmentsForTest(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(
                assignmentService.getAssignmentsForTest(id, SecurityUtils.getCurrentPrincipal())));
    }

    @GetMapping("/assignments/student/{studentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY')")
    @Operation(summary = "View all examination assignments for a specific student (ADMIN sees all; FACULTY sees own tests)")
    public ResponseEntity<ApiResponse<List<TestAssignmentResponse>>> getAssignmentsForStudent(
            @PathVariable Long studentId
    ) {
        return ResponseEntity.ok(ApiResponse.ok(
                assignmentService.getAssignmentsForStudent(studentId, SecurityUtils.getCurrentPrincipal())));
    }

    @DeleteMapping("/{id}/assignments/{assignmentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY')")
    @Operation(summary = "Remove an assignment if no attempt has been started for it")
    public ResponseEntity<Void> removeAssignment(
            @PathVariable Long id,
            @PathVariable Long assignmentId
    ) {
        assignmentService.removeAssignment(id, assignmentId, SecurityUtils.getCurrentPrincipal());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/assigned")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "List examinations assigned to the current student during their active window")
    public ResponseEntity<ApiResponse<List<AssignedTestSummaryResponse>>> getMyAssignedTests() {
        return ResponseEntity.ok(ApiResponse.ok(
                assignmentService.getMyActiveAssignedTests(SecurityUtils.getCurrentUserId())));
    }
}
