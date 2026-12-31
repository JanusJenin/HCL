package com.janus.exam.result.analytics;

import com.janus.exam.result.dto.SectionAnalyticsDto;
import com.janus.exam.result.dto.TopperEntryDto;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

/**
 * Immutable test analytics report constructed with the Builder design pattern.
 */
public final class ResultReport {

    private final Long testId;
    private final String testTitle;
    private final String subject;
    private final BigDecimal totalMarks;
    private final BigDecimal passingMarks;
    private final boolean resultsPublished;
    private final int totalEvaluatedStudents;
    private final int passedCount;
    private final int failedCount;
    private final BigDecimal passPercentage;
    private final BigDecimal averageMarks;
    private final BigDecimal highestMarks;
    private final BigDecimal lowestMarks;
    private final List<TopperEntryDto> toppers;
    private final List<SectionAnalyticsDto> sectionPerformance;
    private final Instant generatedAt;

    private ResultReport(Builder builder) {
        this.testId = Objects.requireNonNull(builder.testId, "testId must not be null");
        this.testTitle = Objects.requireNonNull(builder.testTitle, "testTitle must not be null");
        this.subject = Objects.requireNonNull(builder.subject, "subject must not be null");
        this.totalMarks = nonNullScale(builder.totalMarks);
        this.passingMarks = nonNullScale(builder.passingMarks);
        this.resultsPublished = builder.resultsPublished;
        this.totalEvaluatedStudents = builder.totalEvaluatedStudents;
        this.passedCount = builder.passedCount;
        this.failedCount = builder.failedCount;
        this.passPercentage = nonNullScale(builder.passPercentage);
        this.averageMarks = nonNullScale(builder.averageMarks);
        this.highestMarks = nonNullScale(builder.highestMarks);
        this.lowestMarks = nonNullScale(builder.lowestMarks);
        this.toppers = builder.toppers == null ? List.of() : List.copyOf(builder.toppers);
        this.sectionPerformance = builder.sectionPerformance == null
                ? List.of()
                : List.copyOf(builder.sectionPerformance);
        this.generatedAt = builder.generatedAt == null ? Instant.now() : builder.generatedAt;
    }

    private static BigDecimal nonNullScale(BigDecimal value) {
        return value == null ? BigDecimal.ZERO.setScale(2) : value;
    }

    public static Builder builder() {
        return new Builder();
    }

    public Long getTestId() {
        return testId;
    }

    public String getTestTitle() {
        return testTitle;
    }

    public String getSubject() {
        return subject;
    }

    public BigDecimal getTotalMarks() {
        return totalMarks;
    }

    public BigDecimal getPassingMarks() {
        return passingMarks;
    }

    public boolean isResultsPublished() {
        return resultsPublished;
    }

    public int getTotalEvaluatedStudents() {
        return totalEvaluatedStudents;
    }

    public int getPassedCount() {
        return passedCount;
    }

    public int getFailedCount() {
        return failedCount;
    }

    public BigDecimal getPassPercentage() {
        return passPercentage;
    }

    public BigDecimal getAverageMarks() {
        return averageMarks;
    }

    public BigDecimal getHighestMarks() {
        return highestMarks;
    }

    public BigDecimal getLowestMarks() {
        return lowestMarks;
    }

    public List<TopperEntryDto> getToppers() {
        return toppers;
    }

    public List<SectionAnalyticsDto> getSectionPerformance() {
        return sectionPerformance;
    }

    public Instant getGeneratedAt() {
        return generatedAt;
    }

    /**
     * Step-by-step Builder for constructing an immutable {@link ResultReport}.
     */
    public static final class Builder {

        private Long testId;
        private String testTitle;
        private String subject;
        private BigDecimal totalMarks;
        private BigDecimal passingMarks;
        private boolean resultsPublished;
        private int totalEvaluatedStudents;
        private int passedCount;
        private int failedCount;
        private BigDecimal passPercentage = BigDecimal.ZERO;
        private BigDecimal averageMarks = BigDecimal.ZERO;
        private BigDecimal highestMarks = BigDecimal.ZERO;
        private BigDecimal lowestMarks = BigDecimal.ZERO;
        private List<TopperEntryDto> toppers = List.of();
        private List<SectionAnalyticsDto> sectionPerformance = List.of();
        private Instant generatedAt;

        private Builder() {
        }

        public Builder testInfo(
                Long testId,
                String testTitle,
                String subject,
                BigDecimal totalMarks,
                BigDecimal passingMarks,
                boolean resultsPublished) {
            this.testId = testId;
            this.testTitle = testTitle;
            this.subject = subject;
            this.totalMarks = totalMarks;
            this.passingMarks = passingMarks;
            this.resultsPublished = resultsPublished;
            return this;
        }

        public Builder counts(int totalEvaluatedStudents, int passedCount, int failedCount) {
            this.totalEvaluatedStudents = totalEvaluatedStudents;
            this.passedCount = passedCount;
            this.failedCount = failedCount;
            return this;
        }

        public Builder marksSummary(
                BigDecimal passPercentage,
                BigDecimal averageMarks,
                BigDecimal highestMarks,
                BigDecimal lowestMarks) {
            this.passPercentage = passPercentage;
            this.averageMarks = averageMarks;
            this.highestMarks = highestMarks;
            this.lowestMarks = lowestMarks;
            return this;
        }

        public Builder toppers(List<TopperEntryDto> toppers) {
            this.toppers = toppers;
            return this;
        }

        public Builder sectionPerformance(List<SectionAnalyticsDto> sectionPerformance) {
            this.sectionPerformance = sectionPerformance;
            return this;
        }

        public Builder generatedAt(Instant generatedAt) {
            this.generatedAt = generatedAt;
            return this;
        }

        public ResultReport build() {
            return new ResultReport(this);
        }
    }
}
