package com.janus.exam.result.service;

import com.janus.exam.attempt.entity.Attempt;
import com.janus.exam.attempt.entity.AttemptAnswer;
import com.janus.exam.attempt.repository.AttemptAnswerRepository;
import com.janus.exam.common.exception.BadRequestException;
import com.janus.exam.common.exception.DuplicateResourceException;
import com.janus.exam.common.exception.ForbiddenOperationException;
import com.janus.exam.common.exception.ResourceNotFoundException;
import com.janus.exam.question.entity.QuestionEntity;
import com.janus.exam.question.entity.QuestionOption;
import com.janus.exam.question.repository.QuestionRepository;
import com.janus.exam.result.dto.PublishResultsResponse;
import com.janus.exam.result.dto.QuestionReviewItemDto;
import com.janus.exam.result.dto.QuestionReviewOptionDto;
import com.janus.exam.result.dto.ResultDetailResponse;
import com.janus.exam.result.dto.ResultSummaryResponse;
import com.janus.exam.result.entity.EvaluationStatus;
import com.janus.exam.result.entity.Result;
import com.janus.exam.result.repository.ResultRepository;
import com.janus.exam.security.UserPrincipal;
import com.janus.exam.test.entity.Test;
import com.janus.exam.test.entity.TestQuestion;
import com.janus.exam.test.repository.TestQuestionRepository;
import com.janus.exam.test.repository.TestRepository;
import com.janus.exam.test.service.TestAccessValidator;
import com.janus.exam.user.dto.PagedResponse;
import com.janus.exam.user.entity.RoleName;
import com.janus.exam.user.entity.Student;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implements faculty/admin result queries, transactional publishing, and IDOR-safe student result viewing.
 */
@Service
public class ResultServiceImpl implements ResultService {

    private final ResultRepository resultRepository;
    private final TestRepository testRepository;
    private final TestQuestionRepository testQuestionRepository;
    private final QuestionRepository questionRepository;
    private final AttemptAnswerRepository answerRepository;
    private final TestAccessValidator testAccessValidator;

    public ResultServiceImpl(
            ResultRepository resultRepository,
            TestRepository testRepository,
            TestQuestionRepository testQuestionRepository,
            QuestionRepository questionRepository,
            AttemptAnswerRepository answerRepository,
            TestAccessValidator testAccessValidator
    ) {
        this.resultRepository = resultRepository;
        this.testRepository = testRepository;
        this.testQuestionRepository = testQuestionRepository;
        this.questionRepository = questionRepository;
        this.answerRepository = answerRepository;
        this.testAccessValidator = testAccessValidator;
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<ResultSummaryResponse> searchResultsForStaff(
            Long testId,
            Long studentId,
            Long batchId,
            Boolean passed,
            Boolean published,
            UserPrincipal principal,
            Pageable pageable
    ) {
        validatePageSize(pageable);
        if (testId != null) {
            Test test = testRepository.findByIdWithSections(testId)
                    .orElseThrow(() -> new ResourceNotFoundException("Test not found: " + testId));
            testAccessValidator.requireAdminOrTestOwner(test, principal);
        }
        Long ownerFacultyUserId = principal.getRole() == RoleName.FACULTY ? principal.getUserId() : null;
        Specification<Result> spec = ResultSpecification.filterBy(
                testId, studentId, batchId, passed, published, ownerFacultyUserId);
        Page<ResultSummaryResponse> page = resultRepository.findAll(spec, pageable)
                .map(this::toSummaryResponse);
        return PagedResponse.from(page);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<ResultSummaryResponse> getResultsForTest(
            Long testId,
            Long batchId,
            Boolean passed,
            Boolean published,
            UserPrincipal principal,
            Pageable pageable
    ) {
        return searchResultsForStaff(testId, null, batchId, passed, published, principal, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public ResultDetailResponse getResultDetailForStaff(Long resultId, UserPrincipal principal) {
        Result result = resultRepository.findByIdWithDetails(resultId)
                .orElseThrow(() -> new ResourceNotFoundException("Result not found: " + resultId));
        testAccessValidator.requireAdminOrTestOwner(result.getTest(), principal);
        return buildResultDetail(result);
    }

    @Override
    @Transactional
    public PublishResultsResponse publishTestResults(Long testId, UserPrincipal principal) {
        Test test = testRepository.findByIdWithSections(testId)
                .orElseThrow(() -> new ResourceNotFoundException("Test not found: " + testId));
        testAccessValidator.requireAdminOrTestOwner(test, principal);

        List<Result> testResults = resultRepository.findByTestIdWithDetails(testId);
        if (testResults.isEmpty()) {
            throw new BadRequestException("No evaluated results exist for test: " + testId);
        }

        boolean hasIncompleteOrFailed = testResults.stream()
                .anyMatch(r -> r.getEvaluationStatus() != EvaluationStatus.COMPLETED);
        if (hasIncompleteOrFailed) {
            throw new BadRequestException(
                    "Cannot publish results while incomplete or failed evaluations exist");
        }

        List<Result> unpublished = testResults.stream()
                .filter(r -> !r.isPublished())
                .toList();
        if (unpublished.isEmpty()) {
            throw new DuplicateResourceException("Results for test " + testId + " have already been published");
        }

        Instant now = Instant.now();
        for (Result result : unpublished) {
            result.setPublished(true);
            result.setPublishedAt(now);
        }
        List<Result> savedResults = resultRepository.saveAll(unpublished);

        test.setResultsPublished(true);
        test.setResultsPublishedAt(now);
        testRepository.save(test);

        int alreadyPublishedCount = testResults.size() - unpublished.size();
        return new PublishResultsResponse(
                test.getId(),
                test.getTitle(),
                savedResults.size(),
                alreadyPublishedCount,
                now,
                savedResults.stream().map(this::toSummaryResponse).toList()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<ResultSummaryResponse> getMyPublishedResults(Long currentUserId, Pageable pageable) {
        validatePageSize(pageable);
        Page<ResultSummaryResponse> page = resultRepository.findPublishedByStudentUserId(currentUserId, pageable)
                .map(this::toSummaryResponse);
        return PagedResponse.from(page);
    }

    @Override
    @Transactional(readOnly = true)
    public ResultDetailResponse getMyPublishedResultDetail(Long resultId, Long currentUserId) {
        Result result = resultRepository.findByIdWithDetails(resultId)
                .orElseThrow(() -> new ResourceNotFoundException("Result not found: " + resultId));
        return validateStudentAccessAndBuildDetail(result, currentUserId);
    }

    @Override
    @Transactional(readOnly = true)
    public ResultDetailResponse getMyPublishedResultByAttempt(Long attemptId, Long currentUserId) {
        Result result = resultRepository.findByAttemptIdWithDetails(attemptId)
                .orElseThrow(() -> new ResourceNotFoundException("Result not found for attempt: " + attemptId));
        return validateStudentAccessAndBuildDetail(result, currentUserId);
    }

    private ResultDetailResponse validateStudentAccessAndBuildDetail(Result result, Long currentUserId) {
        if (!result.getStudent().getUser().getId().equals(currentUserId)) {
            throw new ForbiddenOperationException("You do not have permission to view another student's result");
        }
        if (!result.isPublished() || result.getEvaluationStatus() != EvaluationStatus.COMPLETED) {
            throw new ForbiddenOperationException("Results for this examination have not been published yet");
        }
        return buildResultDetail(result);
    }

    private ResultDetailResponse buildResultDetail(Result result) {
        Test test = result.getTest();
        Attempt attempt = result.getAttempt();
        Student student = result.getStudent();

        List<TestQuestion> mappedQuestions = testQuestionRepository.findByTestIdWithQuestion(test.getId());
        List<Long> qIds = mappedQuestions.stream()
                .map(tq -> tq.getQuestion().getId())
                .distinct()
                .toList();
        Map<Long, QuestionEntity> questionMap = questionRepository.findAllWithOptionsByIdIn(qIds)
                .stream()
                .collect(Collectors.toMap(QuestionEntity::getId, Function.identity()));

        Map<Long, AttemptAnswer> answerByTqId = answerRepository.findByAttemptId(attempt.getId())
                .stream()
                .collect(Collectors.toMap(a -> a.getTestQuestion().getId(), Function.identity()));

        List<QuestionReviewItemDto> reviews = new ArrayList<>(mappedQuestions.size());
        for (TestQuestion tq : mappedQuestions) {
            QuestionEntity qe = questionMap.get(tq.getQuestion().getId());
            AttemptAnswer answer = answerByTqId.get(tq.getId());
            Set<Long> selectedIds = parseSelectedIds(answer != null ? answer.getSelectedOptionIds() : null);

            List<QuestionOption> orderedOptions = qe.getOptions().stream()
                    .sorted(Comparator.comparingInt(QuestionOption::getDisplayOrder))
                    .toList();

            List<Long> correctOptionIds = orderedOptions.stream()
                    .filter(QuestionOption::isCorrect)
                    .map(QuestionOption::getId)
                    .toList();

            List<QuestionReviewOptionDto> optionDtos = orderedOptions.stream()
                    .map(opt -> new QuestionReviewOptionDto(
                            opt.getId(),
                            opt.getOptionText(),
                            opt.isCorrect(),
                            selectedIds.contains(opt.getId()),
                            opt.getDisplayOrder()
                    ))
                    .toList();

            boolean answered = !selectedIds.isEmpty();
            BigDecimal awarded = answer != null && answer.getMarksAwarded() != null
                    ? answer.getMarksAwarded()
                    : BigDecimal.ZERO;

            reviews.add(new QuestionReviewItemDto(
                    tq.getId(),
                    qe.getId(),
                    tq.getSection().getTitle(),
                    qe.getTitle(),
                    qe.getDescription(),
                    qe.getQuestionType(),
                    qe.getDifficulty(),
                    tq.getMarks(),
                    tq.getNegativeMarks(),
                    awarded,
                    answered,
                    answer != null ? answer.getCorrect() : null,
                    qe.getExplanation(),
                    selectedIds.stream().sorted().toList(),
                    correctOptionIds,
                    optionDtos
            ));
        }

        return new ResultDetailResponse(
                result.getId(),
                attempt.getId(),
                test.getId(),
                test.getTitle(),
                test.getSubject(),
                student.getId(),
                student.getRollNumber(),
                student.getUser().getFullName(),
                student.getBatch().getCode(),
                attempt.getStatus(),
                result.getEvaluationStatus(),
                result.isPublished(),
                result.getTotalQuestions(),
                result.getAttemptedQuestions(),
                result.getCorrectAnswers(),
                result.getIncorrectAnswers(),
                result.getUnansweredQuestions(),
                result.getObtainedMarks(),
                result.getTotalMarks(),
                test.getPassingMarks(),
                result.getPercentage(),
                result.isPassed(),
                attempt.getStartedAt(),
                attempt.getSubmittedAt(),
                result.getEvaluatedAt(),
                result.getPublishedAt(),
                reviews
        );
    }

    private ResultSummaryResponse toSummaryResponse(Result result) {
        Test test = result.getTest();
        Student student = result.getStudent();
        return new ResultSummaryResponse(
                result.getId(),
                result.getAttempt().getId(),
                test.getId(),
                test.getTitle(),
                test.getSubject(),
                student.getId(),
                student.getRollNumber(),
                student.getUser().getFullName(),
                student.getBatch().getCode(),
                result.getTotalQuestions(),
                result.getAttemptedQuestions(),
                result.getCorrectAnswers(),
                result.getIncorrectAnswers(),
                result.getUnansweredQuestions(),
                result.getObtainedMarks(),
                result.getTotalMarks(),
                test.getPassingMarks(),
                result.getPercentage(),
                result.isPassed(),
                result.getEvaluationStatus(),
                result.isPublished(),
                result.getEvaluatedAt(),
                result.getPublishedAt()
        );
    }

    private Set<Long> parseSelectedIds(String raw) {
        if (raw == null || raw.isBlank()) {
            return Set.of();
        }
        return Arrays.stream(raw.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(Long::parseLong)
                .collect(Collectors.toSet());
    }

    private void validatePageSize(Pageable pageable) {
        if (pageable.getPageSize() > 100) {
            throw new BadRequestException("Page size must not exceed 100");
        }
    }
}
