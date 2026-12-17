package com.janus.exam.attempt;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.janus.exam.attempt.dto.AnswerSubmissionItem;
import com.janus.exam.attempt.dto.SaveAnswersRequest;
import com.janus.exam.attempt.entity.Attempt;
import com.janus.exam.attempt.entity.AttemptStatus;
import com.janus.exam.attempt.repository.AttemptRepository;
import com.janus.exam.attempt.scheduler.AttemptAutoSubmitScheduler;
import com.janus.exam.attempt.service.AttemptService;
import com.janus.exam.auth.dto.LoginRequest;
import com.janus.exam.question.dto.OptionRequest;
import com.janus.exam.question.dto.QuestionRequest;
import com.janus.exam.question.dto.QuestionResponse;
import com.janus.exam.question.entity.DifficultyLevel;
import com.janus.exam.question.entity.QuestionType;
import com.janus.exam.question.service.QuestionService;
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
class AttemptSubmissionAndSchedulerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TestDatabaseCleaner databaseCleaner;

    @Autowired
    private AttemptRepository attemptRepository;

    @Autowired
    private AttemptService attemptService;

    @Autowired
    private AttemptAutoSubmitScheduler autoSubmitScheduler;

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

    private String stu1Token;
    private String stu2Token;
    private String stu3Token;
    private Student stu1;
    private Long testId;
    private Long tq1Id;
    private Long tq2Id;
    private Long q1Opt1Id;

    @BeforeEach
    void setUp() throws Exception {
        databaseCleaner.clearAll();

        Role facultyRole = roleRepository.findByName(RoleName.FACULTY).orElseThrow();
        Role studentRole = roleRepository.findByName(RoleName.STUDENT).orElseThrow();

        AppUser facultyUser = createUser("faculty.sub@exam.local", "FacultyPass123!", "Prof. Submit", facultyRole);
        Faculty faculty = new Faculty();
        faculty.setUser(facultyUser);
        faculty.setEmployeeCode("FAC-SUB-1");
        faculty.setDepartment("CSE");
        facultyRepository.save(faculty);

        Batch batch = new Batch();
        batch.setCode("SUB-2026");
        batch.setName("Submission Batch");
        batch.setDepartment("CSE");
        batch.setAcademicYear("2025-2026");
        batch.setActive(true);
        batch = batchRepository.save(batch);

        stu1 = createStudent("stu1.sub@exam.local", "StuPass123!", "Student 1", "SUB-001", batch, studentRole);
        Student stu2 = createStudent("stu2.sub@exam.local", "StuPass123!", "Student 2", "SUB-002", batch, studentRole);
        Student stu3 = createStudent("stu3.sub@exam.local", "StuPass123!", "Student 3", "SUB-003", batch, studentRole);

        QuestionResponse q1 = questionService.createQuestion(facultyUser.getId(), new QuestionRequest(
                "Submit MCQ", "Which protocol is stateless?", QuestionType.MCQ,
                "Web", "HTTP", DifficultyLevel.EASY, new BigDecimal("5.00"), BigDecimal.ZERO,
                "HTTP is stateless",
                List.of(new OptionRequest("HTTP", true, 1), new OptionRequest("FTP", false, 2)),
                Set.of("web")
        ));
        QuestionResponse q2 = questionService.createQuestion(facultyUser.getId(), new QuestionRequest(
                "Submit TF", "JWTs are signed.", QuestionType.TRUE_FALSE,
                "Security", "JWT", DifficultyLevel.EASY, new BigDecimal("5.00"), BigDecimal.ZERO,
                "JWS signatures protect integrity",
                List.of(new OptionRequest("True", true, 1), new OptionRequest("False", false, 2)),
                Set.of("security")
        ));
        q1Opt1Id = q1.options().get(0).id();

        List<TestQuestionRequest> tenQuestions = new java.util.ArrayList<>();
        tenQuestions.add(new TestQuestionRequest(q1.id(), new BigDecimal("5.00"), BigDecimal.ZERO, 1));
        tenQuestions.add(new TestQuestionRequest(q2.id(), new BigDecimal("5.00"), BigDecimal.ZERO, 2));
        for (int i = 3; i <= 10; i++) {
            Long extraId = questionService.createQuestion(facultyUser.getId(), new QuestionRequest(
                    "Submit Q" + i, "Statement " + i, QuestionType.TRUE_FALSE,
                    "Web", "Basics", DifficultyLevel.EASY, new BigDecimal("1.00"), BigDecimal.ZERO,
                    null,
                    List.of(new OptionRequest("True", true, 1), new OptionRequest("False", false, 2)),
                    Set.of("web")
            )).id();
            tenQuestions.add(new TestQuestionRequest(extraId, new BigDecimal("1.00"), BigDecimal.ZERO, i));
        }

        Instant now = Instant.now();
        TestDetailResponse test = testService.createTest(facultyUser.getId(), new CreateTestRequest(
                "Submission & Timer Exam", "Phase 9 test", "Web", null, 30,
                now.minus(5, ChronoUnit.MINUTES), now.plus(2, ChronoUnit.HOURS),
                new BigDecimal("18.00"), new BigDecimal("6.00"),
                false, false, false,
                List.of(new TestSectionRequest("Section 1", null, 1, new BigDecimal("18.00"), tenQuestions))
        ));
        testId = test.id();
        tq1Id = test.sections().get(0).questions().get(0).id();
        tq2Id = test.sections().get(0).questions().get(1).id();

        testService.publishTest(testId);
        assignmentService.assignTest(testId, facultyUser.getId(),
                new AssignTestRequest(List.of(batch.getId()), null));

        stu1Token = login(stu1.getUser().getEmail(), "StuPass123!");
        stu2Token = login(stu2.getUser().getEmail(), "StuPass123!");
        stu3Token = login(stu3.getUser().getEmail(), "StuPass123!");
    }

    @Test
    void manualSubmissionWithUnansweredQuestionsDuplicateAndOwnershipChecksWork() throws Exception {
        Long attemptId = startAttempt(stu1Token);

        // Save only 1 of 2 questions (leaving 1 unanswered)
        mockMvc.perform(put("/api/v1/attempts/" + attemptId + "/answers")
                        .header("Authorization", "Bearer " + stu1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new SaveAnswersRequest(List.of(
                                new AnswerSubmissionItem(tq1Id, List.of(q1Opt1Id), false)
                        )))))
                .andExpect(status().isOk());

        // Another student cannot submit this attempt -> 403
        mockMvc.perform(post("/api/v1/attempts/" + attemptId + "/submit")
                        .header("Authorization", "Bearer " + stu2Token))
                .andExpect(status().isForbidden());

        // Owning student submits manually -> 200 SUBMITTED without exposing answers
        MvcResult submitRes = mockMvc.perform(post("/api/v1/attempts/" + attemptId + "/submit")
                        .header("Authorization", "Bearer " + stu1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("SUBMITTED"))
                .andExpect(jsonPath("$.data.submittedAt").isNotEmpty())
                .andExpect(jsonPath("$.data.totalQuestions").value(10))
                .andExpect(jsonPath("$.data.answeredCount").value(1))
                .andExpect(jsonPath("$.data.unansweredCount").value(9))
                .andReturn();

        String submitBody = submitRes.getResponse().getContentAsString();
        assertThat(submitBody).doesNotContain("\"correct\"");
        assertThat(submitBody).doesNotContain("\"explanation\"");

        Attempt submittedAttempt = attemptRepository.findById(attemptId).orElseThrow();
        assertThat(submittedAttempt.getStatus()).isEqualTo(AttemptStatus.SUBMITTED);
        assertThat(submittedAttempt.getSubmittedAt()).isAfterOrEqualTo(submittedAttempt.getStartedAt());

        // Duplicate manual submission rejected -> 409
        mockMvc.perform(post("/api/v1/attempts/" + attemptId + "/submit")
                        .header("Authorization", "Bearer " + stu1Token))
                .andExpect(status().isConflict());

        // Answer modification blocked after submission -> 400
        mockMvc.perform(put("/api/v1/attempts/" + attemptId + "/answers")
                        .header("Authorization", "Bearer " + stu1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new SaveAnswersRequest(List.of(
                                new AnswerSubmissionItem(tq2Id, List.of(), true)
                        )))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void expiredAttemptsRejectSavesAndSubmitAndTransitionEvenBeforeSchedulerRuns() throws Exception {
        Long attemptId = startAttempt(stu1Token);

        // Expire the attempt on server side
        Instant expiredAt = Instant.now().minus(30, ChronoUnit.SECONDS);
        Attempt attempt = attemptRepository.findById(attemptId).orElseThrow();
        attempt.setExpiresAt(expiredAt);
        attemptRepository.save(attempt);

        // Answer save after expiry is rejected AND persists AUTO_SUBMITTED cleanly
        mockMvc.perform(put("/api/v1/attempts/" + attemptId + "/answers")
                        .header("Authorization", "Bearer " + stu1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new SaveAnswersRequest(List.of(
                                new AnswerSubmissionItem(tq1Id, List.of(q1Opt1Id), false)
                        )))))
                .andExpect(status().isBadRequest());

        Attempt afterSave = attemptRepository.findById(attemptId).orElseThrow();
        assertThat(afterSave.getStatus()).isEqualTo(AttemptStatus.AUTO_SUBMITTED);
        assertThat(afterSave.getSubmittedAt()).isNotNull();

        // Second attempt (stu2) expires and calls POST /submit directly before scheduler runs
        Long attempt2Id = startAttempt(stu2Token);
        Attempt attempt2 = attemptRepository.findById(attempt2Id).orElseThrow();
        attempt2.setExpiresAt(Instant.now().minus(10, ChronoUnit.SECONDS));
        attemptRepository.save(attempt2);

        mockMvc.perform(post("/api/v1/attempts/" + attempt2Id + "/submit")
                        .header("Authorization", "Bearer " + stu2Token))
                .andExpect(status().isBadRequest());

        Attempt afterLateSubmit = attemptRepository.findById(attempt2Id).orElseThrow();
        assertThat(afterLateSubmit.getStatus()).isEqualTo(AttemptStatus.AUTO_SUBMITTED);
        assertThat(afterLateSubmit.getSubmittedAt()).isNotNull();
    }

    @Test
    void scheduledJobAutoSubmitsOnlyExpiredInProgressAttemptsAndHandlesConcurrencySafely() throws Exception {
        Long expiredAttemptId = startAttempt(stu1Token);
        Long activeAttemptId = startAttempt(stu2Token);
        Long submittedAttemptId = startAttempt(stu3Token);

        // Submit attempt 3 manually and record its exact timestamp
        mockMvc.perform(post("/api/v1/attempts/" + submittedAttemptId + "/submit")
                        .header("Authorization", "Bearer " + stu3Token))
                .andExpect(status().isOk());
        Instant originalSubmittedAt = attemptRepository.findById(submittedAttemptId).orElseThrow().getSubmittedAt();

        // Mark attempt 1 expired, keep attempt 2 active, and also backdate attempt 3's expiresAt
        Attempt expiredAttempt = attemptRepository.findById(expiredAttemptId).orElseThrow();
        Instant expiredTime = Instant.now().minus(2, ChronoUnit.MINUTES);
        expiredAttempt.setExpiresAt(expiredTime);
        attemptRepository.save(expiredAttempt);

        Attempt submittedAttempt = attemptRepository.findById(submittedAttemptId).orElseThrow();
        submittedAttempt.setExpiresAt(Instant.now().minus(5, ChronoUnit.MINUTES));
        attemptRepository.save(submittedAttempt);

        // Run scheduler: transitions ONLY expiredAttemptId (1 attempt)
        int transitioned = autoSubmitScheduler.autoSubmitExpiredAttempts();
        assertThat(transitioned).isEqualTo(1);

        Attempt postExpired = attemptRepository.findById(expiredAttemptId).orElseThrow();
        Attempt postActive = attemptRepository.findById(activeAttemptId).orElseThrow();
        Attempt postSubmitted = attemptRepository.findById(submittedAttemptId).orElseThrow();

        assertThat(postExpired.getStatus()).isEqualTo(AttemptStatus.AUTO_SUBMITTED);
        assertThat(postExpired.getSubmittedAt()).isNotNull();
        assertThat(postActive.getStatus()).isEqualTo(AttemptStatus.IN_PROGRESS);
        assertThat(postActive.getSubmittedAt()).isNull();
        assertThat(postSubmitted.getStatus()).isEqualTo(AttemptStatus.SUBMITTED);
        assertThat(postSubmitted.getSubmittedAt()).isEqualTo(originalSubmittedAt);

        // Running scheduler again does not re-process already-submitted attempts
        assertThat(autoSubmitScheduler.autoSubmitExpiredAttempts()).isEqualTo(0);

        // Simultaneous manual submit + scheduled auto-submit on an expired attempt
        Attempt raceAttempt = attemptRepository.findById(activeAttemptId).orElseThrow();
        raceAttempt.setExpiresAt(Instant.now().minus(1, ChronoUnit.SECONDS));
        attemptRepository.save(raceAttempt);

        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        try {
            Callable<String> manualTask = () -> {
                ready.countDown();
                start.await();
                try {
                    attemptService.submitAttempt(activeAttemptId, stu1.getUser().getId());
                    return "MANUAL";
                } catch (RuntimeException ex) {
                    return "MANUAL_REJECTED";
                }
            };
            Callable<Integer> schedulerTask = () -> {
                ready.countDown();
                start.await();
                return autoSubmitScheduler.autoSubmitExpiredAttempts();
            };

            Future<String> f1 = pool.submit(manualTask);
            Future<Integer> f2 = pool.submit(schedulerTask);
            ready.await();
            start.countDown();
            f1.get();
            f2.get();
        } finally {
            pool.shutdownNow();
        }

        Attempt finalRaceState = attemptRepository.findById(activeAttemptId).orElseThrow();
        assertThat(finalRaceState.getStatus()).isEqualTo(AttemptStatus.AUTO_SUBMITTED);
        assertThat(finalRaceState.getSubmittedAt()).isNotNull();
    }

    private Long startAttempt(String token) throws Exception {
        MvcResult res = mockMvc.perform(get("/api/v1/tests/" + testId + "/start")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString())
                .path("data").path("attemptId").asLong();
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
