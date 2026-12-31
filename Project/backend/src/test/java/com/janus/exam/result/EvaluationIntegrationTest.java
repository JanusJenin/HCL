package com.janus.exam.result;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.janus.exam.attempt.dto.AnswerSubmissionItem;
import com.janus.exam.attempt.dto.SaveAnswersRequest;
import com.janus.exam.attempt.entity.Attempt;
import com.janus.exam.attempt.entity.AttemptStatus;
import com.janus.exam.attempt.repository.AttemptRepository;
import com.janus.exam.attempt.scheduler.AttemptAutoSubmitScheduler;
import com.janus.exam.auth.dto.LoginRequest;
import com.janus.exam.question.dto.OptionRequest;
import com.janus.exam.question.dto.QuestionRequest;
import com.janus.exam.question.dto.QuestionResponse;
import com.janus.exam.question.entity.DifficultyLevel;
import com.janus.exam.question.entity.QuestionType;
import com.janus.exam.question.service.QuestionService;
import com.janus.exam.result.entity.Result;
import com.janus.exam.result.repository.ResultRepository;
import com.janus.exam.result.service.EvaluationService;
import com.janus.exam.security.UserPrincipal;
import com.janus.exam.support.TestDatabaseCleaner;
import com.janus.exam.test.dto.AssignTestRequest;
import com.janus.exam.test.dto.CreateTestRequest;
import com.janus.exam.test.dto.TestDetailResponse;
import com.janus.exam.test.dto.TestQuestionRequest;
import com.janus.exam.test.dto.TestSectionRequest;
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
import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class EvaluationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TestDatabaseCleaner databaseCleaner;

    @Autowired
    private AttemptRepository attemptRepository;

    @Autowired
    private ResultRepository resultRepository;

    @Autowired
    private AttemptAutoSubmitScheduler autoSubmitScheduler;

    @Autowired
    private EvaluationService evaluationService;

    @Autowired
    private AppUserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private FacultyRepository facultyRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private BatchRepository batchRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private QuestionService questionService;

    @Autowired
    private TestService testService;

    @Autowired
    private TestAssignmentService assignmentService;

    private AppUser ownerFacultyUser;
    private String adminToken;
    private String ownerFacultyToken;
    private String otherFacultyToken;
    private String stu1Token;
    private String stu2Token;
    private String stu3Token;

    private Long negTestId;
    private Long stdTestId;
    private Long negMcqTqId;
    private Long negMultiTqId;
    private Long negTfTqId;
    private Long negUnansweredTqId;

    private Long mcqRightId;
    private Long mcqWrongId;
    private Long multiRight1Id;
    private Long multiRight2Id;
    private Long multiWrongId;
    private Long tfTrueId;
    private Long tfFalseId;

    private Long stdMcqTqId;
    private Long stdMultiTqId;

    @BeforeEach
    void setUp() throws Exception {
        databaseCleaner.clearAll();

        Role adminRole = roleRepository.findByName(RoleName.ADMIN).orElseThrow();
        Role facultyRole = roleRepository.findByName(RoleName.FACULTY).orElseThrow();
        Role studentRole = roleRepository.findByName(RoleName.STUDENT).orElseThrow();

        AppUser admin = createUser("admin.ev@exam.local", "AdminPass123!", "Eval Admin", adminRole);
        ownerFacultyUser = createUser("faculty1.ev@exam.local", "FacultyPass123!", "Owner Prof", facultyRole);
        AppUser otherFacultyUser = createUser("faculty2.ev@exam.local", "FacultyPass123!", "Other Prof", facultyRole);

        saveFaculty(ownerFacultyUser, "FAC-EV-1");
        saveFaculty(otherFacultyUser, "FAC-EV-2");

        Batch batch = new Batch();
        batch.setCode("EVAL-2026");
        batch.setName("Eval Batch");
        batch.setDepartment("CSE");
        batch.setAcademicYear("2025-2026");
        batch.setActive(true);
        batch = batchRepository.save(batch);

        Student stu1 = createStudent("stu1.ev@exam.local", "StuPass123!", "Stu One", "EV-001", batch, studentRole);
        Student stu2 = createStudent("stu2.ev@exam.local", "StuPass123!", "Stu Two", "EV-002", batch, studentRole);
        Student stu3 = createStudent("stu3.ev@exam.local", "StuPass123!", "Stu Three", "EV-003", batch, studentRole);

        QuestionResponse mcq = questionService.createQuestion(ownerFacultyUser.getId(), new QuestionRequest(
                "Eval MCQ", "Select 21", QuestionType.MCQ,
                "Java", "LTS", DifficultyLevel.EASY, new BigDecimal("2.50"), new BigDecimal("0.75"),
                "Java 21 is LTS",
                List.of(new OptionRequest("Java 19", false, 1), new OptionRequest("Java 21", true, 2)),
                Set.of("java")
        ));
        mcqWrongId = mcq.options().get(0).id();
        mcqRightId = mcq.options().get(1).id();

        QuestionResponse multi = questionService.createQuestion(ownerFacultyUser.getId(), new QuestionRequest(
                "Eval Multi", "Select HTTP verbs", QuestionType.MULTI_SELECT,
                "Web", "HTTP", DifficultyLevel.MEDIUM, new BigDecimal("4.00"), new BigDecimal("1.00"),
                "GET and POST are HTTP verbs",
                List.of(
                        new OptionRequest("GET", true, 1),
                        new OptionRequest("POST", true, 2),
                        new OptionRequest("FETCHALL", false, 3)
                ),
                Set.of("web")
        ));
        multiRight1Id = multi.options().get(0).id();
        multiRight2Id = multi.options().get(1).id();
        multiWrongId = multi.options().get(2).id();

        QuestionResponse tf = questionService.createQuestion(ownerFacultyUser.getId(), new QuestionRequest(
                "Eval TF", "Spring Boot uses embedded Tomcat by default.", QuestionType.TRUE_FALSE,
                "Spring", "Boot", DifficultyLevel.EASY, new BigDecimal("2.00"), new BigDecimal("0.50"),
                "Embedded Tomcat is default",
                List.of(new OptionRequest("True", true, 1), new OptionRequest("False", false, 2)),
                Set.of("spring")
        ));
        tfTrueId = tf.options().get(0).id();
        tfFalseId = tf.options().get(1).id();

        QuestionResponse extra = questionService.createQuestion(ownerFacultyUser.getId(), new QuestionRequest(
                "Eval Unanswered", "Select 10", QuestionType.MCQ,
                "Math", "Basics", DifficultyLevel.EASY, new BigDecimal("1.50"), BigDecimal.ZERO,
                null,
                List.of(new OptionRequest("10", true, 1), new OptionRequest("20", false, 2)),
                Set.of("math")
        ));

        List<TestQuestionRequest> negItems = new java.util.ArrayList<>();
        negItems.add(new TestQuestionRequest(mcq.id(), new BigDecimal("2.50"), new BigDecimal("0.75"), 1));
        negItems.add(new TestQuestionRequest(multi.id(), new BigDecimal("4.00"), new BigDecimal("1.00"), 2));
        negItems.add(new TestQuestionRequest(tf.id(), new BigDecimal("2.00"), new BigDecimal("0.50"), 3));
        negItems.add(new TestQuestionRequest(extra.id(), new BigDecimal("0.90"), new BigDecimal("0.25"), 4));
        List<TestQuestionRequest> stdItems = new java.util.ArrayList<>();
        stdItems.add(new TestQuestionRequest(mcq.id(), new BigDecimal("2.50"), BigDecimal.ZERO, 1));
        stdItems.add(new TestQuestionRequest(multi.id(), new BigDecimal("4.00"), BigDecimal.ZERO, 2));
        for (int i = 5; i <= 10; i++) {
            Long padId = questionService.createQuestion(ownerFacultyUser.getId(), new QuestionRequest(
                    "Eval Pad Q" + i, "Statement " + i, QuestionType.TRUE_FALSE,
                    "Math", "Basics", DifficultyLevel.EASY, new BigDecimal("0.10"), BigDecimal.ZERO,
                    null, List.of(new OptionRequest("True", true, 1), new OptionRequest("False", false, 2)),
                    Set.of("math")
            )).id();
            negItems.add(new TestQuestionRequest(padId, new BigDecimal("0.10"), BigDecimal.ZERO, i));
            stdItems.add(new TestQuestionRequest(padId, new BigDecimal("0.25"), BigDecimal.ZERO, i - 2));
        }
        for (int i = 11; i <= 12; i++) {
            Long padId = questionService.createQuestion(ownerFacultyUser.getId(), new QuestionRequest(
                    "Eval Std Pad Q" + i, "Statement " + i, QuestionType.TRUE_FALSE,
                    "Math", "Basics", DifficultyLevel.EASY, new BigDecimal("0.25"), BigDecimal.ZERO,
                    null, List.of(new OptionRequest("True", true, 1), new OptionRequest("False", false, 2)),
                    Set.of("math")
            )).id();
            stdItems.add(new TestQuestionRequest(padId, new BigDecimal("0.25"), BigDecimal.ZERO, i - 2));
        }

        Instant now = Instant.now();
        // Test 1: Negative marking enabled, total = 10.00 (2.50+4.00+2.00+0.90+6*0.10), passing = 4.00
        TestDetailResponse negTest = testService.createTest(ownerFacultyUser.getId(), new CreateTestRequest(
                "Negative Marking Exam", "Decimal & negative marking", "Java", null, 30,
                now.minus(5, ChronoUnit.MINUTES), now.plus(2, ChronoUnit.HOURS),
                new BigDecimal("10.00"), new BigDecimal("4.00"),
                true, false, false,
                List.of(new TestSectionRequest("Section 1", null, 1, new BigDecimal("10.00"), negItems))
        ));
        negTestId = negTest.id();
        negMcqTqId = negTest.sections().get(0).questions().get(0).id();
        negMultiTqId = negTest.sections().get(0).questions().get(1).id();
        negTfTqId = negTest.sections().get(0).questions().get(2).id();
        negUnansweredTqId = negTest.sections().get(0).questions().get(3).id();

        testService.publishTest(negTestId);
        assignmentService.assignTest(negTestId, ownerFacultyUser.getId(),
                new AssignTestRequest(List.of(batch.getId()), null));

        // Test 2: Standard scoring (negativeMarkingEnabled = false), total = 8.50 (2.50+4.00+8*0.25), passing = 4.00
        TestDetailResponse stdTest = testService.createTest(ownerFacultyUser.getId(), new CreateTestRequest(
                "Standard Scoring Exam", "No negative marking", "Java", null, 30,
                now.minus(5, ChronoUnit.MINUTES), now.plus(2, ChronoUnit.HOURS),
                new BigDecimal("8.50"), new BigDecimal("4.00"),
                false, false, false,
                List.of(new TestSectionRequest("Section 1", null, 1, new BigDecimal("8.50"), stdItems))
        ));
        stdTestId = stdTest.id();
        stdMcqTqId = stdTest.sections().get(0).questions().get(0).id();
        stdMultiTqId = stdTest.sections().get(0).questions().get(1).id();

        testService.publishTest(stdTestId);
        assignmentService.assignTest(stdTestId, ownerFacultyUser.getId(),
                new AssignTestRequest(List.of(batch.getId()), null));

        adminToken = login(admin.getEmail(), "AdminPass123!");
        ownerFacultyToken = login(ownerFacultyUser.getEmail(), "FacultyPass123!");
        otherFacultyToken = login(otherFacultyUser.getEmail(), "FacultyPass123!");
        stu1Token = login(stu1.getUser().getEmail(), "StuPass123!");
        stu2Token = login(stu2.getUser().getEmail(), "StuPass123!");
        stu3Token = login(stu3.getUser().getEmail(), "StuPass123!");
    }

    @Test
    void negativeMarkingDecimalMarksPartialMultiSelectAuthorizationAndDuplicateProtectionWork() throws Exception {
        Long attemptId = startAttempt(negTestId, stu1Token);

        // Cannot evaluate IN_PROGRESS attempt -> 400
        mockMvc.perform(post("/api/v1/attempts/" + attemptId + "/evaluate")
                        .header("Authorization", "Bearer " + ownerFacultyToken))
                .andExpect(status().isBadRequest());

        // Student answers:
        // MCQ: right (+2.50)
        // MULTI_SELECT: partial selection [multiRight1Id only] -> incorrect (-1.00)
        // TRUE_FALSE: wrong [tfFalseId] -> incorrect (-0.50)
        // Unanswered: empty [] -> 0.00
        // Expected obtained = 2.50 - 1.00 - 0.50 = 1.00 / 10.00 = 10.00% -> passed = false (passing = 4.00)
        mockMvc.perform(put("/api/v1/attempts/" + attemptId + "/answers")
                        .header("Authorization", "Bearer " + stu1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new SaveAnswersRequest(List.of(
                                new AnswerSubmissionItem(negMcqTqId, List.of(mcqRightId), false),
                                new AnswerSubmissionItem(negMultiTqId, List.of(multiRight1Id), false),
                                new AnswerSubmissionItem(negTfTqId, List.of(tfFalseId), false),
                                new AnswerSubmissionItem(negUnansweredTqId, List.of(), false)
                        )))))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/attempts/" + attemptId + "/submit")
                        .header("Authorization", "Bearer " + stu1Token))
                .andExpect(status().isOk());

        // Student cannot evaluate -> 403
        mockMvc.perform(post("/api/v1/attempts/" + attemptId + "/evaluate")
                        .header("Authorization", "Bearer " + stu1Token))
                .andExpect(status().isForbidden());

        // Another faculty member cannot evaluate owner's test -> 403
        mockMvc.perform(post("/api/v1/attempts/" + attemptId + "/evaluate")
                        .header("Authorization", "Bearer " + otherFacultyToken))
                .andExpect(status().isForbidden());

        // Owner faculty evaluates -> 200
        mockMvc.perform(post("/api/v1/attempts/" + attemptId + "/evaluate")
                        .header("Authorization", "Bearer " + ownerFacultyToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.attemptStatus").value("EVALUATED"))
                .andExpect(jsonPath("$.data.evaluationStatus").value("COMPLETED"))
                .andExpect(jsonPath("$.data.totalQuestions").value(10))
                .andExpect(jsonPath("$.data.attemptedQuestions").value(3))
                .andExpect(jsonPath("$.data.correctAnswers").value(1))
                .andExpect(jsonPath("$.data.incorrectAnswers").value(2))
                .andExpect(jsonPath("$.data.unansweredQuestions").value(7))
                .andExpect(jsonPath("$.data.obtainedMarks").value(1.0))
                .andExpect(jsonPath("$.data.percentage").value(10.0))
                .andExpect(jsonPath("$.data.passed").value(false))
                .andExpect(jsonPath("$.data.published").value(false));

        // Duplicate evaluation rejected -> 409
        mockMvc.perform(post("/api/v1/attempts/" + attemptId + "/evaluate")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isConflict());

        Attempt evaluated = attemptRepository.findById(attemptId).orElseThrow();
        assertThat(evaluated.getStatus()).isEqualTo(AttemptStatus.EVALUATED);
        Result savedResult = resultRepository.findByAttemptId(attemptId).orElseThrow();
        assertThat(savedResult.getObtainedMarks()).isEqualByComparingTo("1.00");
    }

    @Test
    void standardScoringBulkCompletableFutureAutoSubmittedAndConcurrentEvalWork() throws Exception {
        // Attempt 1 (stu1): Standard scoring — wrong MCQ (0), exact MULTI_SELECT (+4.00) -> 4.00 / 8.50 = 47.06% (PASS)
        Long att1 = startAttempt(stdTestId, stu1Token);
        mockMvc.perform(put("/api/v1/attempts/" + att1 + "/answers")
                        .header("Authorization", "Bearer " + stu1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new SaveAnswersRequest(List.of(
                                new AnswerSubmissionItem(stdMcqTqId, List.of(mcqWrongId), false),
                                new AnswerSubmissionItem(stdMultiTqId, List.of(multiRight1Id, multiRight2Id), false)
                        )))))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/attempts/" + att1 + "/submit")
                        .header("Authorization", "Bearer " + stu1Token))
                .andExpect(status().isOk());

        // Attempt 2 (stu2): Auto-submitted with both wrong (standard scoring -> 0.00 / 6.50 = 0.00%, FAIL)
        Long att2 = startAttempt(stdTestId, stu2Token);
        mockMvc.perform(put("/api/v1/attempts/" + att2 + "/answers")
                        .header("Authorization", "Bearer " + stu2Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new SaveAnswersRequest(List.of(
                                new AnswerSubmissionItem(stdMcqTqId, List.of(mcqWrongId), false),
                                new AnswerSubmissionItem(stdMultiTqId, List.of(multiRight1Id, multiWrongId), false)
                        )))))
                .andExpect(status().isOk());
        Attempt att2Entity = attemptRepository.findById(att2).orElseThrow();
        att2Entity.setExpiresAt(Instant.now().minus(1, ChronoUnit.MINUTES));
        attemptRepository.save(att2Entity);
        assertThat(autoSubmitScheduler.autoSubmitExpiredAttempts()).isEqualTo(1);

        // Other faculty blocked from bulk evaluating -> 403
        mockMvc.perform(post("/api/v1/tests/" + stdTestId + "/evaluate")
                        .header("Authorization", "Bearer " + otherFacultyToken))
                .andExpect(status().isForbidden());

        // Admin bulk evaluates both SUBMITTED and AUTO_SUBMITTED via CompletableFuture -> 200
        mockMvc.perform(post("/api/v1/tests/" + stdTestId + "/evaluate")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalQueued").value(2))
                .andExpect(jsonPath("$.data.evaluatedCount").value(2))
                .andExpect(jsonPath("$.data.failedCount").value(0));

        Result r1 = resultRepository.findByAttemptId(att1).orElseThrow();
        Result r2 = resultRepository.findByAttemptId(att2).orElseThrow();
        assertThat(r1.getObtainedMarks()).isEqualByComparingTo("4.00");
        assertThat(r1.getPercentage()).isEqualByComparingTo("47.06");
        assertThat(r1.isPassed()).isTrue();
        assertThat(r2.getObtainedMarks()).isEqualByComparingTo("0.00");
        assertThat(r2.isPassed()).isFalse();

        // Concurrent evaluation race test on stu3's negative-marking passing attempt (MCQ + MULTI_SELECT + TF = 8.50)
        Long att3 = startAttempt(negTestId, stu3Token);
        mockMvc.perform(put("/api/v1/attempts/" + att3 + "/answers")
                        .header("Authorization", "Bearer " + stu3Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new SaveAnswersRequest(List.of(
                                new AnswerSubmissionItem(negMcqTqId, List.of(mcqRightId), false),
                                new AnswerSubmissionItem(negMultiTqId, List.of(multiRight1Id, multiRight2Id), false),
                                new AnswerSubmissionItem(negTfTqId, List.of(tfTrueId), false)
                        )))))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/attempts/" + att3 + "/submit")
                        .header("Authorization", "Bearer " + stu3Token))
                .andExpect(status().isOk());

        UserPrincipal ownerPrincipal = new UserPrincipal(userRepository.findByIdWithRole(ownerFacultyUser.getId()).orElseThrow());
        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch go = new CountDownLatch(1);
        try {
            Callable<Boolean> task = () -> {
                ready.countDown();
                go.await();
                try {
                    evaluationService.evaluateAttempt(att3, ownerPrincipal);
                    return true;
                } catch (RuntimeException ex) {
                    return false;
                }
            };
            Future<Boolean> f1 = pool.submit(task);
            Future<Boolean> f2 = pool.submit(task);
            ready.await();
            go.countDown();
            boolean b1 = f1.get();
            boolean b2 = f2.get();
            assertThat(b1 ^ b2).isTrue();
        } finally {
            pool.shutdownNow();
        }

        Result r3 = resultRepository.findByAttemptId(att3).orElseThrow();
        assertThat(r3.getObtainedMarks()).isEqualByComparingTo("8.50");
        assertThat(r3.getPercentage()).isEqualByComparingTo("85.00");
        assertThat(r3.isPassed()).isTrue();
    }

    private Long startAttempt(Long targetTestId, String token) throws Exception {
        MvcResult res = mockMvc.perform(get("/api/v1/tests/" + targetTestId + "/start")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString())
                .path("data").path("attemptId").asLong();
    }

    private void saveFaculty(AppUser user, String code) {
        Faculty f = new Faculty();
        f.setUser(user);
        f.setEmployeeCode(code);
        f.setDepartment("CSE");
        facultyRepository.save(f);
    }

    private Student createStudent(String email, String rawPass, String name, String roll, Batch batch, Role role) {
        AppUser user = createUser(email, rawPass, name, role);
        Student student = new Student();
        student.setUser(user);
        student.setRollNumber(roll);
        student.setBatch(batch);
        student.setSemester(6);
        return studentRepository.save(student);
    }

    private AppUser createUser(String email, String rawPassword, String fullName, Role role) {
        AppUser user = new AppUser();
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(rawPassword));
        user.setFullName(fullName);
        user.setRole(role);
        user.setEnabled(true);
        user.setEmailVerified(true);
        return userRepository.save(user);
    }

    private String login(String email, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest(email, password))))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
        return root.path("data").path("accessToken").asText();
    }
}
