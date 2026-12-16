package com.janus.exam.result.controller;

import com.janus.exam.common.response.ApiResponse;
import com.janus.exam.result.analytics.ResultReport;
import com.janus.exam.result.dto.CsvExportFile;
import com.janus.exam.result.dto.QuestionDifficultyDto;
import com.janus.exam.result.dto.SectionAnalyticsDto;
import com.janus.exam.result.dto.TopperEntryDto;
import com.janus.exam.result.service.AnalyticsService;
import com.janus.exam.security.SecurityUtils;
import com.janus.exam.user.dto.PagedResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST endpoints for test analytics reports, section & question difficulty metrics,
 * ranked topper lists, and UTF-8 CSV report downloads (ADMIN or owning FACULTY only).
 */
@RestController
@RequestMapping("/api/v1/tests/{testId}/analytics")
@PreAuthorize("hasAnyRole('ADMIN', 'FACULTY')")
@Tag(name = "Analytics & CSV Export", description = "Test analytics reports, difficulty index, section metrics, and CSV exports")
public class AnalyticsController {

    private static final MediaType TEXT_CSV_UTF8 = new MediaType("text", "csv", StandardCharsets.UTF_8);

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping
    @Operation(summary = "Get full ResultReport analytics summary for a test (ADMIN or owning FACULTY)")
    public ResponseEntity<ApiResponse<ResultReport>> getTestAnalytics(@PathVariable Long testId) {
        return ResponseEntity.ok(ApiResponse.ok(
                analyticsService.getTestAnalytics(testId, SecurityUtils.getCurrentPrincipal())));
    }

    @GetMapping("/toppers")
    @Operation(summary = "Get paginated ranked topper list for a test (ADMIN or owning FACULTY)")
    public ResponseEntity<ApiResponse<PagedResponse<TopperEntryDto>>> getToppers(
            @PathVariable Long testId,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return ResponseEntity.ok(ApiResponse.ok(
                analyticsService.getToppers(testId, pageable, SecurityUtils.getCurrentPrincipal())));
    }

    @GetMapping("/sections")
    @Operation(summary = "Get section-wise performance analytics for a test (ADMIN or owning FACULTY)")
    public ResponseEntity<ApiResponse<List<SectionAnalyticsDto>>> getSectionAnalytics(
            @PathVariable Long testId
    ) {
        return ResponseEntity.ok(ApiResponse.ok(
                analyticsService.getSectionAnalytics(testId, SecurityUtils.getCurrentPrincipal())));
    }

    @GetMapping("/questions")
    @Operation(summary = "Get question difficulty index analysis for a test (ADMIN or owning FACULTY)")
    public ResponseEntity<ApiResponse<List<QuestionDifficultyDto>>> getQuestionDifficultyAnalytics(
            @PathVariable Long testId
    ) {
        return ResponseEntity.ok(ApiResponse.ok(
                analyticsService.getQuestionDifficultyAnalytics(testId, SecurityUtils.getCurrentPrincipal())));
    }

    @GetMapping("/export/results")
    @Operation(
            summary = "Download student-wise test results as UTF-8 CSV",
            description = "Returns Content-Type: text/csv;charset=UTF-8 and Content-Disposition: attachment. Requires ADMIN or owning FACULTY."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "UTF-8 CSV file download",
                    content = @Content(mediaType = "text/csv", schema = @Schema(type = "string", format = "binary"))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Authentication required"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Only ADMIN or owning FACULTY authorized"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Test not found")
    })
    public ResponseEntity<byte[]> exportResultsCsv(
            @Parameter(description = "ID of the examination") @PathVariable Long testId) {
        return buildCsvResponse(
                analyticsService.exportResultsCsv(testId, SecurityUtils.getCurrentPrincipal()));
    }

    @GetMapping("/export/toppers")
    @Operation(
            summary = "Download ranked topper list as UTF-8 CSV",
            description = "Returns Content-Type: text/csv;charset=UTF-8 and Content-Disposition: attachment. Requires ADMIN or owning FACULTY."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "UTF-8 CSV file download",
                    content = @Content(mediaType = "text/csv", schema = @Schema(type = "string", format = "binary"))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Authentication required"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Only ADMIN or owning FACULTY authorized"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Test not found")
    })
    public ResponseEntity<byte[]> exportToppersCsv(
            @Parameter(description = "ID of the examination") @PathVariable Long testId) {
        return buildCsvResponse(
                analyticsService.exportToppersCsv(testId, SecurityUtils.getCurrentPrincipal()));
    }

    @GetMapping("/export/questions")
    @Operation(
            summary = "Download question difficulty analysis as UTF-8 CSV",
            description = "Returns Content-Type: text/csv;charset=UTF-8 and Content-Disposition: attachment. Requires ADMIN or owning FACULTY."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "UTF-8 CSV file download",
                    content = @Content(mediaType = "text/csv", schema = @Schema(type = "string", format = "binary"))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Authentication required"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Only ADMIN or owning FACULTY authorized"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Test not found")
    })
    public ResponseEntity<byte[]> exportQuestionsCsv(
            @Parameter(description = "ID of the examination") @PathVariable Long testId) {
        return buildCsvResponse(
                analyticsService.exportQuestionsCsv(testId, SecurityUtils.getCurrentPrincipal()));
    }

    @GetMapping("/export/sections")
    @Operation(
            summary = "Download section-wise performance analysis as UTF-8 CSV",
            description = "Returns Content-Type: text/csv;charset=UTF-8 and Content-Disposition: attachment. Requires ADMIN or owning FACULTY."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "UTF-8 CSV file download",
                    content = @Content(mediaType = "text/csv", schema = @Schema(type = "string", format = "binary"))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Authentication required"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Only ADMIN or owning FACULTY authorized"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Test not found")
    })
    public ResponseEntity<byte[]> exportSectionsCsv(
            @Parameter(description = "ID of the examination") @PathVariable Long testId) {
        return buildCsvResponse(
                analyticsService.exportSectionsCsv(testId, SecurityUtils.getCurrentPrincipal()));
    }

    private ResponseEntity<byte[]> buildCsvResponse(CsvExportFile file) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(TEXT_CSV_UTF8);
        headers.setContentDisposition(ContentDisposition.attachment().filename(file.filename()).build());
        headers.setContentLength(file.content().length);
        return ResponseEntity.ok()
                .headers(headers)
                .body(file.content());
    }
}
