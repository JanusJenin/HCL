package com.janus.exam.result;

import com.janus.exam.result.analytics.CsvReportExporter;
import com.janus.exam.result.analytics.ResultReport;
import com.janus.exam.result.dto.CsvExportFile;
import com.janus.exam.result.dto.QuestionDifficultyDto;
import com.janus.exam.result.dto.SectionAnalyticsDto;
import com.janus.exam.result.dto.TopperEntryDto;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ResultReportBuilderAndCsvTest {

    @Test
    void resultReportBuilderBuildsImmutableReport() {
        TopperEntryDto topper = new TopperEntryDto(
                1, 10L, 20L, "Alice, Topper", "R001", "CSE-A",
                new BigDecimal("18.50"), new BigDecimal("20.00"), new BigDecimal("92.50"),
                true, true, Instant.parse("2026-04-01T10:15:00Z"), Instant.parse("2026-04-01T10:16:00Z"));

        SectionAnalyticsDto section = new SectionAnalyticsDto(
                1L, "Section \"A\"", 1, 5, new BigDecimal("20.00"),
                new BigDecimal("18.50"), new BigDecimal("18.50"), new BigDecimal("18.50"),
                new BigDecimal("92.50"), 1);

        ResultReport report = ResultReport.builder()
                .testInfo(5L, "Core Java", "Java", new BigDecimal("20.00"), new BigDecimal("10.00"), true)
                .counts(1, 1, 0)
                .marksSummary(new BigDecimal("100.00"), new BigDecimal("18.50"),
                        new BigDecimal("18.50"), new BigDecimal("18.50"))
                .toppers(List.of(topper))
                .sectionPerformance(List.of(section))
                .generatedAt(Instant.parse("2026-04-01T10:20:00Z"))
                .build();

        assertThat(report.getTestId()).isEqualTo(5L);
        assertThat(report.getTotalEvaluatedStudents()).isEqualTo(1);
        assertThat(report.getPassPercentage()).isEqualByComparingTo("100.00");
        assertThat(report.getToppers()).hasSize(1);
        assertThat(report.getSectionPerformance()).hasSize(1);

        assertThatThrownBy(() -> report.getToppers().add(topper))
                .isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> report.getSectionPerformance().add(section))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void csvEscapingHandlesCommasQuotesNewlinesUtf8AndSafeFilenames() {
        assertThat(CsvReportExporter.escapeField(null)).isEqualTo("");
        assertThat(CsvReportExporter.escapeField("-1.25")).isEqualTo("-1.25");
        assertThat(CsvReportExporter.escapeField("Doe, Jane")).isEqualTo("\"Doe, Jane\"");
        assertThat(CsvReportExporter.escapeField("Say \"Hi\"")).isEqualTo("\"Say \"\"Hi\"\"\"");
        assertThat(CsvReportExporter.escapeField("Line1\nLine2")).isEqualTo("\"Line1\nLine2\"");
        assertThat(CsvReportExporter.escapeField("Line1\r\nLine2")).isEqualTo("\"Line1\r\nLine2\"");

        String safeName = CsvReportExporter.buildSafeFilename(7L, "../../Java Exam: Midterm (2026)!", "questions");
        assertThat(safeName).isEqualTo("test-7-java-exam-midterm-2026-questions.csv");

        CsvReportExporter exporter = new CsvReportExporter();
        CsvExportFile csv = exporter.exportQuestions(7L, "UTF-8 Éxam", List.of(
                new QuestionDifficultyDto(11L, 22L, "Müller, \"Q1\"\nLine2", "MCQ", "MEDIUM",
                        4, 3, new BigDecimal("75.00"), "EASY")
        ));

        String text = new String(csv.content(), StandardCharsets.UTF_8);
        assertThat(text).contains("Test Question ID,Question ID,Question Title");
        assertThat(text).contains("\"Müller, \"\"Q1\"\"\nLine2\"");
        assertThat(text).contains("75.00,EASY");
    }
}
