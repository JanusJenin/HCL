package com.janus.exam.result;

import com.janus.exam.attempt.entity.Attempt;
import com.janus.exam.attempt.entity.AttemptAnswer;
import com.janus.exam.attempt.repository.AttemptAnswerRepository;
import com.janus.exam.common.exception.ForbiddenOperationException;
import com.janus.exam.question.entity.DifficultyLevel;
import com.janus.exam.question.entity.QuestionEntity;
import com.janus.exam.question.entity.QuestionType;
import com.janus.exam.result.analytics.CsvReportExporter;
import com.janus.exam.result.dto.QuestionDifficultyDto;
import com.janus.exam.result.dto.TopperEntryDto;
import com.janus.exam.result.entity.EvaluationStatus;
import com.janus.exam.result.repository.ResultRepository;
import com.janus.exam.result.service.AnalyticsServiceImpl;
import com.janus.exam.security.UserPrincipal;
import com.janus.exam.test.entity.TestQuestion;
import com.janus.exam.test.entity.TestSection;
import com.janus.exam.test.repository.TestQuestionRepository;
import com.janus.exam.test.repository.TestRepository;
import com.janus.exam.test.service.TestAccessValidator;
import com.janus.exam.user.dto.PagedResponse;
import com.janus.exam.user.entity.AppUser;
import com.janus.exam.user.entity.Faculty;
import com.janus.exam.user.entity.Role;
import com.janus.exam.user.entity.RoleName;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AnalyticsServiceImplUnitTest {

    @Mock
    private TestRepository testRepository;

    @Mock
    private TestQuestionRepository testQuestionRepository;

    @Mock
    private ResultRepository resultRepository;

    @Mock
    private AttemptAnswerRepository attemptAnswerRepository;

    private AnalyticsServiceImpl analyticsService;
    private UserPrincipal adminPrincipal;
    private UserPrincipal otherFacultyPrincipal;
    private com.janus.exam.test.entity.Test sampleTest;

    @BeforeEach
    void setUp() {
        analyticsService = new AnalyticsServiceImpl(
                testRepository,
                testQuestionRepository,
                resultRepository,
                attemptAnswerRepository,
                new TestAccessValidator(),
                new CsvReportExporter()
        );
        adminPrincipal = createPrincipal(1L, RoleName.ADMIN);
        otherFacultyPrincipal = createPrincipal(99L, RoleName.FACULTY);

        AppUser ownerUser = new AppUser();
        ReflectionTestUtils.setField(ownerUser, "id", 10L);
        Faculty faculty = new Faculty();
        faculty.setUser(ownerUser);

        sampleTest = new com.janus.exam.test.entity.Test();
        ReflectionTestUtils.setField(sampleTest, "id", 50L);
        sampleTest.setTitle("Mocked Exam");
        sampleTest.setSubject("CS");
        sampleTest.setTotalMarks(new BigDecimal("10.00"));
        sampleTest.setPassingMarks(new BigDecimal("4.00"));
        sampleTest.setCreatedBy(faculty);
    }

    @Test
    void handlesEmptyQuestionsOutOfRangePaginationAndDifficultyThresholds() {
        when(testRepository.findByIdWithSections(50L)).thenReturn(Optional.of(sampleTest));
        when(testQuestionRepository.findByTestIdWithQuestion(50L)).thenReturn(List.of());
        assertThat(analyticsService.getQuestionDifficultyAnalytics(50L, adminPrincipal)).isEmpty();

        when(resultRepository.findCompletedByTestIdOrderByScoreDesc(50L, EvaluationStatus.COMPLETED))
                .thenReturn(List.of());
        PagedResponse<TopperEntryDto> emptyPage = analyticsService.getToppers(50L, PageRequest.of(3, 10), adminPrincipal);
        assertThat(emptyPage.items()).isEmpty();
        assertThat(emptyPage.totalElements()).isZero();

        // Difficulty index boundary checks: 70.00% = EASY, 40.00% = MEDIUM, 30.00% = HARD, 0 valid = NO_RESPONSES
        TestSection sec = new TestSection();
        ReflectionTestUtils.setField(sec, "id", 1L);
        TestQuestion tqHard = buildTestQuestion(101L, 1001L, sec);
        Attempt a1 = new Attempt();
        ReflectionTestUtils.setField(a1, "id", 1L);

        when(testQuestionRepository.findByTestIdWithQuestion(50L)).thenReturn(List.of(tqHard));
        when(attemptAnswerRepository.findEvaluatedAnswersByTestId(50L, EvaluationStatus.COMPLETED))
                .thenReturn(List.of(
                        answer(a1, tqHard, Boolean.TRUE),
                        answer(a1, tqHard, Boolean.FALSE),
                        answer(a1, tqHard, Boolean.FALSE),
                        answer(a1, tqHard, Boolean.FALSE),
                        answer(a1, tqHard, null) // unanswered ignored from validResponses
                ));

        List<QuestionDifficultyDto> diff = analyticsService.getQuestionDifficultyAnalytics(50L, adminPrincipal);
        assertThat(diff).hasSize(1);
        assertThat(diff.get(0).validResponses()).isEqualTo(4);
        assertThat(diff.get(0).correctCount()).isEqualTo(1);
        assertThat(diff.get(0).difficultyIndex()).isEqualByComparingTo("25.00");
        assertThat(diff.get(0).interpretation()).isEqualTo("HARD");
    }

    @Test
    void nonOwnerFacultyIsRejectedBeforeAggregationsRun() {
        when(testRepository.findByIdWithSections(50L)).thenReturn(Optional.of(sampleTest));

        assertThatThrownBy(() -> analyticsService.getTestAnalytics(50L, otherFacultyPrincipal))
                .isInstanceOf(ForbiddenOperationException.class);
    }

    private TestQuestion buildTestQuestion(Long tqId, Long qId, TestSection sec) {
        QuestionEntity q = new QuestionEntity();
        ReflectionTestUtils.setField(q, "id", qId);
        q.setTitle("Q" + qId);
        q.setQuestionType(QuestionType.MCQ);
        q.setDifficulty(DifficultyLevel.HARD);

        TestQuestion tq = new TestQuestion();
        ReflectionTestUtils.setField(tq, "id", tqId);
        tq.setQuestion(q);
        tq.setSection(sec);
        tq.setMarks(new BigDecimal("2.00"));
        return tq;
    }

    private AttemptAnswer answer(Attempt attempt, TestQuestion tq, Boolean correct) {
        AttemptAnswer aa = new AttemptAnswer();
        aa.setAttempt(attempt);
        aa.setTestQuestion(tq);
        aa.setCorrect(correct);
        return aa;
    }

    private UserPrincipal createPrincipal(Long userId, RoleName roleName) {
        AppUser u = new AppUser();
        ReflectionTestUtils.setField(u, "id", userId);
        u.setEmail("user" + userId + "@exam.local");
        u.setPasswordHash("hash");
        u.setFullName("User " + userId);
        u.setRole(new Role(roleName, roleName.name()));
        u.setEnabled(true);
        u.setEmailVerified(true);
        return new UserPrincipal(u);
    }
}
