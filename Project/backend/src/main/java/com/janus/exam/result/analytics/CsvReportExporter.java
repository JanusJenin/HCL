package com.janus.exam.result.analytics;

import com.janus.exam.result.dto.CsvExportFile;
import com.janus.exam.result.dto.QuestionDifficultyDto;
import com.janus.exam.result.dto.SectionAnalyticsDto;
import com.janus.exam.result.dto.TopperEntryDto;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Component;

/**
 * Generates RFC 4180 compliant UTF-8 CSV reports for test analytics, toppers, questions, and sections.
 * Never exports passwords, tokens, contact details, or correct answers.
 */
@Component
public class CsvReportExporter {

    private static final String[] RESULTS_HEADERS = {
            "Test ID", "Test Title", "Subject", "Rank", "Attempt ID", "Student ID",
            "Roll Number", "Student Name", "Batch Code", "Obtained Marks", "Total Marks",
            "Percentage", "Status", "Published", "Submitted At", "Evaluated At"
    };

    private static final String[] TOPPERS_HEADERS = {
            "Rank", "Attempt ID", "Student ID", "Roll Number", "Student Name",
            "Batch Code", "Obtained Marks", "Total Marks", "Percentage", "Status", "Published", "Submitted At"
    };

    private static final String[] QUESTIONS_HEADERS = {
            "Test Question ID", "Question ID", "Question Title", "Question Type",
            "Configured Difficulty", "Valid Responses", "Correct Count",
            "Difficulty Index (%)", "Interpretation"
    };

    private static final String[] SECTIONS_HEADERS = {
            "Section ID", "Section Title", "Display Order", "Question Count",
            "Max Marks", "Evaluated Attempts", "Average Obtained Marks",
            "Highest Obtained Marks", "Lowest Obtained Marks", "Performance (%)"
    };

    public CsvExportFile exportResults(ResultReport report) {
        StringBuilder csv = new StringBuilder();
        appendRow(csv, RESULTS_HEADERS);
        for (TopperEntryDto entry : report.getToppers()) {
            appendRow(csv,
                    String.valueOf(report.getTestId()),
                    report.getTestTitle(),
                    report.getSubject(),
                    String.valueOf(entry.rank()),
                    String.valueOf(entry.attemptId()),
                    String.valueOf(entry.studentId()),
                    entry.rollNumber(),
                    entry.studentName(),
                    entry.batchCode(),
                    formatDecimal(entry.obtainedMarks()),
                    formatDecimal(entry.totalMarks()),
                    formatDecimal(entry.percentage()),
                    entry.passed() ? "PASS" : "FAIL",
                    String.valueOf(entry.published()),
                    formatInstant(entry.submittedAt()),
                    formatInstant(entry.evaluatedAt()));
        }
        String filename = buildSafeFilename(report.getTestId(), report.getTestTitle(), "results");
        return new CsvExportFile(filename, csv.toString().getBytes(StandardCharsets.UTF_8));
    }

    public CsvExportFile exportToppers(Long testId, String testTitle, List<TopperEntryDto> toppers) {
        StringBuilder csv = new StringBuilder();
        appendRow(csv, TOPPERS_HEADERS);
        for (TopperEntryDto entry : toppers) {
            appendRow(csv,
                    String.valueOf(entry.rank()),
                    String.valueOf(entry.attemptId()),
                    String.valueOf(entry.studentId()),
                    entry.rollNumber(),
                    entry.studentName(),
                    entry.batchCode(),
                    formatDecimal(entry.obtainedMarks()),
                    formatDecimal(entry.totalMarks()),
                    formatDecimal(entry.percentage()),
                    entry.passed() ? "PASS" : "FAIL",
                    String.valueOf(entry.published()),
                    formatInstant(entry.submittedAt()));
        }
        String filename = buildSafeFilename(testId, testTitle, "toppers");
        return new CsvExportFile(filename, csv.toString().getBytes(StandardCharsets.UTF_8));
    }

    public CsvExportFile exportQuestions(Long testId, String testTitle, List<QuestionDifficultyDto> questions) {
        StringBuilder csv = new StringBuilder();
        appendRow(csv, QUESTIONS_HEADERS);
        for (QuestionDifficultyDto q : questions) {
            appendRow(csv,
                    String.valueOf(q.testQuestionId()),
                    String.valueOf(q.questionId()),
                    q.questionTitle(),
                    q.questionType(),
                    q.configuredDifficulty(),
                    String.valueOf(q.validResponses()),
                    String.valueOf(q.correctCount()),
                    formatDecimal(q.difficultyIndex()),
                    q.interpretation());
        }
        String filename = buildSafeFilename(testId, testTitle, "questions");
        return new CsvExportFile(filename, csv.toString().getBytes(StandardCharsets.UTF_8));
    }

    public CsvExportFile exportSections(Long testId, String testTitle, List<SectionAnalyticsDto> sections) {
        StringBuilder csv = new StringBuilder();
        appendRow(csv, SECTIONS_HEADERS);
        for (SectionAnalyticsDto sec : sections) {
            appendRow(csv,
                    String.valueOf(sec.sectionId()),
                    sec.sectionTitle(),
                    String.valueOf(sec.displayOrder()),
                    String.valueOf(sec.questionCount()),
                    formatDecimal(sec.maxMarks()),
                    String.valueOf(sec.evaluatedAttempts()),
                    formatDecimal(sec.averageObtainedMarks()),
                    formatDecimal(sec.highestObtainedMarks()),
                    formatDecimal(sec.lowestObtainedMarks()),
                    formatDecimal(sec.performancePercentage()));
        }
        String filename = buildSafeFilename(testId, testTitle, "sections");
        return new CsvExportFile(filename, csv.toString().getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Escapes a single CSV field per RFC 4180 (quotes fields containing comma, quote, CR, or LF).
     */
    public static String escapeField(String value) {
        if (value == null) {
            return "";
        }
        boolean needsQuotes = value.indexOf(',') >= 0
                || value.indexOf('"') >= 0
                || value.indexOf('\n') >= 0
                || value.indexOf('\r') >= 0;
        if (!needsQuotes) {
            return value;
        }
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    /**
     * Builds a path-traversal-free ASCII filename ending in .csv.
     */
    public static String buildSafeFilename(Long testId, String testTitle, String reportType) {
        String slug = testTitle == null ? "test" : testTitle.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-+|-+$", "");
        if (slug.isEmpty()) {
            slug = "test";
        }
        if (slug.length() > 40) {
            slug = slug.substring(0, 40).replaceAll("-+$", "");
        }
        return "test-" + testId + "-" + slug + "-" + reportType + ".csv";
    }

    private static void appendRow(StringBuilder sb, String... values) {
        for (int i = 0; i < values.length; i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(escapeField(values[i]));
        }
        sb.append("\r\n");
    }

    private static String formatDecimal(BigDecimal value) {
        return value == null ? "0.00" : value.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    private static String formatInstant(Instant instant) {
        return instant == null ? "" : instant.toString();
    }
}
