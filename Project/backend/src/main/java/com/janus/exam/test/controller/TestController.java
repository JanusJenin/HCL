package com.janus.exam.test.controller;

import com.janus.exam.common.response.ApiResponse;
import com.janus.exam.security.SecurityUtils;
import com.janus.exam.test.dto.AddQuestionsByFilterRequest;
import com.janus.exam.test.dto.CreateTestRequest;
import com.janus.exam.test.dto.TestDetailResponse;
import com.janus.exam.test.dto.TestQuestionRequest;
import com.janus.exam.test.dto.TestSectionRequest;
import com.janus.exam.test.dto.TestSummaryResponse;
import com.janus.exam.test.dto.UpdateTestRequest;
import com.janus.exam.test.entity.TestStatus;
import com.janus.exam.test.service.TestService;
import com.janus.exam.user.dto.PagedResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST endpoints for creating, configuring, scheduling, publishing, and closing examinations (ADMIN & FACULTY).
 */
@RestController
@RequestMapping("/api/v1/tests")
@PreAuthorize("hasAnyRole('ADMIN', 'FACULTY')")
@Tag(name = "Examination & Test Management", description = "Create, schedule, configure sections/questions, publish, and close tests")
public class TestController {

    private final TestService testService;

    public TestController(TestService testService) {
        this.testService = testService;
    }

    @PostMapping
    @Operation(summary = "Create a new examination in DRAFT status")
    public ResponseEntity<ApiResponse<TestDetailResponse>> createTest(@Valid @RequestBody CreateTestRequest request) {
        TestDetailResponse created = testService.createTest(SecurityUtils.getCurrentUserId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Test created successfully", created));
    }

    @GetMapping
    @Operation(summary = "List and filter examinations with pagination")
    public ResponseEntity<ApiResponse<PagedResponse<TestSummaryResponse>>> listTests(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String subject,
            @RequestParam(required = false) TestStatus status,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return ResponseEntity.ok(ApiResponse.ok(
                testService.listTests(keyword, subject, status, pageable, SecurityUtils.getCurrentPrincipal())));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get examination details including sections and mapped questions")
    public ResponseEntity<ApiResponse<TestDetailResponse>> getTestById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(
                testService.getTestById(id, SecurityUtils.getCurrentPrincipal())));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a DRAFT examination's metadata, schedule, or scoring settings")
    public ResponseEntity<ApiResponse<TestDetailResponse>> updateTest(
            @PathVariable Long id,
            @Valid @RequestBody UpdateTestRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Test updated successfully",
                testService.updateTest(id, request, SecurityUtils.getCurrentPrincipal())));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a DRAFT examination")
    public ResponseEntity<Void> deleteDraftTest(@PathVariable Long id) {
        testService.deleteDraftTest(id, SecurityUtils.getCurrentPrincipal());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/sections")
    @Operation(summary = "Add a section to a DRAFT examination")
    public ResponseEntity<ApiResponse<TestDetailResponse>> addSection(
            @PathVariable Long id,
            @Valid @RequestBody TestSectionRequest request
    ) {
        TestDetailResponse updated = testService.addSection(id, request, SecurityUtils.getCurrentPrincipal());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Section added successfully", updated));
    }

    @PutMapping("/{id}/sections/{sectionId}")
    @Operation(summary = "Update a section in a DRAFT examination")
    public ResponseEntity<ApiResponse<TestDetailResponse>> updateSection(
            @PathVariable Long id,
            @PathVariable Long sectionId,
            @Valid @RequestBody TestSectionRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Section updated successfully",
                testService.updateSection(id, sectionId, request, SecurityUtils.getCurrentPrincipal())));
    }

    @DeleteMapping("/{id}/sections/{sectionId}")
    @Operation(summary = "Remove a section from a DRAFT examination")
    public ResponseEntity<ApiResponse<TestDetailResponse>> deleteSection(
            @PathVariable Long id,
            @PathVariable Long sectionId
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Section deleted successfully",
                testService.deleteSection(id, sectionId, SecurityUtils.getCurrentPrincipal())));
    }

    @PostMapping("/{id}/sections/{sectionId}/questions")
    @Operation(summary = "Add selected questions to a DRAFT examination section")
    public ResponseEntity<ApiResponse<TestDetailResponse>> addQuestionsToSection(
            @PathVariable Long id,
            @PathVariable Long sectionId,
            @Valid @RequestBody List<@Valid TestQuestionRequest> requests
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Questions added to section",
                testService.addQuestionsToSection(id, sectionId, requests, SecurityUtils.getCurrentPrincipal())));
    }

    @PostMapping("/{id}/sections/{sectionId}/questions/by-filter")
    @Operation(summary = "Select active questions from Question Bank using filters and add to section")
    public ResponseEntity<ApiResponse<TestDetailResponse>> addQuestionsByFilter(
            @PathVariable Long id,
            @PathVariable Long sectionId,
            @Valid @RequestBody AddQuestionsByFilterRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Filtered questions added to section",
                testService.addQuestionsByFilter(id, sectionId, request, SecurityUtils.getCurrentPrincipal())));
    }

    @DeleteMapping("/{id}/questions/{testQuestionId}")
    @Operation(summary = "Remove a mapped question from a DRAFT examination")
    public ResponseEntity<ApiResponse<TestDetailResponse>> removeQuestion(
            @PathVariable Long id,
            @PathVariable Long testQuestionId
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Question removed from test",
                testService.removeQuestionFromTest(id, testQuestionId, SecurityUtils.getCurrentPrincipal())));
    }

    @PostMapping("/{id}/publish")
    @Operation(summary = "Validate completeness and publish a DRAFT examination")
    public ResponseEntity<ApiResponse<TestDetailResponse>> publishTest(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Test published successfully",
                testService.publishTest(id, SecurityUtils.getCurrentPrincipal())));
    }

    @PostMapping("/{id}/close")
    @Operation(summary = "Close a PUBLISHED examination")
    public ResponseEntity<ApiResponse<TestDetailResponse>> closeTest(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Test closed successfully",
                testService.closeTest(id, SecurityUtils.getCurrentPrincipal())));
    }
}
