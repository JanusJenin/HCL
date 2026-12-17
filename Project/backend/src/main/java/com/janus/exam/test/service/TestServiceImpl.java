package com.janus.exam.test.service;

import com.janus.exam.attempt.repository.AttemptRepository;
import com.janus.exam.common.exception.BadRequestException;
import com.janus.exam.common.exception.DuplicateResourceException;
import com.janus.exam.common.exception.ResourceNotFoundException;
import com.janus.exam.question.entity.QuestionEntity;
import com.janus.exam.question.repository.QuestionRepository;
import com.janus.exam.question.service.QuestionSpecification;
import com.janus.exam.security.UserPrincipal;
import com.janus.exam.test.dto.AddQuestionsByFilterRequest;
import com.janus.exam.test.dto.CreateTestRequest;
import com.janus.exam.test.dto.TestDetailResponse;
import com.janus.exam.test.dto.TestQuestionRequest;
import com.janus.exam.test.dto.TestQuestionResponse;
import com.janus.exam.test.dto.TestSectionRequest;
import com.janus.exam.test.dto.TestSectionResponse;
import com.janus.exam.test.dto.TestSummaryResponse;
import com.janus.exam.test.dto.UpdateTestRequest;
import com.janus.exam.test.entity.Test;
import com.janus.exam.test.entity.TestQuestion;
import com.janus.exam.test.entity.TestSection;
import com.janus.exam.test.entity.TestStatus;
import com.janus.exam.test.repository.TestQuestionRepository;
import com.janus.exam.test.repository.TestRepository;
import com.janus.exam.test.repository.TestSectionRepository;
import com.janus.exam.user.dto.PagedResponse;
import com.janus.exam.user.entity.Faculty;
import com.janus.exam.user.entity.RoleName;
import com.janus.exam.user.service.FacultyCreatorResolver;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implements test creation, section/question mapping, schedule & marks validation, publishing, and closing.
 */
@Service
public class TestServiceImpl implements TestService {

    public static final int MIN_QUESTIONS_TO_PUBLISH = 10;

    private final TestRepository testRepository;
    private final TestSectionRepository sectionRepository;
    private final TestQuestionRepository testQuestionRepository;
    private final QuestionRepository questionRepository;
    private final AttemptRepository attemptRepository;
    private final FacultyCreatorResolver facultyCreatorResolver;
    private final TestAccessValidator testAccessValidator;

    public TestServiceImpl(
            TestRepository testRepository,
            TestSectionRepository sectionRepository,
            TestQuestionRepository testQuestionRepository,
            QuestionRepository questionRepository,
            AttemptRepository attemptRepository,
            FacultyCreatorResolver facultyCreatorResolver,
            TestAccessValidator testAccessValidator
    ) {
        this.testRepository = testRepository;
        this.sectionRepository = sectionRepository;
        this.testQuestionRepository = testQuestionRepository;
        this.questionRepository = questionRepository;
        this.attemptRepository = attemptRepository;
        this.facultyCreatorResolver = facultyCreatorResolver;
        this.testAccessValidator = testAccessValidator;
    }

    @Override
    @Transactional
    public TestDetailResponse createTest(Long currentUserId, CreateTestRequest request) {
        String title = request.title().trim();
        String subject = request.subject().trim();
        validateScheduleAndMarks(
                request.durationMinutes(),
                request.startTime(),
                request.endTime(),
                request.totalMarks(),
                request.passingMarks()
        );
        if (testRepository.existsByTitleIgnoreCaseAndSubjectIgnoreCaseAndStatusNot(
                title, subject, TestStatus.ARCHIVED)) {
            throw new DuplicateResourceException(
                    "An examination with this title already exists for subject: " + subject);
        }

        Faculty creator = facultyCreatorResolver.resolveCreator(currentUserId);
        Test test = new Test();
        test.setTitle(title);
        test.setDescription(trimOrNull(request.description()));
        test.setSubject(subject);
        test.setInstructions(trimOrNull(request.instructions()));
        test.setDurationMinutes(request.durationMinutes());
        test.setStartTime(request.startTime());
        test.setEndTime(request.endTime());
        test.setTotalMarks(request.totalMarks());
        test.setPassingMarks(request.passingMarks());
        test.setNegativeMarkingEnabled(Boolean.TRUE.equals(request.negativeMarkingEnabled()));
        test.setRandomizeQuestions(Boolean.TRUE.equals(request.randomizeQuestions()));
        test.setRandomizeOptions(Boolean.TRUE.equals(request.randomizeOptions()));
        test.setStatus(TestStatus.DRAFT);
        test.setCreatedBy(creator);

        if (request.sections() != null && !request.sections().isEmpty()) {
            Set<Integer> sectionOrders = new HashSet<>();
            Set<Long> usedQuestionIds = new HashSet<>();
            for (TestSectionRequest sectionReq : request.sections()) {
                if (!sectionOrders.add(sectionReq.displayOrder())) {
                    throw new BadRequestException("Duplicate section display order: " + sectionReq.displayOrder());
                }
                TestSection section = new TestSection();
                section.setTitle(sectionReq.title().trim());
                section.setDescription(trimOrNull(sectionReq.description()));
                section.setDisplayOrder(sectionReq.displayOrder());
                section.setSectionMarks(sectionReq.sectionMarks());
                test.addSection(section);

                if (sectionReq.questions() != null && !sectionReq.questions().isEmpty()) {
                    populateInlineQuestions(test, section, sectionReq.questions(), usedQuestionIds);
                }
            }
        }

        Test saved = testRepository.save(test);
        return buildDetailResponse(saved.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public TestDetailResponse getTestById(Long testId) {
        return buildDetailResponse(testId);
    }

    @Override
    @Transactional(readOnly = true)
    public TestDetailResponse getTestById(Long testId, UserPrincipal principal) {
        loadAuthorizedTest(testId, principal);
        return buildDetailResponse(testId);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<TestSummaryResponse> listTests(
            String keyword,
            String subject,
            TestStatus status,
            Pageable pageable
    ) {
        return listTests(keyword, subject, status, pageable, null);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<TestSummaryResponse> listTests(
            String keyword,
            String subject,
            TestStatus status,
            Pageable pageable,
            UserPrincipal principal
    ) {
        if (pageable.getPageSize() > 100) {
            throw new BadRequestException("Page size must not exceed 100");
        }
        Long ownerUserId = (principal != null && principal.getRole() == RoleName.FACULTY)
                ? principal.getUserId()
                : null;
        Specification<Test> spec = TestSpecification.filterBy(keyword, subject, status, ownerUserId);
        Page<TestSummaryResponse> page = testRepository.findAll(spec, pageable)
                .map(this::toSummaryResponse);
        return PagedResponse.from(page);
    }

    @Override
    @Transactional
    public TestDetailResponse updateTest(Long testId, UpdateTestRequest request, UserPrincipal principal) {
        Test test = loadEditableDraft(testId, principal);
        String title = request.title().trim();
        String subject = request.subject().trim();

        validateScheduleAndMarks(
                request.durationMinutes(),
                request.startTime(),
                request.endTime(),
                request.totalMarks(),
                request.passingMarks()
        );
        if (testRepository.existsByTitleIgnoreCaseAndSubjectIgnoreCaseAndStatusNotAndIdNot(
                title, subject, TestStatus.ARCHIVED, testId)) {
            throw new DuplicateResourceException(
                    "Another examination with this title already exists for subject: " + subject);
        }

        test.setTitle(title);
        test.setDescription(trimOrNull(request.description()));
        test.setSubject(subject);
        test.setInstructions(trimOrNull(request.instructions()));
        test.setDurationMinutes(request.durationMinutes());
        test.setStartTime(request.startTime());
        test.setEndTime(request.endTime());
        test.setTotalMarks(request.totalMarks());
        test.setPassingMarks(request.passingMarks());
        if (request.negativeMarkingEnabled() != null) {
            test.setNegativeMarkingEnabled(request.negativeMarkingEnabled());
        }
        if (request.randomizeQuestions() != null) {
            test.setRandomizeQuestions(request.randomizeQuestions());
        }
        if (request.randomizeOptions() != null) {
            test.setRandomizeOptions(request.randomizeOptions());
        }

        testRepository.save(test);
        return buildDetailResponse(testId);
    }

    @Override
    @Transactional
    public void deleteDraftTest(Long testId, UserPrincipal principal) {
        Test test = loadAuthorizedTest(testId, principal);
        if (test.getStatus() != TestStatus.DRAFT) {
            throw new BadRequestException("Only DRAFT tests can be deleted");
        }
        if (attemptRepository.existsByTestId(testId)) {
            throw new BadRequestException("Cannot delete a test that already has attempts");
        }
        testRepository.delete(test);
    }

    @Override
    @Transactional
    public TestDetailResponse addSection(Long testId, TestSectionRequest request, UserPrincipal principal) {
        Test test = loadEditableDraft(testId, principal);
        if (sectionRepository.existsByTestIdAndDisplayOrder(testId, request.displayOrder())) {
            throw new DuplicateResourceException("Section display order already exists: " + request.displayOrder());
        }

        TestSection section = new TestSection();
        section.setTest(test);
        section.setTitle(request.title().trim());
        section.setDescription(trimOrNull(request.description()));
        section.setDisplayOrder(request.displayOrder());
        section.setSectionMarks(request.sectionMarks());
        TestSection savedSection = sectionRepository.save(section);
        test.getSections().add(savedSection);

        if (request.questions() != null && !request.questions().isEmpty()) {
            addQuestionsInternal(test, savedSection, request.questions());
        }
        return buildDetailResponse(testId);
    }

    @Override
    @Transactional
    public TestDetailResponse updateSection(
            Long testId,
            Long sectionId,
            TestSectionRequest request,
            UserPrincipal principal
    ) {
        loadEditableDraft(testId, principal);
        TestSection section = sectionRepository.findByIdAndTestId(sectionId, testId)
                .orElseThrow(() -> new ResourceNotFoundException("Section not found for test: " + sectionId));

        if (sectionRepository.existsByTestIdAndDisplayOrderAndIdNot(testId, request.displayOrder(), sectionId)) {
            throw new DuplicateResourceException("Section display order already exists: " + request.displayOrder());
        }

        section.setTitle(request.title().trim());
        section.setDescription(trimOrNull(request.description()));
        section.setDisplayOrder(request.displayOrder());
        section.setSectionMarks(request.sectionMarks());
        sectionRepository.save(section);
        return buildDetailResponse(testId);
    }

    @Override
    @Transactional
    public TestDetailResponse deleteSection(Long testId, Long sectionId, UserPrincipal principal) {
        Test test = loadEditableDraft(testId, principal);
        TestSection section = sectionRepository.findByIdAndTestId(sectionId, testId)
                .orElseThrow(() -> new ResourceNotFoundException("Section not found for test: " + sectionId));
        test.getSections().remove(section);
        sectionRepository.delete(section);
        return buildDetailResponse(testId);
    }

    @Override
    @Transactional
    public TestDetailResponse addQuestionsToSection(
            Long testId,
            Long sectionId,
            List<TestQuestionRequest> requests,
            UserPrincipal principal
    ) {
        if (requests == null || requests.isEmpty()) {
            throw new BadRequestException("At least one question must be provided");
        }
        Test test = loadEditableDraft(testId, principal);
        TestSection section = sectionRepository.findByIdAndTestId(sectionId, testId)
                .orElseThrow(() -> new ResourceNotFoundException("Section not found for test: " + sectionId));

        addQuestionsInternal(test, section, requests);
        return buildDetailResponse(testId);
    }

    @Override
    @Transactional
    public TestDetailResponse addQuestionsByFilter(
            Long testId,
            Long sectionId,
            AddQuestionsByFilterRequest filterRequest,
            UserPrincipal principal
    ) {
        Test test = loadEditableDraft(testId, principal);
        TestSection section = sectionRepository.findByIdAndTestId(sectionId, testId)
                .orElseThrow(() -> new ResourceNotFoundException("Section not found for test: " + sectionId));

        int limit = filterRequest.limit() != null ? filterRequest.limit() : 10;
        Specification<QuestionEntity> spec = QuestionSpecification.filterBy(
                filterRequest.keyword(),
                filterRequest.questionType(),
                filterRequest.difficulty(),
                filterRequest.subject(),
                filterRequest.tag(),
                true
        );

        List<QuestionEntity> candidates = questionRepository.findAll(
                spec, PageRequest.of(0, 100, Sort.by("id").ascending())).getContent();

        Set<Long> existingQuestionIds = testQuestionRepository
                .findByTestIdOrderBySectionDisplayOrderAscDisplayOrderAsc(testId)
                .stream()
                .map(tq -> tq.getQuestion().getId())
                .collect(Collectors.toSet());

        List<QuestionEntity> selected = candidates.stream()
                .filter(q -> !existingQuestionIds.contains(q.getId()))
                .limit(limit)
                .toList();

        if (selected.isEmpty()) {
            throw new BadRequestException("No matching unused active questions found in the Question Bank");
        }

        int nextOrder = testQuestionRepository.findMaxDisplayOrderBySectionId(sectionId) + 1;
        List<TestQuestion> toSave = new ArrayList<>();
        for (QuestionEntity question : selected) {
            TestQuestion tq = new TestQuestion();
            tq.setTest(test);
            tq.setSection(section);
            tq.setQuestion(question);
            tq.setMarks(question.getMarks());
            tq.setNegativeMarks(test.isNegativeMarkingEnabled() ? question.getNegativeMarks() : BigDecimal.ZERO);
            tq.setDisplayOrder(nextOrder++);
            toSave.add(tq);
        }
        testQuestionRepository.saveAll(toSave);
        return buildDetailResponse(testId);
    }

    @Override
    @Transactional
    public TestDetailResponse removeQuestionFromTest(Long testId, Long testQuestionId, UserPrincipal principal) {
        loadEditableDraft(testId, principal);
        TestQuestion mapping = testQuestionRepository.findByIdAndTestId(testQuestionId, testId)
                .orElseThrow(() -> new ResourceNotFoundException("Test question mapping not found: " + testQuestionId));
        testQuestionRepository.delete(mapping);
        return buildDetailResponse(testId);
    }

    @Override
    @Transactional
    public TestDetailResponse publishTest(Long testId) {
        return publishTestInternal(testId, null);
    }

    @Override
    @Transactional
    public TestDetailResponse publishTest(Long testId, UserPrincipal principal) {
        return publishTestInternal(testId, principal);
    }

    private TestDetailResponse publishTestInternal(Long testId, UserPrincipal principal) {
        Test test = testRepository.findByIdWithSections(testId)
                .orElseThrow(() -> new ResourceNotFoundException("Test not found: " + testId));
        if (principal != null) {
            testAccessValidator.requireAdminOrTestOwner(test, principal);
        }

        if (test.getStatus() != TestStatus.DRAFT) {
            throw new BadRequestException("Only DRAFT tests can be published");
        }
        validateScheduleAndMarks(
                test.getDurationMinutes(),
                test.getStartTime(),
                test.getEndTime(),
                test.getTotalMarks(),
                test.getPassingMarks()
        );
        if (!test.getEndTime().isAfter(Instant.now())) {
            throw new BadRequestException("Cannot publish a test whose end time has already passed");
        }

        List<TestSection> sections = test.getSections();
        if (sections.isEmpty()) {
            throw new BadRequestException("Test must have at least one section before publishing");
        }

        List<TestQuestion> allQuestions = testQuestionRepository.findByTestIdWithQuestion(testId);
        if (allQuestions.size() < MIN_QUESTIONS_TO_PUBLISH) {
            throw new BadRequestException("Examination must contain at least "
                    + MIN_QUESTIONS_TO_PUBLISH + " questions before publishing (currently " + allQuestions.size() + ")");
        }

        Map<Long, List<TestQuestion>> questionsBySection = allQuestions.stream()
                .collect(Collectors.groupingBy(tq -> tq.getSection().getId()));

        BigDecimal sumSectionMarks = BigDecimal.ZERO;
        for (TestSection section : sections) {
            List<TestQuestion> sectionQuestions = questionsBySection.getOrDefault(section.getId(), List.of());
            if (sectionQuestions.isEmpty()) {
                throw new BadRequestException("Section '" + section.getTitle() + "' has no questions");
            }
            BigDecimal sumQuestionMarks = sectionQuestions.stream()
                    .map(TestQuestion::getMarks)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            if (sumQuestionMarks.compareTo(section.getSectionMarks()) != 0) {
                throw new BadRequestException("Section '" + section.getTitle() + "' question marks ("
                        + sumQuestionMarks + ") must equal sectionMarks (" + section.getSectionMarks() + ")");
            }
            sumSectionMarks = sumSectionMarks.add(section.getSectionMarks());
        }

        if (sumSectionMarks.compareTo(test.getTotalMarks()) != 0) {
            throw new BadRequestException("Sum of section marks (" + sumSectionMarks
                    + ") must equal test totalMarks (" + test.getTotalMarks() + ")");
        }

        test.setStatus(TestStatus.PUBLISHED);
        testRepository.save(test);
        return buildDetailResponse(testId);
    }

    @Override
    @Transactional
    public TestDetailResponse closeTest(Long testId, UserPrincipal principal) {
        Test test = loadAuthorizedTest(testId, principal);
        if (test.getStatus() != TestStatus.PUBLISHED) {
            throw new BadRequestException("Only PUBLISHED tests can be closed");
        }
        test.setStatus(TestStatus.CLOSED);
        testRepository.save(test);
        return buildDetailResponse(testId);
    }

    private void populateInlineQuestions(
            Test test,
            TestSection section,
            List<TestQuestionRequest> requests,
            Set<Long> usedQuestionIds
    ) {
        int nextOrder = 1;
        Set<Integer> sectionOrders = new HashSet<>();
        for (TestQuestionRequest req : requests) {
            QuestionEntity question = questionRepository.findById(req.questionId())
                    .orElseThrow(() -> new ResourceNotFoundException("Question not found: " + req.questionId()));
            if (!question.isActive()) {
                throw new BadRequestException("Cannot add inactive question: " + req.questionId());
            }
            if (!usedQuestionIds.add(question.getId())) {
                throw new DuplicateResourceException("Question " + question.getId() + " is duplicated in this test");
            }
            int order = req.displayOrder() != null ? req.displayOrder() : nextOrder;
            nextOrder = Math.max(nextOrder, order) + 1;
            if (!sectionOrders.add(order)) {
                throw new BadRequestException("Duplicate question display order " + order + " in section");
            }
            section.addTestQuestion(buildTestQuestion(test, section, question, req, order));
        }
    }

    private void addQuestionsInternal(Test test, TestSection section, List<TestQuestionRequest> requests) {
        int nextOrder = testQuestionRepository.findMaxDisplayOrderBySectionId(section.getId()) + 1;
        List<TestQuestion> toSave = new ArrayList<>();
        Set<Long> batchQuestionIds = new HashSet<>();
        Set<Integer> batchOrders = new HashSet<>();

        for (TestQuestionRequest req : requests) {
            QuestionEntity question = questionRepository.findById(req.questionId())
                    .orElseThrow(() -> new ResourceNotFoundException("Question not found: " + req.questionId()));
            if (!question.isActive()) {
                throw new BadRequestException("Cannot add inactive question: " + req.questionId());
            }
            if (!batchQuestionIds.add(question.getId())
                    || testQuestionRepository.existsByTestIdAndQuestionId(test.getId(), question.getId())) {
                throw new DuplicateResourceException("Question " + question.getId() + " is already in this test");
            }

            int order = req.displayOrder() != null ? req.displayOrder() : nextOrder;
            nextOrder = Math.max(nextOrder, order) + 1;
            if (!batchOrders.add(order)
                    || testQuestionRepository.existsBySectionIdAndDisplayOrder(section.getId(), order)) {
                throw new DuplicateResourceException("Display order " + order + " already exists in section");
            }
            toSave.add(buildTestQuestion(test, section, question, req, order));
        }
        testQuestionRepository.saveAll(toSave);
    }

    private TestQuestion buildTestQuestion(
            Test test,
            TestSection section,
            QuestionEntity question,
            TestQuestionRequest req,
            int displayOrder
    ) {
        BigDecimal marks = req.marks() != null ? req.marks() : question.getMarks();
        if (marks == null || marks.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Question marks must be greater than zero");
        }
        BigDecimal negativeMarks;
        if (!test.isNegativeMarkingEnabled()) {
            if (req.negativeMarks() != null && req.negativeMarks().compareTo(BigDecimal.ZERO) > 0) {
                throw new BadRequestException("Negative marks cannot exceed 0 when negative marking is disabled");
            }
            negativeMarks = BigDecimal.ZERO;
        } else {
            negativeMarks = req.negativeMarks() != null ? req.negativeMarks() : question.getNegativeMarks();
            if (negativeMarks.compareTo(BigDecimal.ZERO) < 0) {
                throw new BadRequestException("Negative marks cannot be negative");
            }
            if (negativeMarks.compareTo(marks) > 0) {
                throw new BadRequestException("Negative marks cannot exceed question marks");
            }
        }

        TestQuestion tq = new TestQuestion();
        tq.setTest(test);
        tq.setSection(section);
        tq.setQuestion(question);
        tq.setMarks(marks);
        tq.setNegativeMarks(negativeMarks);
        tq.setDisplayOrder(displayOrder);
        return tq;
    }

    private Test loadAuthorizedTest(Long testId, UserPrincipal principal) {
        Test test = testRepository.findByIdWithSections(testId)
                .orElseThrow(() -> new ResourceNotFoundException("Test not found: " + testId));
        if (principal != null) {
            testAccessValidator.requireAdminOrTestOwner(test, principal);
        }
        return test;
    }

    private Test loadEditableDraft(Long testId, UserPrincipal principal) {
        Test test = loadAuthorizedTest(testId, principal);
        if (test.getStatus() != TestStatus.DRAFT) {
            throw new BadRequestException("Only DRAFT tests can be modified");
        }
        return test;
    }

    private void validateScheduleAndMarks(
            int durationMinutes,
            Instant startTime,
            Instant endTime,
            BigDecimal totalMarks,
            BigDecimal passingMarks
    ) {
        if (durationMinutes <= 0) {
            throw new BadRequestException("Duration must be greater than zero");
        }
        if (!endTime.isAfter(startTime)) {
            throw new BadRequestException("End time must be after start time");
        }
        long windowMinutes = ChronoUnit.MINUTES.between(startTime, endTime);
        if (windowMinutes < durationMinutes) {
            throw new BadRequestException(
                    "Exam window (" + windowMinutes + " min) must be at least duration (" + durationMinutes + " min)");
        }
        if (totalMarks.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Total marks must be greater than zero");
        }
        if (passingMarks.compareTo(BigDecimal.ZERO) < 0 || passingMarks.compareTo(totalMarks) > 0) {
            throw new BadRequestException("Passing marks must be between 0 and total marks");
        }
    }

    private TestDetailResponse buildDetailResponse(Long testId) {
        Test test = testRepository.findByIdWithSections(testId)
                .orElseThrow(() -> new ResourceNotFoundException("Test not found: " + testId));
        List<TestQuestion> mappedQuestions = testQuestionRepository.findByTestIdWithQuestion(testId);
        Map<Long, List<TestQuestion>> bySection = mappedQuestions.stream()
                .collect(Collectors.groupingBy(tq -> tq.getSection().getId()));

        List<TestSectionResponse> sectionResponses = test.getSections().stream()
                .sorted(Comparator.comparingInt(TestSection::getDisplayOrder))
                .map(section -> {
                    List<TestQuestion> secQuestions = bySection.getOrDefault(section.getId(), List.of());
                    BigDecimal configuredSectionMarks = secQuestions.stream()
                            .map(TestQuestion::getMarks)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    List<TestQuestionResponse> questionResponses = secQuestions.stream()
                            .sorted(Comparator.comparingInt(TestQuestion::getDisplayOrder))
                            .map(tq -> new TestQuestionResponse(
                                    tq.getId(),
                                    tq.getQuestion().getId(),
                                    tq.getQuestion().getTitle(),
                                    tq.getQuestion().getQuestionType(),
                                    tq.getQuestion().getDifficulty(),
                                    tq.getQuestion().getSubject(),
                                    tq.getQuestion().getTopic(),
                                    tq.getMarks(),
                                    tq.getNegativeMarks(),
                                    tq.getDisplayOrder()
                            ))
                            .toList();
                    return new TestSectionResponse(
                            section.getId(),
                            section.getTitle(),
                            section.getDescription(),
                            section.getDisplayOrder(),
                            section.getSectionMarks(),
                            configuredSectionMarks,
                            questionResponses.size(),
                            questionResponses
                    );
                })
                .toList();

        BigDecimal configuredMarks = mappedQuestions.stream()
                .map(TestQuestion::getMarks)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new TestDetailResponse(
                test.getId(),
                test.getTitle(),
                test.getDescription(),
                test.getSubject(),
                test.getInstructions(),
                test.getDurationMinutes(),
                test.getStartTime(),
                test.getEndTime(),
                test.getTotalMarks(),
                test.getPassingMarks(),
                configuredMarks,
                test.isNegativeMarkingEnabled(),
                test.isRandomizeQuestions(),
                test.isRandomizeOptions(),
                test.getStatus(),
                test.isResultsPublished(),
                mappedQuestions.size(),
                test.getCreatedBy().getUser().getFullName(),
                sectionResponses,
                test.getCreatedAt(),
                test.getUpdatedAt()
        );
    }

    private TestSummaryResponse toSummaryResponse(Test test) {
        List<TestQuestion> questions = testQuestionRepository.findByTestIdWithQuestion(test.getId());
        return new TestSummaryResponse(
                test.getId(),
                test.getTitle(),
                test.getSubject(),
                test.getDurationMinutes(),
                test.getStartTime(),
                test.getEndTime(),
                test.getTotalMarks(),
                test.getPassingMarks(),
                test.isNegativeMarkingEnabled(),
                test.isRandomizeQuestions(),
                test.isRandomizeOptions(),
                test.getStatus(),
                test.getSections().size(),
                questions.size(),
                test.getCreatedBy().getUser().getFullName(),
                test.getCreatedAt()
        );
    }

    private String trimOrNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
