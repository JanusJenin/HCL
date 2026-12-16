package com.janus.exam.result.service;

import com.janus.exam.attempt.entity.AttemptAnswer;
import com.janus.exam.attempt.repository.AttemptAnswerRepository;
import com.janus.exam.common.exception.ResourceNotFoundException;
import com.janus.exam.result.analytics.CsvReportExporter;
import com.janus.exam.result.analytics.ResultReport;
import com.janus.exam.result.dto.CsvExportFile;
import com.janus.exam.result.dto.QuestionDifficultyDto;
import com.janus.exam.result.dto.SectionAnalyticsDto;
import com.janus.exam.result.dto.TopperEntryDto;
import com.janus.exam.result.entity.EvaluationStatus;
import com.janus.exam.result.entity.Result;
import com.janus.exam.result.repository.ResultRepository;
import com.janus.exam.security.UserPrincipal;
import com.janus.exam.test.entity.Test;
import com.janus.exam.test.entity.TestQuestion;
import com.janus.exam.test.entity.TestSection;
import com.janus.exam.test.repository.TestQuestionRepository;
import com.janus.exam.test.repository.TestRepository;
import com.janus.exam.test.service.TestAccessValidator;
import com.janus.exam.user.dto.PagedResponse;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Read-only analytics engine computing ResultReport aggregates, rankings,
 * section performance, question difficulty indices, and CSV exports using Java Streams and BigDecimal.
 */
@Service
@Transactional(readOnly = true)
public class AnalyticsServiceImpl implements AnalyticsService {

    private static final BigDecimal ONE_HUNDRED = BigDecimal.valueOf(100);
    private static final BigDecimal EASY_THRESHOLD = new BigDecimal("70.00");
    private static final BigDecimal MEDIUM_THRESHOLD = new BigDecimal("40.00");

    private final TestRepository testRepository;
    private final TestQuestionRepository testQuestionRepository;
    private final ResultRepository resultRepository;
    private final AttemptAnswerRepository attemptAnswerRepository;
    private final TestAccessValidator testAccessValidator;
    private final CsvReportExporter csvReportExporter;

    public AnalyticsServiceImpl(
            TestRepository testRepository,
            TestQuestionRepository testQuestionRepository,
            ResultRepository resultRepository,
            AttemptAnswerRepository attemptAnswerRepository,
            TestAccessValidator testAccessValidator,
            CsvReportExporter csvReportExporter) {
        this.testRepository = testRepository;
        this.testQuestionRepository = testQuestionRepository;
        this.resultRepository = resultRepository;
        this.attemptAnswerRepository = attemptAnswerRepository;
        this.testAccessValidator = testAccessValidator;
        this.csvReportExporter = csvReportExporter;
    }

    @Override
    public ResultReport getTestAnalytics(Long testId, UserPrincipal principal) {
        Test test = loadAuthorizedTest(testId, principal);
        List<Result> results = resultRepository.findCompletedByTestIdOrderByScoreDesc(
                testId, EvaluationStatus.COMPLETED);
        List<TopperEntryDto> rankedToppers = buildRankedToppers(results);
        List<SectionAnalyticsDto> sections = computeSectionAnalytics(test, results);
        return buildReport(test, results, rankedToppers, sections);
    }

    @Override
    public PagedResponse<TopperEntryDto> getToppers(Long testId, Pageable pageable, UserPrincipal principal) {
        loadAuthorizedTest(testId, principal);
        List<Result> results = resultRepository.findCompletedByTestIdOrderByScoreDesc(
                testId, EvaluationStatus.COMPLETED);
        List<TopperEntryDto> ranked = buildRankedToppers(results);

        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), ranked.size());
        List<TopperEntryDto> pageContent = start >= ranked.size() ? List.of() : ranked.subList(start, end);
        return PagedResponse.from(new PageImpl<>(pageContent, pageable, ranked.size()));
    }

    @Override
    public List<SectionAnalyticsDto> getSectionAnalytics(Long testId, UserPrincipal principal) {
        Test test = loadAuthorizedTest(testId, principal);
        List<Result> results = resultRepository.findCompletedByTestIdOrderByScoreDesc(
                testId, EvaluationStatus.COMPLETED);
        return computeSectionAnalytics(test, results);
    }

    @Override
    public List<QuestionDifficultyDto> getQuestionDifficultyAnalytics(Long testId, UserPrincipal principal) {
        loadAuthorizedTest(testId, principal);
        List<TestQuestion> mappedQuestions = testQuestionRepository.findByTestIdWithQuestion(testId);
        if (mappedQuestions.isEmpty()) {
            return List.of();
        }
        List<AttemptAnswer> evaluatedAnswers = attemptAnswerRepository.findEvaluatedAnswersByTestId(
                testId, EvaluationStatus.COMPLETED);

        Map<Long, List<AttemptAnswer>> answersByTqId = evaluatedAnswers.stream()
                .collect(Collectors.groupingBy(aa -> aa.getTestQuestion().getId()));

        return mappedQuestions.stream()
                .map(tq -> buildQuestionDifficulty(tq, answersByTqId.getOrDefault(tq.getId(), List.of())))
                .toList();
    }

    @Override
    public CsvExportFile exportResultsCsv(Long testId, UserPrincipal principal) {
        ResultReport report = getTestAnalytics(testId, principal);
        return csvReportExporter.exportResults(report);
    }

    @Override
    public CsvExportFile exportToppersCsv(Long testId, UserPrincipal principal) {
        Test test = loadAuthorizedTest(testId, principal);
        List<Result> results = resultRepository.findCompletedByTestIdOrderByScoreDesc(
                testId, EvaluationStatus.COMPLETED);
        List<TopperEntryDto> toppers = buildRankedToppers(results);
        return csvReportExporter.exportToppers(test.getId(), test.getTitle(), toppers);
    }

    @Override
    public CsvExportFile exportQuestionsCsv(Long testId, UserPrincipal principal) {
        Test test = loadAuthorizedTest(testId, principal);
        List<QuestionDifficultyDto> questions = getQuestionDifficultyAnalytics(testId, principal);
        return csvReportExporter.exportQuestions(test.getId(), test.getTitle(), questions);
    }

    @Override
    public CsvExportFile exportSectionsCsv(Long testId, UserPrincipal principal) {
        Test test = loadAuthorizedTest(testId, principal);
        List<Result> results = resultRepository.findCompletedByTestIdOrderByScoreDesc(
                testId, EvaluationStatus.COMPLETED);
        List<SectionAnalyticsDto> sections = computeSectionAnalytics(test, results);
        return csvReportExporter.exportSections(test.getId(), test.getTitle(), sections);
    }

    private Test loadAuthorizedTest(Long testId, UserPrincipal principal) {
        Test test = testRepository.findByIdWithSections(testId)
                .orElseThrow(() -> new ResourceNotFoundException("Test not found with id: " + testId));
        testAccessValidator.requireAdminOrTestOwner(test, principal);
        return test;
    }

    private ResultReport buildReport(
            Test test,
            List<Result> results,
            List<TopperEntryDto> rankedToppers,
            List<SectionAnalyticsDto> sections) {

        int total = results.size();
        int passed = (int) results.stream().filter(Result::isPassed).count();
        int failed = total - passed;

        BigDecimal passPct = total == 0
                ? zero2()
                : BigDecimal.valueOf(passed)
                        .multiply(ONE_HUNDRED)
                        .divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP);

        BigDecimal sumMarks = results.stream()
                .map(Result::getObtainedMarks)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal avgMarks = total == 0
                ? zero2()
                : sumMarks.divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP);

        BigDecimal highestMarks = results.stream()
                .map(Result::getObtainedMarks)
                .max(Comparator.naturalOrder())
                .orElse(zero2())
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal lowestMarks = results.stream()
                .map(Result::getObtainedMarks)
                .min(Comparator.naturalOrder())
                .orElse(zero2())
                .setScale(2, RoundingMode.HALF_UP);

        return ResultReport.builder()
                .testInfo(
                        test.getId(),
                        test.getTitle(),
                        test.getSubject(),
                        test.getTotalMarks(),
                        test.getPassingMarks(),
                        test.isResultsPublished())
                .counts(total, passed, failed)
                .marksSummary(passPct, avgMarks, highestMarks, lowestMarks)
                .toppers(rankedToppers)
                .sectionPerformance(sections)
                .generatedAt(Instant.now())
                .build();
    }

    /**
     * Computes standard competition rankings (1, 1, 3) on results sorted by obtainedMarks DESC.
     */
    private List<TopperEntryDto> buildRankedToppers(List<Result> sortedResults) {
        List<TopperEntryDto> ranked = new ArrayList<>(sortedResults.size());
        BigDecimal previousScore = null;
        int currentRank = 0;

        for (int i = 0; i < sortedResults.size(); i++) {
            Result r = sortedResults.get(i);
            BigDecimal score = r.getObtainedMarks().setScale(2, RoundingMode.HALF_UP);
            if (previousScore == null || score.compareTo(previousScore) != 0) {
                currentRank = i + 1;
                previousScore = score;
            }
            ranked.add(new TopperEntryDto(
                    currentRank,
                    r.getAttempt().getId(),
                    r.getStudent().getId(),
                    r.getStudent().getUser().getFullName(),
                    r.getStudent().getRollNumber(),
                    r.getStudent().getBatch().getCode(),
                    score,
                    r.getTotalMarks().setScale(2, RoundingMode.HALF_UP),
                    r.getPercentage().setScale(2, RoundingMode.HALF_UP),
                    r.isPassed(),
                    r.isPublished(),
                    r.getAttempt().getSubmittedAt(),
                    r.getEvaluatedAt()));
        }
        return ranked;
    }

    private List<SectionAnalyticsDto> computeSectionAnalytics(Test test, List<Result> results) {
        List<TestSection> orderedSections = test.getSections().stream()
                .sorted(Comparator.comparingInt(TestSection::getDisplayOrder))
                .toList();
        if (orderedSections.isEmpty()) {
            return List.of();
        }

        List<TestQuestion> mappedQuestions = testQuestionRepository.findByTestIdWithQuestion(test.getId());
        Map<Long, List<TestQuestion>> questionsBySection = mappedQuestions.stream()
                .collect(Collectors.groupingBy(tq -> tq.getSection().getId()));

        List<Long> evaluatedAttemptIds = results.stream()
                .map(r -> r.getAttempt().getId())
                .toList();

        Map<Long, Map<Long, BigDecimal>> marksBySectionThenAttempt = evaluatedAttemptIds.isEmpty()
                ? Map.of()
                : attemptAnswerRepository.findEvaluatedAnswersByTestId(test.getId(), EvaluationStatus.COMPLETED)
                        .stream()
                        .collect(Collectors.groupingBy(
                                aa -> aa.getTestQuestion().getSection().getId(),
                                Collectors.groupingBy(
                                        aa -> aa.getAttempt().getId(),
                                        Collectors.mapping(
                                                aa -> aa.getMarksAwarded() == null
                                                        ? BigDecimal.ZERO
                                                        : aa.getMarksAwarded(),
                                                Collectors.reducing(BigDecimal.ZERO, BigDecimal::add)))));

        return orderedSections.stream()
                .map(sec -> buildSectionDto(
                        sec,
                        questionsBySection.getOrDefault(sec.getId(), List.of()),
                        evaluatedAttemptIds,
                        marksBySectionThenAttempt.getOrDefault(sec.getId(), Map.of())))
                .toList();
    }

    private SectionAnalyticsDto buildSectionDto(
            TestSection section,
            List<TestQuestion> sectionQuestions,
            List<Long> evaluatedAttemptIds,
            Map<Long, BigDecimal> marksByAttempt) {

        int questionCount = sectionQuestions.size();
        BigDecimal maxMarks = sectionQuestions.isEmpty()
                ? section.getSectionMarks().setScale(2, RoundingMode.HALF_UP)
                : sectionQuestions.stream()
                        .map(TestQuestion::getMarks)
                        .reduce(BigDecimal.ZERO, BigDecimal::add)
                        .setScale(2, RoundingMode.HALF_UP);

        int attemptCount = evaluatedAttemptIds.size();
        if (attemptCount == 0) {
            return new SectionAnalyticsDto(
                    section.getId(),
                    section.getTitle(),
                    section.getDisplayOrder(),
                    questionCount,
                    maxMarks,
                    zero2(),
                    zero2(),
                    zero2(),
                    zero2(),
                    0);
        }

        List<BigDecimal> attemptScores = evaluatedAttemptIds.stream()
                .map(attemptId -> marksByAttempt.getOrDefault(attemptId, BigDecimal.ZERO))
                .toList();

        BigDecimal totalObtained = attemptScores.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal average = totalObtained.divide(BigDecimal.valueOf(attemptCount), 2, RoundingMode.HALF_UP);
        BigDecimal highest = attemptScores.stream().max(Comparator.naturalOrder()).orElse(zero2())
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal lowest = attemptScores.stream().min(Comparator.naturalOrder()).orElse(zero2())
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal performancePct = maxMarks.compareTo(BigDecimal.ZERO) > 0
                ? average.multiply(ONE_HUNDRED).divide(maxMarks, 2, RoundingMode.HALF_UP)
                : zero2();

        return new SectionAnalyticsDto(
                section.getId(),
                section.getTitle(),
                section.getDisplayOrder(),
                questionCount,
                maxMarks,
                average,
                highest,
                lowest,
                performancePct,
                attemptCount);
    }

    private QuestionDifficultyDto buildQuestionDifficulty(TestQuestion tq, List<AttemptAnswer> answers) {
        List<AttemptAnswer> validResponses = answers.stream()
                .filter(aa -> aa.getCorrect() != null)
                .toList();

        int validCount = validResponses.size();
        int correctCount = (int) validResponses.stream()
                .filter(aa -> Boolean.TRUE.equals(aa.getCorrect()))
                .count();

        BigDecimal difficultyIndex = validCount == 0
                ? zero2()
                : BigDecimal.valueOf(correctCount)
                        .multiply(ONE_HUNDRED)
                        .divide(BigDecimal.valueOf(validCount), 2, RoundingMode.HALF_UP);

        String interpretation = interpretDifficulty(validCount, difficultyIndex);

        return new QuestionDifficultyDto(
                tq.getId(),
                tq.getQuestion().getId(),
                tq.getQuestion().getTitle(),
                tq.getQuestion().getQuestionType().name(),
                tq.getQuestion().getDifficulty().name(),
                validCount,
                correctCount,
                difficultyIndex,
                interpretation);
    }

    private static String interpretDifficulty(int validCount, BigDecimal difficultyIndex) {
        if (validCount == 0) {
            return "NO_RESPONSES";
        }
        if (difficultyIndex.compareTo(EASY_THRESHOLD) >= 0) {
            return "EASY";
        }
        if (difficultyIndex.compareTo(MEDIUM_THRESHOLD) >= 0) {
            return "MEDIUM";
        }
        return "HARD";
    }

    private static BigDecimal zero2() {
        return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }
}
