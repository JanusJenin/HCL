package com.janus.exam;

import com.janus.exam.attempt.entity.Attempt;
import com.janus.exam.attempt.entity.AttemptAnswer;
import com.janus.exam.attempt.entity.AttemptStatus;
import com.janus.exam.attempt.repository.AttemptAnswerRepository;
import com.janus.exam.attempt.repository.AttemptRepository;
import com.janus.exam.question.dto.OptionRequest;
import com.janus.exam.question.dto.QuestionRequest;
import com.janus.exam.question.dto.QuestionResponse;
import com.janus.exam.question.entity.DifficultyLevel;
import com.janus.exam.question.entity.QuestionType;
import com.janus.exam.question.service.QuestionService;
import com.janus.exam.result.analytics.ResultReport;
import com.janus.exam.result.entity.EvaluationStatus;
import com.janus.exam.result.entity.Result;
import com.janus.exam.result.repository.ResultRepository;
import com.janus.exam.result.service.AnalyticsService;
import com.janus.exam.result.service.EvaluationService;
import com.janus.exam.security.UserPrincipal;
import com.janus.exam.support.TestDatabaseCleaner;
import com.janus.exam.test.dto.AssignTestRequest;
import com.janus.exam.test.dto.CreateTestRequest;
import com.janus.exam.test.dto.TestDetailResponse;
import com.janus.exam.test.dto.TestQuestionRequest;
import com.janus.exam.test.dto.TestSectionRequest;
import com.janus.exam.test.entity.TestQuestion;
import com.janus.exam.test.repository.TestQuestionRepository;
import com.janus.exam.test.repository.TestRepository;
import com.janus.exam.test.service.TestAssignmentService;
import com.janus.exam.test.service.TestService;
import com.janus.exam.user.entity.AppUser;
import com.janus.exam.user.entity.Batch;
import com.janus.exam.user.entity.Faculty;
import com.janus.exam.user.entity.Role;
import com.janus.exam.user.entity.RoleName;
import com.janus.exam.user.entity.Student;
import com.janus.exam.user.repository.AppUserRepository;
import com.janus.exam.user.repository.BatchRepository;
import com.janus.exam.user.repository.FacultyRepository;
import com.janus.exam.user.repository.RoleRepository;
import com.janus.exam.user.repository.StudentRepository;
import jakarta.persistence.EntityManagerFactory;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Set;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.support.TransactionTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@TestPropertySource(properties = "spring.jpa.properties.hibernate.generate_statistics=true")
class DatabaseTransactionAndPerformanceTest {

    @Autowired
    private TestDatabaseCleaner databaseCleaner;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @Autowired
    private TransactionTemplate transactionTemplate;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private AppUserRepository userRepository;

    @Autowired
    private BatchRepository batchRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private FacultyRepository facultyRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private QuestionService questionService;

    @Autowired
    private TestService testService;

    @Autowired
    private TestRepository testRepository;

    @Autowired
    private TestQuestionRepository testQuestionRepository;

    @Autowired
    private TestAssignmentService assignmentService;

    @Autowired
    private AttemptRepository attemptRepository;

    @Autowired
    private AttemptAnswerRepository answerRepository;

    @Autowired
    private ResultRepository resultRepository;

    @Autowired
    private EvaluationService evaluationService;

    @Autowired
    private AnalyticsService analyticsService;

    @BeforeEach
    void setUp() {
        databaseCleaner.clearAll();
    }

    @Test
    void databaseConstraintsAndTransactionRollbackEnforceIntegrity() {
        Role studentRole = roleRepository.findByName(RoleName.STUDENT).orElseThrow();
        Batch batch = new Batch();
        batch.setCode("DB-BATCH-1");
        batch.setName("DB Batch");
        batch.setDepartment("CSE");
        batch.setAcademicYear("2025-2026");
        batch.setActive(true);
        Batch savedBatch = batchRepository.save(batch);

        AppUser stuUser = createUser("stu.db@exam.local", studentRole);
        Student student = new Student();
        student.setUser(stuUser);
        student.setRollNumber("DB-001");
        student.setBatch(savedBatch);
        student.setSemester(5);
        studentRepository.save(student);

        // Unique email constraint enforced at DB level
        AppUser dupEmailUser = createUnsavedUser("stu.db@exam.local", studentRole);
        assertThatThrownBy(() -> userRepository.saveAndFlush(dupEmailUser))
                .isInstanceOf(DataIntegrityViolationException.class);

        // Foreign key constraint: cannot delete a Batch referenced by a Student
        assertThatThrownBy(() -> {
            batchRepository.deleteById(savedBatch.getId());
            batchRepository.flush();
        }).isInstanceOf(DataIntegrityViolationException.class);

        // Transaction rollback on runtime exception leaves batch count unchanged
        long countBeforeRollback = batchRepository.count();
        assertThatThrownBy(() -> transactionTemplate.executeWithoutResult(status -> {
            Batch transientBatch = new Batch();
            transientBatch.setCode("ROLLED-BACK-BATCH");
            transientBatch.setName("Should Rollback");
            transientBatch.setDepartment("IT");
            transientBatch.setAcademicYear("2025-2026");
            batchRepository.saveAndFlush(transientBatch);
            throw new IllegalStateException("Simulated failure triggering rollback");
        })).isInstanceOf(IllegalStateException.class);

        assertThat(batchRepository.count()).isEqualTo(countBeforeRollback);
        assertThat(batchRepository.findByCodeIgnoreCase("ROLLED-BACK-BATCH")).isEmpty();
    }

    @Test
    void analyticsAndDifficultyExecuteWithBoundedQueriesAvoidingNPlusOneAcrossTenStudents() {
        Role facultyRole = roleRepository.findByName(RoleName.FACULTY).orElseThrow();
        Role studentRole = roleRepository.findByName(RoleName.STUDENT).orElseThrow();

        AppUser facUser = createUser("fac.perf@exam.local", facultyRole);
        Faculty faculty = new Faculty();
        faculty.setUser(facUser);
        faculty.setEmployeeCode("FAC-PERF-1");
        faculty.setDepartment("CSE");
        facultyRepository.save(faculty);

        Batch batch = new Batch();
        batch.setCode("PERF-2026");
        batch.setName("Perf Batch");
        batch.setDepartment("CSE");
        batch.setAcademicYear("2025-2026");
        batch.setActive(true);
        batch = batchRepository.save(batch);

        QuestionResponse q = questionService.createQuestion(facUser.getId(), new QuestionRequest(
                "Perf Q1", "Which complexity is constant?", QuestionType.MCQ,
                "DSA", "Complexity", DifficultyLevel.EASY, new BigDecimal("10.00"), BigDecimal.ZERO,
                null, List.of(new OptionRequest("O(1)", true, 1), new OptionRequest("O(n)", false, 2)),
                Set.of("dsa")
        ));
        Long rightOptId = q.options().get(0).id();

        List<TestQuestionRequest> perfQuestions = new java.util.ArrayList<>();
        perfQuestions.add(new TestQuestionRequest(q.id(), new BigDecimal("10.00"), BigDecimal.ZERO, 1));
        for (int i = 2; i <= 10; i++) {
            Long extraId = questionService.createQuestion(facUser.getId(), new QuestionRequest(
                    "Perf Extra Q" + i, "Complexity check " + i, QuestionType.TRUE_FALSE,
                    "DSA", "Complexity", DifficultyLevel.EASY, new BigDecimal("1.00"), BigDecimal.ZERO,
                    null, List.of(new OptionRequest("True", true, 1), new OptionRequest("False", false, 2)),
                    Set.of("dsa")
            )).id();
            perfQuestions.add(new TestQuestionRequest(extraId, new BigDecimal("1.00"), BigDecimal.ZERO, i));
        }

        Instant now = Instant.now();
        TestDetailResponse testDto = testService.createTest(facUser.getId(), new CreateTestRequest(
                "Query Efficiency Exam", "10 student batch query test", "DSA", null, 30,
                now.minus(5, ChronoUnit.MINUTES), now.plus(2, ChronoUnit.HOURS),
                new BigDecimal("19.00"), new BigDecimal("8.00"), false, false, false,
                List.of(new TestSectionRequest("S1", null, 1, new BigDecimal("19.00"), perfQuestions))
        ));
        Long testId = testDto.id();
        testService.publishTest(testId);
        assignmentService.assignTest(testId, facUser.getId(), new AssignTestRequest(List.of(batch.getId()), null));

        com.janus.exam.test.entity.Test testEntity = testRepository.findById(testId).orElseThrow();
        TestQuestion tq = testQuestionRepository.findByTestIdWithQuestion(testId).get(0);

        for (int i = 1; i <= 10; i++) {
            AppUser u = createUser("stu" + i + ".perf@exam.local", studentRole);
            Student s = new Student();
            s.setUser(u);
            s.setRollNumber("PERF-" + i);
            s.setBatch(batch);
            s.setSemester(6);
            s = studentRepository.save(s);

            Attempt attempt = new Attempt();
            attempt.setTest(testEntity);
            attempt.setStudent(s);
            attempt.setStartedAt(now.minus(10, ChronoUnit.MINUTES));
            attempt.setExpiresAt(now.plus(20, ChronoUnit.MINUTES));
            attempt.setSubmittedAt(now.minus(1, ChronoUnit.MINUTES));
            attempt.setStatus(AttemptStatus.SUBMITTED);
            attempt = attemptRepository.save(attempt);

            AttemptAnswer ans = new AttemptAnswer();
            ans.setAttempt(attempt);
            ans.setTestQuestion(tq);
            ans.setSelectedOptionIds(String.valueOf(rightOptId));
            answerRepository.save(ans);
        }

        UserPrincipal facultyPrincipal = new UserPrincipal(facUser);
        var bulkResult = evaluationService.evaluateTestAttemptsInBulk(testId, facultyPrincipal);
        assertThat(bulkResult.evaluatedCount()).isEqualTo(10);
        assertThat(resultRepository.findCompletedByTestIdOrderByScoreDesc(testId, EvaluationStatus.COMPLETED)).hasSize(10);

        // Unique attempt_id constraint prevents duplicate result records for the same attempt
        Result firstResult = resultRepository.findByTestId(testId).get(0);
        Result duplicate = new Result();
        duplicate.setAttempt(firstResult.getAttempt());
        duplicate.setTest(testEntity);
        duplicate.setStudent(firstResult.getStudent());
        duplicate.setTotalQuestions(1);
        duplicate.setObtainedMarks(BigDecimal.TEN);
        duplicate.setTotalMarks(BigDecimal.TEN);
        duplicate.setPercentage(new BigDecimal("100.00"));
        duplicate.setPassed(true);
        duplicate.setEvaluationStatus(EvaluationStatus.COMPLETED);
        assertThatThrownBy(() -> resultRepository.saveAndFlush(duplicate))
                .isInstanceOf(DataIntegrityViolationException.class);

        // Verify constant O(1) query count (no N+1) for analytics across 10 students
        Statistics stats = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        stats.clear();

        ResultReport report = analyticsService.getTestAnalytics(testId, facultyPrincipal);
        long analyticsQueries = stats.getPrepareStatementCount();
        assertThat(report.getTotalEvaluatedStudents()).isEqualTo(10);
        assertThat(analyticsQueries).isLessThanOrEqualTo(6L);

        // Verify pagination on 10 toppers (page size 4 -> 3 pages)
        var page1 = analyticsService.getToppers(testId, PageRequest.of(1, 4), facultyPrincipal);
        assertThat(page1.items()).hasSize(4);
        assertThat(page1.totalPages()).isEqualTo(3);

        stats.clear();
        var diffList = analyticsService.getQuestionDifficultyAnalytics(testId, facultyPrincipal);
        assertThat(diffList).hasSize(10);
        assertThat(stats.getPrepareStatementCount()).isLessThanOrEqualTo(4L);
    }

    private AppUser createUser(String email, Role role) {
        return userRepository.save(createUnsavedUser(email, role));
    }

    private AppUser createUnsavedUser(String email, Role role) {
        AppUser u = new AppUser();
        u.setEmail(email);
        u.setPasswordHash(passwordEncoder.encode("Pass1234!"));
        u.setFullName("Test User");
        u.setRole(role);
        u.setEnabled(true);
        u.setEmailVerified(true);
        return u;
    }
}
