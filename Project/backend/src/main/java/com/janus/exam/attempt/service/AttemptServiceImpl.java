package com.janus.exam.attempt.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.janus.exam.attempt.dto.AnswerSubmissionItem;
import com.janus.exam.attempt.dto.AttemptHistoryItemResponse;
import com.janus.exam.attempt.dto.AttemptOverviewResponse;
import com.janus.exam.attempt.dto.AttemptQuestionItemResponse;
import com.janus.exam.attempt.dto.AttemptQuestionOrderItem;
import com.janus.exam.attempt.dto.AttemptSectionQuestionsResponse;
import com.janus.exam.attempt.dto.AttemptSubmissionResponse;
import com.janus.exam.attempt.dto.AttemptTimerResponse;
import com.janus.exam.attempt.dto.SaveAnswersRequest;
import com.janus.exam.attempt.dto.SaveAnswersResponse;
import jakarta.persistence.EntityManager;
import com.janus.exam.attempt.entity.Attempt;
import com.janus.exam.attempt.entity.AttemptAnswer;
import com.janus.exam.attempt.entity.AttemptStatus;
import com.janus.exam.attempt.repository.AttemptAnswerRepository;
import com.janus.exam.attempt.repository.AttemptRepository;
import com.janus.exam.common.exception.BadRequestException;
import com.janus.exam.common.exception.DuplicateResourceException;
import com.janus.exam.common.exception.ForbiddenOperationException;
import com.janus.exam.common.exception.ResourceNotFoundException;
import com.janus.exam.question.dto.StudentOptionResponse;
import com.janus.exam.question.entity.QuestionEntity;
import com.janus.exam.question.entity.QuestionOption;
import com.janus.exam.question.repository.QuestionRepository;
import com.janus.exam.security.UserPrincipal;
import com.janus.exam.test.entity.Test;
import com.janus.exam.test.service.TestAccessValidator;
import com.janus.exam.test.entity.TestQuestion;
import com.janus.exam.test.entity.TestSection;
import com.janus.exam.test.entity.TestStatus;
import com.janus.exam.test.repository.TestAssignmentRepository;
import com.janus.exam.test.repository.TestQuestionRepository;
import com.janus.exam.test.repository.TestRepository;
import com.janus.exam.user.entity.RoleName;
import com.janus.exam.user.entity.Student;
import com.janus.exam.user.repository.StudentRepository;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Implements examination attempt lifecycle: start validation, persisted question/option order,
 * server-authoritative timing, navigation, and mark-for-review state.
 */
@Service
public class AttemptServiceImpl implements AttemptService {

    private final AttemptRepository attemptRepository;
    private final AttemptAnswerRepository answerRepository;
    private final TestRepository testRepository;
    private final TestQuestionRepository testQuestionRepository;
    private final TestAssignmentRepository assignmentRepository;
    private final QuestionRepository questionRepository;
    private final StudentRepository studentRepository;
    private final ObjectMapper objectMapper;
    private final AttemptExpiryProcessor expiryProcessor;
    private final AttemptSubmissionExecutor submissionExecutor;
    private final TestAccessValidator testAccessValidator;
    private final EntityManager entityManager;
    private final TransactionTemplate transactionTemplate;

    public AttemptServiceImpl(
            AttemptRepository attemptRepository,
            AttemptAnswerRepository answerRepository,
            TestRepository testRepository,
            TestQuestionRepository testQuestionRepository,
            TestAssignmentRepository assignmentRepository,
            QuestionRepository questionRepository,
            StudentRepository studentRepository,
            ObjectMapper objectMapper,
            AttemptExpiryProcessor expiryProcessor,
            AttemptSubmissionExecutor submissionExecutor,
            TestAccessValidator testAccessValidator,
            EntityManager entityManager,
            TransactionTemplate transactionTemplate
    ) {
        this.attemptRepository = attemptRepository;
        this.answerRepository = answerRepository;
        this.testRepository = testRepository;
        this.testQuestionRepository = testQuestionRepository;
        this.assignmentRepository = assignmentRepository;
        this.questionRepository = questionRepository;
        this.studentRepository = studentRepository;
        this.objectMapper = objectMapper;
        this.expiryProcessor = expiryProcessor;
        this.submissionExecutor = submissionExecutor;
        this.testAccessValidator = testAccessValidator;
        this.entityManager = entityManager;
        this.transactionTemplate = transactionTemplate;
    }

    @Override
    @Transactional
    public AttemptOverviewResponse startAttempt(Long testId, Long currentUserId) {
        Student student = studentRepository.findByUserIdWithDetails(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));
        if (!student.getUser().isEnabled()) {
            throw new ForbiddenOperationException("Student account is disabled");
        }
        if (!student.getBatch().isActive()) {
            throw new ForbiddenOperationException("Student batch is inactive");
        }

        Test test = testRepository.findByIdWithSections(testId)
                .orElseThrow(() -> new ResourceNotFoundException("Test not found: " + testId));
        if (test.getStatus() != TestStatus.PUBLISHED) {
            throw new BadRequestException("Examination is not open for attempts");
        }
        if (!assignmentRepository.isTestAssignedToStudent(testId, student.getId(), student.getBatch().getId())) {
            throw new ForbiddenOperationException("You are not assigned to this examination");
        }

        Instant now = Instant.now();
        if (now.isBefore(test.getStartTime()) || now.isAfter(test.getEndTime())) {
            throw new BadRequestException("Examination is outside its scheduled availability window");
        }

        if (attemptRepository.findByTestIdAndStudentId(testId, student.getId()).isPresent()) {
            throw new DuplicateResourceException("An attempt already exists for this examination");
        }

        List<TestQuestion> mappedQuestions = testQuestionRepository.findByTestIdWithQuestion(testId);
        if (mappedQuestions.isEmpty()) {
            throw new BadRequestException("Examination has no configured questions");
        }

        List<AttemptQuestionOrderItem> orderItems = buildAttemptOrder(test, mappedQuestions);
        String orderJson = serializeOrder(orderItems);

        Instant durationExpiry = now.plus(test.getDurationMinutes(), ChronoUnit.MINUTES);
        Instant effectiveExpiry = durationExpiry.isBefore(test.getEndTime()) ? durationExpiry : test.getEndTime();

        Attempt attempt = new Attempt();
        attempt.setTest(test);
        attempt.setStudent(student);
        attempt.setStatus(AttemptStatus.IN_PROGRESS);
        attempt.setStartedAt(now);
        attempt.setExpiresAt(effectiveExpiry);
        attempt.setQuestionOrderJson(orderJson);

        Attempt saved = attemptRepository.save(attempt);
        return buildOverviewResponse(saved, test, orderItems, Map.of(), now, true);
    }

    @Override
    @Transactional
    public AttemptOverviewResponse getAttemptOverview(Long attemptId, UserPrincipal principal) {
        Attempt attempt = loadAuthorizedAttempt(attemptId, principal);
        Instant now = Instant.now();
        syncExpiryIfNeeded(attempt, now);

        Test test = testRepository.findByIdWithSections(attempt.getTest().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Test not found"));
        List<AttemptQuestionOrderItem> orderItems = resolveOrInitializeOrder(attempt, test);
        Map<Long, AttemptAnswer> answerMap = loadAnswerMap(attempt.getId());

        boolean includeQuestions = attempt.getStatus() == AttemptStatus.IN_PROGRESS;
        return buildOverviewResponse(attempt, test, orderItems, answerMap, now, includeQuestions);
    }

    @Override
    @Transactional
    public AttemptOverviewResponse resumeAttempt(Long attemptId, Long currentUserId) {
        Attempt attempt = loadOwnedActiveAttempt(attemptId, currentUserId);
        Instant now = Instant.now();

        Test test = testRepository.findByIdWithSections(attempt.getTest().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Test not found"));
        List<AttemptQuestionOrderItem> orderItems = resolveOrInitializeOrder(attempt, test);
        Map<Long, AttemptAnswer> answerMap = loadAnswerMap(attemptId);

        return buildOverviewResponse(attempt, test, orderItems, answerMap, now, true);
    }

    @Override
    @Transactional
    public List<AttemptHistoryItemResponse> getAttemptHistory(Long currentUserId) {
        Student student = studentRepository.findByUserIdWithDetails(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));

        Instant now = Instant.now();
        List<Attempt> attempts = attemptRepository.findByStudentIdWithTestOrderByStartedAtDesc(student.getId());
        for (Attempt attempt : attempts) {
            syncExpiryIfNeeded(attempt, now);
        }

        return attempts.stream()
                .map(a -> new AttemptHistoryItemResponse(
                        a.getId(),
                        a.getTest().getId(),
                        a.getTest().getTitle(),
                        a.getTest().getSubject(),
                        a.getStatus(),
                        a.getStartedAt(),
                        a.getExpiresAt(),
                        a.getSubmittedAt(),
                        a.getLastSavedAt(),
                        a.getTest().getTotalMarks()
                ))
                .toList();
    }

    @Override
    public SaveAnswersResponse saveAnswers(Long attemptId, Long currentUserId, SaveAnswersRequest request) {
        Attempt preCheck = attemptRepository.findByIdWithDetails(attemptId)
                .orElseThrow(() -> new ResourceNotFoundException("Attempt not found: " + attemptId));
        if (!preCheck.getStudent().getUser().getId().equals(currentUserId)) {
            throw new ForbiddenOperationException("You do not have permission to access or modify this attempt");
        }
        Instant checkNow = Instant.now();
        if (preCheck.getStatus() == AttemptStatus.IN_PROGRESS && !checkNow.isBefore(preCheck.getExpiresAt())) {
            expiryProcessor.autoSubmitIfExpired(attemptId, checkNow);
            throw new BadRequestException("Examination attempt is no longer active (status: AUTO_SUBMITTED)");
        }
        if (preCheck.getStatus() != AttemptStatus.IN_PROGRESS) {
            throw new BadRequestException(
                    "Examination attempt is no longer active (status: " + preCheck.getStatus() + ")");
        }

        return transactionTemplate.execute(txStatus -> saveAnswersLocked(attemptId, currentUserId, request));
    }

    private SaveAnswersResponse saveAnswersLocked(Long attemptId, Long currentUserId, SaveAnswersRequest request) {
        Attempt attempt = attemptRepository.findByIdForUpdate(attemptId)
                .orElseThrow(() -> new ResourceNotFoundException("Attempt not found: " + attemptId));
        if (!attempt.getStudent().getUser().getId().equals(currentUserId)) {
            throw new ForbiddenOperationException("You do not have permission to access or modify this attempt");
        }
        if (attempt.getStatus() != AttemptStatus.IN_PROGRESS) {
            throw new BadRequestException(
                    "Examination attempt is no longer active (status: " + attempt.getStatus() + ")");
        }
        Instant now = Instant.now();
        if (!now.isBefore(attempt.getExpiresAt())) {
            throw new BadRequestException("Examination attempt has expired");
        }

        List<TestQuestion> mappedQuestions = testQuestionRepository.findByTestIdWithQuestion(attempt.getTest().getId());
        Map<Long, TestQuestion> tqById = mappedQuestions.stream()
                .collect(Collectors.toMap(TestQuestion::getId, Function.identity()));

        List<Long> qIds = mappedQuestions.stream()
                .map(tq -> tq.getQuestion().getId())
                .distinct()
                .toList();
        Map<Long, QuestionEntity> questionMap = questionRepository.findAllWithOptionsByIdIn(qIds).stream()
                .collect(Collectors.toMap(QuestionEntity::getId, Function.identity()));

        Map<Long, AttemptAnswer> existingAnswers = loadAnswerMap(attemptId);
        Set<Long> seenTestQuestionIds = new HashSet<>();
        List<Long> savedTestQuestionIds = new ArrayList<>();
        List<AttemptAnswer> toPersist = new ArrayList<>();

        for (AnswerSubmissionItem item : request.answers()) {
            Long tqId = item.testQuestionId();
            if (!seenTestQuestionIds.add(tqId)) {
                throw new BadRequestException("Duplicate testQuestionId in answers payload: " + tqId);
            }
            TestQuestion tq = tqById.get(tqId);
            if (tq == null) {
                throw new BadRequestException("Question " + tqId + " does not belong to attempt " + attemptId);
            }
            QuestionEntity qe = questionMap.get(tq.getQuestion().getId());
            Set<Long> validOptionIds = qe.getOptions().stream()
                    .map(QuestionOption::getId)
                    .collect(Collectors.toSet());

            Set<Long> chosenOptionIds = normalizeAndValidateOptions(
                    tqId, qe, item.selectedOptionIds(), validOptionIds);

            AttemptAnswer answer = existingAnswers.computeIfAbsent(tqId, id -> {
                AttemptAnswer created = new AttemptAnswer();
                created.setAttempt(attempt);
                created.setTestQuestion(tq);
                return created;
            });

            String serializedSelection = chosenOptionIds.isEmpty()
                    ? null
                    : chosenOptionIds.stream()
                            .sorted()
                            .map(String::valueOf)
                            .collect(Collectors.joining(","));

            answer.setSelectedOptionIds(serializedSelection);
            if (item.markedForReview() != null) {
                answer.setMarkedForReview(item.markedForReview());
            }
            answer.setSavedAt(now);
            toPersist.add(answer);
            savedTestQuestionIds.add(tqId);
        }

        answerRepository.saveAll(toPersist);
        attempt.setLastSavedAt(now);
        attemptRepository.save(attempt);

        int totalQuestions = mappedQuestions.size();
        int answeredCount = countAnswered(existingAnswers);
        int markedForReviewCount = countMarkedForReview(existingAnswers);

        return new SaveAnswersResponse(
                attempt.getId(),
                attempt.getStatus(),
                now,
                calculateRemainingSeconds(attempt, now),
                savedTestQuestionIds.size(),
                savedTestQuestionIds,
                totalQuestions,
                answeredCount,
                Math.max(0, totalQuestions - answeredCount),
                markedForReviewCount
        );
    }

    @Override
    public AttemptSubmissionResponse submitAttempt(Long attemptId, Long currentUserId) {
        Attempt attempt = attemptRepository.findByIdWithDetails(attemptId)
                .orElseThrow(() -> new ResourceNotFoundException("Attempt not found: " + attemptId));

        if (!attempt.getStudent().getUser().getId().equals(currentUserId)) {
            throw new ForbiddenOperationException("You do not have permission to submit another student's attempt");
        }
        if (attempt.getStatus() != AttemptStatus.IN_PROGRESS) {
            throw new DuplicateResourceException(
                    "Examination attempt has already been submitted (status: " + attempt.getStatus() + ")");
        }

        Instant now = Instant.now();
        if (!now.isBefore(attempt.getExpiresAt())) {
            expiryProcessor.autoSubmitIfExpired(attemptId, now);
            throw new BadRequestException("Examination timer has expired; attempt has been auto-submitted");
        }

        try {
            return submissionExecutor.executeManualSubmit(attemptId, currentUserId);
        } catch (BadRequestException ex) {
            expiryProcessor.autoSubmitIfExpired(attemptId, Instant.now());
            throw ex;
        }
    }

    @Override
    @Transactional
    public List<AttemptQuestionItemResponse> getAttemptQuestions(Long attemptId, UserPrincipal principal) {
        Attempt attempt = loadActiveAuthorizedAttempt(attemptId, principal);
        Test test = testRepository.findByIdWithSections(attempt.getTest().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Test not found"));
        List<AttemptQuestionOrderItem> orderItems = resolveOrInitializeOrder(attempt, test);
        Map<Long, AttemptAnswer> answerMap = loadAnswerMap(attempt.getId());
        return buildFlatQuestionResponses(test, orderItems, answerMap);
    }

    @Override
    @Transactional
    public AttemptQuestionItemResponse getAttemptQuestion(
            Long attemptId,
            Long testQuestionId,
            UserPrincipal principal
    ) {
        Attempt attempt = loadActiveAuthorizedAttempt(attemptId, principal);
        Test test = testRepository.findByIdWithSections(attempt.getTest().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Test not found"));
        List<AttemptQuestionOrderItem> orderItems = resolveOrInitializeOrder(attempt, test);
        Map<Long, AttemptAnswer> answerMap = loadAnswerMap(attempt.getId());

        return buildFlatQuestionResponses(test, orderItems, answerMap).stream()
                .filter(q -> q.testQuestionId().equals(testQuestionId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Question " + testQuestionId + " not found in attempt " + attemptId));
    }

    @Override
    @Transactional
    public List<AttemptSectionQuestionsResponse> getAttemptSections(Long attemptId, UserPrincipal principal) {
        Attempt attempt = loadActiveAuthorizedAttempt(attemptId, principal);
        Test test = testRepository.findByIdWithSections(attempt.getTest().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Test not found"));
        List<AttemptQuestionOrderItem> orderItems = resolveOrInitializeOrder(attempt, test);
        Map<Long, AttemptAnswer> answerMap = loadAnswerMap(attempt.getId());
        return buildSectionResponses(test, buildFlatQuestionResponses(test, orderItems, answerMap));
    }

    @Override
    @Transactional
    public AttemptTimerResponse getTimer(Long attemptId, UserPrincipal principal) {
        Attempt attempt = loadAuthorizedAttempt(attemptId, principal);
        Instant now = Instant.now();
        syncExpiryIfNeeded(attempt, now);
        long remaining = calculateRemainingSeconds(attempt, now);
        boolean expired = attempt.getStatus() != AttemptStatus.IN_PROGRESS || remaining <= 0;

        return new AttemptTimerResponse(
                attempt.getId(),
                attempt.getStatus(),
                attempt.getStartedAt(),
                attempt.getExpiresAt(),
                now,
                remaining,
                expired
        );
    }

    @Override
    @Transactional
    public AttemptQuestionItemResponse setQuestionReviewStatus(
            Long attemptId,
            Long testQuestionId,
            Long currentUserId,
            boolean markedForReview
    ) {
        Attempt attempt = loadOwnedActiveAttempt(attemptId, currentUserId);
        Instant now = Instant.now();

        TestQuestion testQuestion = testQuestionRepository.findByIdAndTestId(testQuestionId, attempt.getTest().getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Question " + testQuestionId + " does not belong to attempt " + attemptId));

        AttemptAnswer answer = answerRepository.findByAttemptIdAndTestQuestionId(attemptId, testQuestionId)
                .orElseGet(() -> {
                    AttemptAnswer created = new AttemptAnswer();
                    created.setAttempt(attempt);
                    created.setTestQuestion(testQuestion);
                    return created;
                });
        answer.setMarkedForReview(markedForReview);
        answer.setSavedAt(now);
        answerRepository.save(answer);

        attempt.setLastSavedAt(now);
        attemptRepository.save(attempt);

        Test test = testRepository.findByIdWithSections(attempt.getTest().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Test not found"));
        List<AttemptQuestionOrderItem> orderItems = resolveOrInitializeOrder(attempt, test);
        Map<Long, AttemptAnswer> answerMap = loadAnswerMap(attemptId);
        return buildFlatQuestionResponses(test, orderItems, answerMap).stream()
                .filter(q -> q.testQuestionId().equals(testQuestionId))
                .findFirst()
                .orElseThrow();
    }

    private Attempt loadOwnedActiveAttempt(Long attemptId, Long currentUserId) {
        return loadOwnedActiveAttempt(attemptId, currentUserId, false);
    }

    private Attempt loadOwnedActiveAttempt(Long attemptId, Long currentUserId, boolean lockForUpdate) {
        Attempt attempt = (lockForUpdate
                ? attemptRepository.findByIdForUpdate(attemptId)
                : attemptRepository.findByIdWithDetails(attemptId))
                .orElseThrow(() -> new ResourceNotFoundException("Attempt not found: " + attemptId));
        if (!attempt.getStudent().getUser().getId().equals(currentUserId)) {
            throw new ForbiddenOperationException("You do not have permission to access or modify this attempt");
        }
        Instant now = Instant.now();
        syncExpiryIfNeeded(attempt, now);
        if (attempt.getStatus() != AttemptStatus.IN_PROGRESS) {
            throw new BadRequestException(
                    "Examination attempt is no longer active (status: " + attempt.getStatus() + ")");
        }
        return attempt;
    }

    private Set<Long> normalizeAndValidateOptions(
            Long testQuestionId,
            QuestionEntity qe,
            List<Long> rawSelectedIds,
            Set<Long> validOptionIds
    ) {
        if (rawSelectedIds == null || rawSelectedIds.isEmpty()) {
            return Set.of();
        }
        Set<Long> distinctIds = new LinkedHashSet<>();
        for (Long optionId : rawSelectedIds) {
            if (optionId == null) {
                throw new BadRequestException("Option ID must not be null");
            }
            if (!validOptionIds.contains(optionId)) {
                throw new BadRequestException(
                        "Option " + optionId + " does not belong to question " + testQuestionId);
            }
            distinctIds.add(optionId);
        }
        switch (qe.getQuestionType()) {
            case MCQ, TRUE_FALSE -> {
                if (distinctIds.size() > 1) {
                    throw new BadRequestException(
                            "Only 1 option can be selected for " + qe.getQuestionType()
                                    + " question " + testQuestionId);
                }
            }
            case MULTI_SELECT -> {
                // Any subset of valid option IDs is permitted
            }
        }
        return distinctIds;
    }

    private int countAnswered(Map<Long, AttemptAnswer> answerMap) {
        return (int) answerMap.values().stream()
                .filter(a -> a.getSelectedOptionIds() != null && !a.getSelectedOptionIds().isBlank())
                .count();
    }

    private int countMarkedForReview(Map<Long, AttemptAnswer> answerMap) {
        return (int) answerMap.values().stream()
                .filter(AttemptAnswer::isMarkedForReview)
                .count();
    }

    private Attempt loadAuthorizedAttempt(Long attemptId, UserPrincipal principal) {
        Attempt attempt = attemptRepository.findByIdWithDetails(attemptId)
                .orElseThrow(() -> new ResourceNotFoundException("Attempt not found: " + attemptId));
        if (principal.getRole() == RoleName.STUDENT) {
            if (!attempt.getStudent().getUser().getId().equals(principal.getUserId())) {
                throw new ForbiddenOperationException("You do not have permission to access this attempt");
            }
            return attempt;
        }
        testAccessValidator.requireAdminOrTestOwner(attempt.getTest(), principal);
        return attempt;
    }

    private Attempt loadActiveAuthorizedAttempt(Long attemptId, UserPrincipal principal) {
        Attempt attempt = loadAuthorizedAttempt(attemptId, principal);
        Instant now = Instant.now();
        syncExpiryIfNeeded(attempt, now);
        if (attempt.getStatus() != AttemptStatus.IN_PROGRESS) {
            throw new BadRequestException(
                    "Examination attempt is no longer active (status: " + attempt.getStatus() + ")");
        }
        return attempt;
    }

    private void syncExpiryIfNeeded(Attempt attempt, Instant now) {
        if (attempt.getStatus() == AttemptStatus.IN_PROGRESS && !now.isBefore(attempt.getExpiresAt())) {
            expiryProcessor.autoSubmitIfExpired(attempt.getId(), now);
            entityManager.refresh(attempt);
        }
    }

    private long calculateRemainingSeconds(Attempt attempt, Instant now) {
        if (attempt.getStatus() != AttemptStatus.IN_PROGRESS) {
            return 0L;
        }
        long seconds = Duration.between(now, attempt.getExpiresAt()).getSeconds();
        return Math.max(0L, seconds);
    }

    private List<AttemptQuestionOrderItem> buildAttemptOrder(Test test, List<TestQuestion> mappedQuestions) {
        Map<Long, List<TestQuestion>> bySection = mappedQuestions.stream()
                .collect(Collectors.groupingBy(tq -> tq.getSection().getId()));

        List<Long> questionIds = mappedQuestions.stream()
                .map(tq -> tq.getQuestion().getId())
                .distinct()
                .toList();
        Map<Long, QuestionEntity> questionWithOptions = questionRepository.findAllWithOptionsByIdIn(questionIds)
                .stream()
                .collect(Collectors.toMap(QuestionEntity::getId, Function.identity()));

        List<AttemptQuestionOrderItem> orderItems = new ArrayList<>();
        List<TestSection> orderedSections = test.getSections().stream()
                .sorted(Comparator.comparingInt(TestSection::getDisplayOrder))
                .toList();

        for (TestSection section : orderedSections) {
            List<TestQuestion> secQuestions = new ArrayList<>(bySection.getOrDefault(section.getId(), List.of()));
            secQuestions.sort(Comparator.comparingInt(TestQuestion::getDisplayOrder));
            if (test.isRandomizeQuestions()) {
                Collections.shuffle(secQuestions);
            }
            for (TestQuestion tq : secQuestions) {
                QuestionEntity qe = questionWithOptions.get(tq.getQuestion().getId());
                List<Long> optionIds = new ArrayList<>(qe.getOptions().stream()
                        .sorted(Comparator.comparingInt(QuestionOption::getDisplayOrder))
                        .map(QuestionOption::getId)
                        .toList());
                if (test.isRandomizeOptions()) {
                    Collections.shuffle(optionIds);
                }
                orderItems.add(new AttemptQuestionOrderItem(tq.getId(), section.getId(), optionIds));
            }
        }
        return orderItems;
    }

    private List<AttemptQuestionOrderItem> resolveOrInitializeOrder(Attempt attempt, Test test) {
        if (attempt.getQuestionOrderJson() != null && !attempt.getQuestionOrderJson().isBlank()) {
            try {
                return objectMapper.readValue(
                        attempt.getQuestionOrderJson(),
                        new TypeReference<List<AttemptQuestionOrderItem>>() {
                        }
                );
            } catch (JsonProcessingException ex) {
                throw new IllegalStateException("Corrupted question order metadata for attempt " + attempt.getId(), ex);
            }
        }
        List<TestQuestion> mapped = testQuestionRepository.findByTestIdWithQuestion(test.getId());
        List<AttemptQuestionOrderItem> generated = buildAttemptOrder(test, mapped);
        attempt.setQuestionOrderJson(serializeOrder(generated));
        attemptRepository.save(attempt);
        return generated;
    }

    private String serializeOrder(List<AttemptQuestionOrderItem> items) {
        try {
            return objectMapper.writeValueAsString(items);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Failed to serialize attempt question order", ex);
        }
    }

    private Map<Long, AttemptAnswer> loadAnswerMap(Long attemptId) {
        return answerRepository.findByAttemptId(attemptId).stream()
                .collect(Collectors.toMap(a -> a.getTestQuestion().getId(), Function.identity()));
    }

    private AttemptOverviewResponse buildOverviewResponse(
            Attempt attempt,
            Test test,
            List<AttemptQuestionOrderItem> orderItems,
            Map<Long, AttemptAnswer> answerMap,
            Instant now,
            boolean includeSections
    ) {
        long remainingSeconds = calculateRemainingSeconds(attempt, now);
        boolean expired = attempt.getStatus() != AttemptStatus.IN_PROGRESS || remainingSeconds <= 0;

        int totalQuestions = orderItems.size();
        int answeredCount = countAnswered(answerMap);
        int markedForReviewCount = countMarkedForReview(answerMap);

        List<AttemptSectionQuestionsResponse> sections = includeSections
                ? buildSectionResponses(test, buildFlatQuestionResponses(test, orderItems, answerMap))
                : List.of();

        return new AttemptOverviewResponse(
                attempt.getId(),
                test.getId(),
                test.getTitle(),
                test.getSubject(),
                test.getInstructions(),
                attempt.getStatus(),
                attempt.getStartedAt(),
                attempt.getExpiresAt(),
                attempt.getSubmittedAt(),
                attempt.getLastSavedAt(),
                remainingSeconds,
                expired,
                totalQuestions,
                answeredCount,
                Math.max(0, totalQuestions - answeredCount),
                markedForReviewCount,
                test.getTotalMarks(),
                test.getPassingMarks(),
                test.isNegativeMarkingEnabled(),
                sections
        );
    }

    private List<AttemptQuestionItemResponse> buildFlatQuestionResponses(
            Test test,
            List<AttemptQuestionOrderItem> orderItems,
            Map<Long, AttemptAnswer> answerMap
    ) {
        List<TestQuestion> mappedQuestions = testQuestionRepository.findByTestIdWithQuestion(test.getId());
        Map<Long, TestQuestion> tqById = mappedQuestions.stream()
                .collect(Collectors.toMap(TestQuestion::getId, Function.identity()));

        List<Long> qIds = mappedQuestions.stream()
                .map(tq -> tq.getQuestion().getId())
                .distinct()
                .toList();
        Map<Long, QuestionEntity> questionMap = questionRepository.findAllWithOptionsByIdIn(qIds).stream()
                .collect(Collectors.toMap(QuestionEntity::getId, Function.identity()));

        int total = orderItems.size();
        List<AttemptQuestionItemResponse> result = new ArrayList<>(total);

        for (int i = 0; i < total; i++) {
            AttemptQuestionOrderItem item = orderItems.get(i);
            TestQuestion tq = tqById.get(item.testQuestionId());
            if (tq == null) {
                continue;
            }
            QuestionEntity qe = questionMap.get(tq.getQuestion().getId());
            Map<Long, QuestionOption> optionById = qe.getOptions().stream()
                    .collect(Collectors.toMap(QuestionOption::getId, Function.identity()));

            // Preserve the exact persisted option order for this attempt without exposing isCorrect
            List<StudentOptionResponse> orderedOptions = new ArrayList<>();
            int displayIndex = 1;
            for (Long optId : item.optionIds()) {
                QuestionOption opt = optionById.get(optId);
                if (opt != null) {
                    orderedOptions.add(new StudentOptionResponse(opt.getId(), opt.getOptionText(), displayIndex++));
                }
            }

            AttemptAnswer savedAnswer = answerMap.get(tq.getId());
            List<Long> selectedIds = parseSelectedOptionIds(savedAnswer != null ? savedAnswer.getSelectedOptionIds() : null);
            boolean answered = !selectedIds.isEmpty();
            boolean marked = savedAnswer != null && savedAnswer.isMarkedForReview();

            Long prevId = i > 0 ? orderItems.get(i - 1).testQuestionId() : null;
            Long nextId = i + 1 < total ? orderItems.get(i + 1).testQuestionId() : null;

            result.add(new AttemptQuestionItemResponse(
                    tq.getId(),
                    qe.getId(),
                    tq.getSection().getId(),
                    tq.getSection().getTitle(),
                    i + 1,
                    total,
                    prevId,
                    nextId,
                    qe.getTitle(),
                    qe.getDescription(),
                    qe.getQuestionType(),
                    qe.getDifficulty(),
                    tq.getMarks(),
                    tq.getNegativeMarks(),
                    orderedOptions,
                    selectedIds,
                    answered,
                    marked
            ));
        }
        return result;
    }

    private List<AttemptSectionQuestionsResponse> buildSectionResponses(
            Test test,
            List<AttemptQuestionItemResponse> flatQuestions
    ) {
        Map<Long, List<AttemptQuestionItemResponse>> grouped = flatQuestions.stream()
                .collect(Collectors.groupingBy(
                        AttemptQuestionItemResponse::sectionId,
                        LinkedHashMap::new,
                        Collectors.toList()
                ));

        return test.getSections().stream()
                .sorted(Comparator.comparingInt(TestSection::getDisplayOrder))
                .map(section -> new AttemptSectionQuestionsResponse(
                        section.getId(),
                        section.getTitle(),
                        section.getDescription(),
                        section.getDisplayOrder(),
                        section.getSectionMarks(),
                        grouped.getOrDefault(section.getId(), List.of())
                ))
                .toList();
    }

    private List<Long> parseSelectedOptionIds(String raw) {
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        return Arrays.stream(raw.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(Long::parseLong)
                .toList();
    }
}
