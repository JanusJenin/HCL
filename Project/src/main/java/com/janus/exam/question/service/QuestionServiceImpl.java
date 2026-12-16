package com.janus.exam.question.service;

import com.janus.exam.common.exception.BadRequestException;
import com.janus.exam.common.exception.DuplicateResourceException;
import com.janus.exam.common.exception.ForbiddenOperationException;
import com.janus.exam.common.exception.ResourceNotFoundException;
import com.janus.exam.question.dto.CsvImportSummaryResponse;
import com.janus.exam.question.dto.CsvRowError;
import com.janus.exam.question.dto.OptionResponse;
import com.janus.exam.question.dto.QuestionRequest;
import com.janus.exam.question.dto.QuestionResponse;
import com.janus.exam.question.dto.StudentOptionResponse;
import com.janus.exam.question.dto.StudentQuestionResponse;
import com.janus.exam.question.dto.UpdateQuestionTagsRequest;
import com.janus.exam.question.entity.DifficultyLevel;
import com.janus.exam.question.entity.QuestionEntity;
import com.janus.exam.question.entity.QuestionOption;
import com.janus.exam.question.entity.QuestionType;
import com.janus.exam.question.entity.Tag;
import com.janus.exam.question.factory.Question;
import com.janus.exam.question.factory.QuestionFactory;
import com.janus.exam.question.factory.QuestionOptionData;
import com.janus.exam.question.repository.QuestionRepository;
import com.janus.exam.question.repository.TagRepository;
import com.janus.exam.security.UserPrincipal;
import com.janus.exam.test.repository.TestQuestionRepository;
import com.janus.exam.user.dto.PagedResponse;
import com.janus.exam.user.entity.Faculty;
import com.janus.exam.user.entity.RoleName;
import com.janus.exam.user.service.FacultyCreatorResolver;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/**
 * Implements question bank CRUD, sealed-type validation via QuestionFactory, tag management, and CSV import.
 */
@Service
public class QuestionServiceImpl implements QuestionService {

    private final QuestionRepository questionRepository;
    private final TagRepository tagRepository;
    private final FacultyCreatorResolver facultyCreatorResolver;
    private final TestQuestionRepository testQuestionRepository;
    private final QuestionFactory questionFactory;
    private final CsvQuestionImportParser csvParser;

    public QuestionServiceImpl(
            QuestionRepository questionRepository,
            TagRepository tagRepository,
            FacultyCreatorResolver facultyCreatorResolver,
            TestQuestionRepository testQuestionRepository,
            QuestionFactory questionFactory,
            CsvQuestionImportParser csvParser
    ) {
        this.questionRepository = questionRepository;
        this.tagRepository = tagRepository;
        this.facultyCreatorResolver = facultyCreatorResolver;
        this.testQuestionRepository = testQuestionRepository;
        this.questionFactory = questionFactory;
        this.csvParser = csvParser;
    }

    @Override
    @Transactional
    public QuestionResponse createQuestion(Long currentUserId, QuestionRequest request) {
        Question domainQuestion = questionFactory.createAndValidate(request);
        ensureNotDuplicate(domainQuestion.title(), domainQuestion.subject(), null);

        Faculty creator = facultyCreatorResolver.resolveCreator(currentUserId);
        QuestionEntity entity = new QuestionEntity();
        entity.setCreatedBy(creator);
        applyDomainModelToEntity(domainQuestion, entity);

        QuestionEntity saved = questionRepository.save(entity);
        return toFacultyResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public QuestionResponse getQuestionById(Long questionId) {
        QuestionEntity entity = questionRepository.findByIdWithDetails(questionId)
                .orElseThrow(() -> new ResourceNotFoundException("Question not found: " + questionId));
        return toFacultyResponse(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<QuestionResponse> searchQuestions(
            String keyword,
            QuestionType questionType,
            DifficultyLevel difficulty,
            String subject,
            String tag,
            Boolean activeOnly,
            Pageable pageable
    ) {
        validatePageSize(pageable);
        Specification<QuestionEntity> spec = QuestionSpecification.filterBy(
                keyword, questionType, difficulty, subject, tag, activeOnly
        );
        Page<QuestionResponse> page = questionRepository.findAll(spec, pageable)
                .map(this::toFacultyResponse);
        return PagedResponse.from(page);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<QuestionResponse> getQuestionsByTag(String tagName, Pageable pageable) {
        validatePageSize(pageable);
        if (tagName == null || tagName.isBlank()) {
            throw new BadRequestException("Tag name is required");
        }
        Page<QuestionResponse> page = questionRepository.findActiveByTagName(tagName.trim(), pageable)
                .map(this::toFacultyResponse);
        return PagedResponse.from(page);
    }

    @Override
    @Transactional
    public QuestionResponse updateQuestion(Long questionId, QuestionRequest request, UserPrincipal principal) {
        QuestionEntity entity = questionRepository.findByIdWithDetails(questionId)
                .orElseThrow(() -> new ResourceNotFoundException("Question not found: " + questionId));
        requireAdminOrCreator(entity, principal);

        Question domainQuestion = questionFactory.createAndValidate(request);
        ensureNotDuplicate(domainQuestion.title(), domainQuestion.subject(), questionId);

        entity.clearOptions();
        questionRepository.flush();
        applyDomainModelToEntity(domainQuestion, entity);

        QuestionEntity saved = questionRepository.save(entity);
        return toFacultyResponse(saved);
    }

    @Override
    @Transactional
    public void deleteQuestion(Long questionId, UserPrincipal principal) {
        QuestionEntity entity = questionRepository.findByIdWithDetails(questionId)
                .orElseThrow(() -> new ResourceNotFoundException("Question not found: " + questionId));
        requireAdminOrCreator(entity, principal);

        if (testQuestionRepository.existsByQuestionId(questionId)) {
            // Preserve referential integrity for existing tests by archiving instead of hard-deleting
            entity.setActive(false);
            questionRepository.save(entity);
            return;
        }
        questionRepository.delete(entity);
    }

    @Override
    @Transactional
    public QuestionResponse updateQuestionTags(
            Long questionId,
            UpdateQuestionTagsRequest request,
            UserPrincipal principal
    ) {
        QuestionEntity entity = questionRepository.findByIdWithDetails(questionId)
                .orElseThrow(() -> new ResourceNotFoundException("Question not found: " + questionId));
        requireAdminOrCreator(entity, principal);

        Set<String> normalized = request.tags().stream()
                .map(t -> t.trim().toLowerCase())
                .collect(Collectors.toCollection(LinkedHashSet::new));
        entity.setTags(resolveOrCreateTags(normalized));
        QuestionEntity saved = questionRepository.save(entity);
        return toFacultyResponse(saved);
    }

    private void requireAdminOrCreator(QuestionEntity entity, UserPrincipal principal) {
        if (principal == null || principal.getRole() == RoleName.ADMIN) {
            return;
        }
        if (principal.getRole() == RoleName.FACULTY
                && entity.getCreatedBy().getUser().getId().equals(principal.getUserId())) {
            return;
        }
        throw new ForbiddenOperationException("Only ADMIN or the faculty who created the question can modify it");
    }

    @Override
    @Transactional
    public CsvImportSummaryResponse importQuestionsFromCsv(Long currentUserId, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("CSV file must not be empty");
        }

        List<CsvQuestionImportParser.ParsedRow> parsedRows;
        try {
            parsedRows = csvParser.parse(file.getInputStream());
        } catch (IOException ex) {
            throw new BadRequestException("Unable to read uploaded CSV file");
        }

        Faculty creator = facultyCreatorResolver.resolveCreator(currentUserId);
        List<Long> importedIds = new ArrayList<>();
        List<CsvRowError> errors = new ArrayList<>();
        Set<String> batchKeys = new HashSet<>();

        for (CsvQuestionImportParser.ParsedRow row : parsedRows) {
            if (!row.isValid()) {
                errors.add(new CsvRowError(row.rowNumber(), row.title(), row.error()));
                continue;
            }
            try {
                Question domainQuestion = questionFactory.createAndValidate(row.request());
                String key = (domainQuestion.title() + "||" + domainQuestion.subject()).toLowerCase();
                if (!batchKeys.add(key)
                        || questionRepository.existsByTitleIgnoreCaseAndSubjectIgnoreCaseAndActiveTrue(
                        domainQuestion.title(), domainQuestion.subject())) {
                    throw new DuplicateResourceException(
                            "Duplicate question for subject '" + domainQuestion.subject() + "'");
                }

                QuestionEntity entity = new QuestionEntity();
                entity.setCreatedBy(creator);
                applyDomainModelToEntity(domainQuestion, entity);
                QuestionEntity saved = questionRepository.save(entity);
                importedIds.add(saved.getId());
            } catch (RuntimeException ex) {
                errors.add(new CsvRowError(row.rowNumber(), row.title(), ex.getMessage()));
            }
        }

        return new CsvImportSummaryResponse(
                parsedRows.size(),
                importedIds.size(),
                errors.size(),
                importedIds,
                errors
        );
    }

    @Override
    public StudentQuestionResponse toStudentSafeView(QuestionEntity entity) {
        Question domainQuestion = questionFactory.fromEntity(entity);
        List<StudentOptionResponse> safeOptions = domainQuestion.options().stream()
                .sorted(Comparator.comparingInt(QuestionOptionData::displayOrder))
                .map(opt -> new StudentOptionResponse(opt.id(), opt.optionText(), opt.displayOrder()))
                .toList();

        return new StudentQuestionResponse(
                domainQuestion.id(),
                domainQuestion.title(),
                domainQuestion.description(),
                domainQuestion.type(),
                domainQuestion.subject(),
                domainQuestion.topic(),
                domainQuestion.difficulty(),
                domainQuestion.marks(),
                domainQuestion.negativeMarks(),
                safeOptions
        );
    }

    private void applyDomainModelToEntity(Question domainQuestion, QuestionEntity entity) {
        entity.setTitle(domainQuestion.title());
        entity.setDescription(domainQuestion.description());
        entity.setQuestionType(domainQuestion.type());
        entity.setSubject(domainQuestion.subject());
        entity.setTopic(domainQuestion.topic());
        entity.setDifficulty(domainQuestion.difficulty());
        entity.setMarks(domainQuestion.marks());
        entity.setNegativeMarks(domainQuestion.negativeMarks());
        entity.setExplanation(domainQuestion.explanation());
        entity.setActive(true);

        domainQuestion.options().stream()
                .sorted(Comparator.comparingInt(QuestionOptionData::displayOrder))
                .forEach(optData -> {
                    QuestionOption option = new QuestionOption();
                    option.setOptionText(optData.optionText());
                    option.setCorrect(optData.correct());
                    option.setDisplayOrder(optData.displayOrder());
                    entity.addOption(option);
                });

        entity.setTags(resolveOrCreateTags(domainQuestion.tags()));
    }

    private Set<Tag> resolveOrCreateTags(Set<String> tagNames) {
        Set<Tag> resolved = new LinkedHashSet<>();
        for (String name : tagNames) {
            Tag tag = tagRepository.findByNameIgnoreCase(name)
                    .orElseGet(() -> tagRepository.save(new Tag(name)));
            resolved.add(tag);
        }
        return resolved;
    }

    private void ensureNotDuplicate(String title, String subject, Long excludeId) {
        boolean duplicate = excludeId == null
                ? questionRepository.existsByTitleIgnoreCaseAndSubjectIgnoreCaseAndActiveTrue(title, subject)
                : questionRepository.existsByTitleIgnoreCaseAndSubjectIgnoreCaseAndActiveTrueAndIdNot(
                title, subject, excludeId);
        if (duplicate) {
            throw new DuplicateResourceException(
                    "An active question with this title already exists in subject: " + subject);
        }
    }

    private QuestionResponse toFacultyResponse(QuestionEntity entity) {
        Question domainQuestion = questionFactory.fromEntity(entity);
        List<OptionResponse> options = domainQuestion.options().stream()
                .sorted(Comparator.comparingInt(QuestionOptionData::displayOrder))
                .map(opt -> new OptionResponse(opt.id(), opt.optionText(), opt.correct(), opt.displayOrder()))
                .toList();

        return new QuestionResponse(
                entity.getId(),
                domainQuestion.title(),
                domainQuestion.description(),
                domainQuestion.type(),
                domainQuestion.subject(),
                domainQuestion.topic(),
                domainQuestion.difficulty(),
                domainQuestion.marks(),
                domainQuestion.negativeMarks(),
                domainQuestion.explanation(),
                questionFactory.describeScoringMode(domainQuestion),
                entity.isActive(),
                entity.getCreatedBy().getUser().getFullName(),
                options,
                domainQuestion.tags(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    private void validatePageSize(Pageable pageable) {
        if (pageable.getPageSize() > 100) {
            throw new BadRequestException("Page size must not exceed 100");
        }
    }
}
