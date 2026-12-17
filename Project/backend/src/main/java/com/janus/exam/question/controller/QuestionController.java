package com.janus.exam.question.controller;

import com.janus.exam.common.response.ApiResponse;
import com.janus.exam.question.dto.CsvImportSummaryResponse;
import com.janus.exam.question.dto.QuestionRequest;
import com.janus.exam.question.dto.QuestionResponse;
import com.janus.exam.question.dto.UpdateQuestionTagsRequest;
import com.janus.exam.question.entity.DifficultyLevel;
import com.janus.exam.question.entity.QuestionType;
import com.janus.exam.question.service.QuestionService;
import com.janus.exam.security.SecurityUtils;
import com.janus.exam.user.dto.PagedResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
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
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * REST endpoints for managing the question bank (ADMIN and FACULTY access only).
 */
@RestController
@RequestMapping("/api/v1/questions")
@PreAuthorize("hasAnyRole('ADMIN', 'FACULTY')")
@Tag(name = "Question Bank", description = "Create, search, filter, tag, update, delete, and CSV-import questions")
public class QuestionController {

    private final QuestionService questionService;

    public QuestionController(QuestionService questionService) {
        this.questionService = questionService;
    }

    @PostMapping
    @Operation(summary = "Create a new MCQ, MULTI_SELECT, or TRUE_FALSE question")
    public ResponseEntity<ApiResponse<QuestionResponse>> createQuestion(@Valid @RequestBody QuestionRequest request) {
        QuestionResponse created = questionService.createQuestion(SecurityUtils.getCurrentUserId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Question created successfully", created));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get question details by ID")
    public ResponseEntity<ApiResponse<QuestionResponse>> getQuestionById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(questionService.getQuestionById(id)));
    }

    @GetMapping
    @Operation(summary = "List, search, and filter questions with pagination")
    public ResponseEntity<ApiResponse<PagedResponse<QuestionResponse>>> searchQuestions(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) QuestionType questionType,
            @RequestParam(required = false) DifficultyLevel difficulty,
            @RequestParam(required = false) String subject,
            @RequestParam(required = false) String tag,
            @RequestParam(required = false, defaultValue = "true") Boolean activeOnly,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return ResponseEntity.ok(ApiResponse.ok(
                questionService.searchQuestions(keyword, questionType, difficulty, subject, tag, activeOnly, pageable)));
    }

    @GetMapping("/by-tag/{tagName}")
    @Operation(summary = "Retrieve active questions assigned to a specific tag")
    public ResponseEntity<ApiResponse<PagedResponse<QuestionResponse>>> getQuestionsByTag(
            @PathVariable String tagName,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return ResponseEntity.ok(ApiResponse.ok(questionService.getQuestionsByTag(tagName, pageable)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing question and its options/tags")
    public ResponseEntity<ApiResponse<QuestionResponse>> updateQuestion(
            @PathVariable Long id,
            @Valid @RequestBody QuestionRequest request
    ) {
        QuestionResponse updated = questionService.updateQuestion(
                id, request, SecurityUtils.getCurrentPrincipal());
        return ResponseEntity.ok(ApiResponse.ok("Question updated successfully", updated));
    }

    @PutMapping("/{id}/tags")
    @Operation(summary = "Assign or replace tags on an existing question")
    public ResponseEntity<ApiResponse<QuestionResponse>> updateQuestionTags(
            @PathVariable Long id,
            @Valid @RequestBody UpdateQuestionTagsRequest request
    ) {
        QuestionResponse updated = questionService.updateQuestionTags(
                id, request, SecurityUtils.getCurrentPrincipal());
        return ResponseEntity.ok(ApiResponse.ok("Question tags updated successfully", updated));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Safely delete (or archive if used in tests) a question")
    public ResponseEntity<Void> deleteQuestion(@PathVariable Long id) {
        questionService.deleteQuestion(id, SecurityUtils.getCurrentPrincipal());
        return ResponseEntity.noContent().build();
    }

    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Bulk import questions from a CSV file", description = "Accepts a 12-column UTF-8 CSV file (MCQ, MULTI_SELECT, TRUE_FALSE) and returns imported IDs plus per-row errors.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "CSV processed with import summary"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Empty file or invalid CSV header"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Authentication required"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Only ADMIN or FACULTY authorized"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "413", description = "Uploaded CSV file exceeds max allowed size"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "415", description = "Expected multipart/form-data request")
    })
    public ResponseEntity<ApiResponse<CsvImportSummaryResponse>> importCsv(
            @Parameter(description = "UTF-8 CSV file matching samples/sample_questions.csv")
            @RequestPart("file") MultipartFile file
    ) {
        CsvImportSummaryResponse summary = questionService.importQuestionsFromCsv(
                SecurityUtils.getCurrentUserId(), file);
        return ResponseEntity.ok(ApiResponse.ok("CSV import processed", summary));
    }
}
