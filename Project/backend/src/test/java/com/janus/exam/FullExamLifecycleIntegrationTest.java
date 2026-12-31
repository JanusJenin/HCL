package com.janus.exam;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.janus.exam.attempt.dto.AnswerSubmissionItem;
import com.janus.exam.attempt.dto.SaveAnswersRequest;
import com.janus.exam.attempt.repository.AttemptAnswerRepository;
import com.janus.exam.auth.dto.LoginRequest;
import com.janus.exam.question.dto.OptionRequest;
import com.janus.exam.question.dto.QuestionRequest;
import com.janus.exam.question.entity.DifficultyLevel;
import com.janus.exam.question.entity.QuestionType;
import com.janus.exam.support.TestDatabaseCleaner;
import com.janus.exam.support.TestMailCapture;
import com.janus.exam.test.dto.AssignTestRequest;
import com.janus.exam.test.dto.CreateTestRequest;
import com.janus.exam.test.dto.TestQuestionRequest;
import com.janus.exam.test.dto.TestSectionRequest;
import com.janus.exam.user.dto.BatchRequest;
import com.janus.exam.user.dto.CreateFacultyRequest;
import com.janus.exam.user.dto.CreateStudentRequest;
import com.janus.exam.user.entity.AppUser;
import com.janus.exam.user.entity.Role;
import com.janus.exam.user.entity.RoleName;
import com.janus.exam.user.repository.AppUserRepository;
import com.janus.exam.user.repository.RoleRepository;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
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
class FullExamLifecycleIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TestDatabaseCleaner databaseCleaner;

    @Autowired
    private TestMailCapture testMailCapture;

    @Autowired
    private AppUserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AttemptAnswerRepository answerRepository;

    private String adminToken;

    @BeforeEach
    void setUp() throws Exception {
        databaseCleaner.clearAll();
        Role adminRole = roleRepository.findByName(RoleName.ADMIN).orElseThrow();
        AppUser admin = new AppUser();
        admin.setEmail("admin.e2e@exam.local");
        admin.setPasswordHash(passwordEncoder.encode("AdminPass123!"));
        admin.setFullName("E2E Admin");
        admin.setRole(adminRole);
        admin.setEnabled(true);
        admin.setEmailVerified(true);
        userRepository.save(admin);

        adminToken = login("admin.e2e@exam.local", "AdminPass123!");
    }

    @Test
    void completeTwelveStepPlatformWorkflowAndNegativeWorkflowsWork() throws Exception {
        // Step 1: Admin creates batch, faculty, and two students via REST APIs
        Long batchId = postJson("/api/v1/batches", adminToken,
                new BatchRequest("E2E-2026-A", "E2E Batch A", "CSE", "2025-2026", true), 201)
                .path("data").path("id").asLong();

        postJson("/api/v1/admin/users/faculty", adminToken,
                new CreateFacultyRequest("fac.e2e@exam.local", "FacPass123!", "Dr. Alan", null,
                        "FAC-E2E-1", "CSE", "Professor"), 201);
        String facOtp = testMailCapture.getLastOtpFor("fac.e2e@exam.local");
        postJson("/api/v1/auth/verify-email", null,
                new com.janus.exam.auth.dto.VerifyEmailRequest("fac.e2e@exam.local", facOtp), 200);

        postJson("/api/v1/admin/users/students", adminToken,
                new CreateStudentRequest("stu1.e2e@exam.local", "StuPass123!", "Ada Lovelace", null,
                        "E2E-001", batchId, 7), 201);
        postJson("/api/v1/admin/users/students", adminToken,
                new CreateStudentRequest("stu2.e2e@exam.local", "StuPass123!", "Grace Hopper", null,
                        "E2E-002", batchId, 7), 201);

        String facultyToken = login("fac.e2e@exam.local", "FacPass123!");

        // Step 2: Faculty creates MCQ, MULTI_SELECT, and TRUE_FALSE questions
        JsonNode q1 = postJson("/api/v1/questions", facultyToken, new QuestionRequest(
                "E2E MCQ", "Which protocol is stateless?", QuestionType.MCQ,
                "Networks", "HTTP", DifficultyLevel.EASY, new BigDecimal("4.00"), new BigDecimal("1.00"),
                "HTTP does not retain session state by default.",
                List.of(new OptionRequest("FTP", false, 1), new OptionRequest("HTTP", true, 2)),
                Set.of("networks")
        ), 201).path("data");
        Long q1Id = q1.path("id").asLong();
        Long q1RightOpt = q1.path("options").get(1).path("id").asLong();
        Long q1WrongOpt = q1.path("options").get(0).path("id").asLong();

        JsonNode q2 = postJson("/api/v1/questions", facultyToken, new QuestionRequest(
                "E2E Multi", "Select relational databases", QuestionType.MULTI_SELECT,
                "DBMS", "RDBMS", DifficultyLevel.MEDIUM, new BigDecimal("4.00"), new BigDecimal("1.00"),
                "MySQL and PostgreSQL are relational DBMS.",
                List.of(
                        new OptionRequest("MySQL", true, 1),
                        new OptionRequest("PostgreSQL", true, 2),
                        new OptionRequest("Redis", false, 3)
                ),
                Set.of("dbms")
        ), 201).path("data");
        Long q2Id = q2.path("id").asLong();
        Long q2Opt1 = q2.path("options").get(0).path("id").asLong();
        Long q2Opt2 = q2.path("options").get(1).path("id").asLong();

        JsonNode q3 = postJson("/api/v1/questions", facultyToken, new QuestionRequest(
                "E2E TF", "B-Trees support logarithmic range scans.", QuestionType.TRUE_FALSE,
                "DBMS", "Indexes", DifficultyLevel.HARD, new BigDecimal("2.00"), new BigDecimal("0.50"),
                "Balanced search trees keep lookup O(log n).",
                List.of(new OptionRequest("True", true, 1), new OptionRequest("False", false, 2)),
                Set.of("indexes")
        ), 201).path("data");
        Long q3Id = q3.path("id").asLong();
        Long q3RightOpt = q3.path("options").get(0).path("id").asLong();

        // Step 3 (negative workflow + valid workflow): Empty test without sections cannot be published -> 400
        Instant now = Instant.now();
        Long emptyTestId = postJson("/api/v1/tests", facultyToken, new CreateTestRequest(
                "E2E Empty Test", "No sections", "CS", null, 30,
                now.minus(2, ChronoUnit.MINUTES), now.plus(2, ChronoUnit.HOURS),
                new BigDecimal("10.00"), new BigDecimal("4.00"), false, false, false, null
        ), 201).path("data").path("id").asLong();

        mockMvc.perform(post("/api/v1/tests/" + emptyTestId + "/publish")
                        .header("Authorization", "Bearer " + facultyToken))
                .andExpect(status().isBadRequest());

        List<TestQuestionRequest> partBQuestions = new java.util.ArrayList<>();
        partBQuestions.add(new TestQuestionRequest(q2Id, new BigDecimal("4.00"), new BigDecimal("1.00"), 1));
        partBQuestions.add(new TestQuestionRequest(q3Id, new BigDecimal("2.00"), new BigDecimal("0.50"), 2));
        for (int i = 4; i <= 10; i++) {
            Long extraId = postJson("/api/v1/questions", facultyToken, new QuestionRequest(
                    "E2E Pad Q" + i, "Statement " + i, QuestionType.TRUE_FALSE,
                    "CS", "General", DifficultyLevel.EASY, new BigDecimal("1.00"), BigDecimal.ZERO,
                    null, List.of(new OptionRequest("True", true, 1), new OptionRequest("False", false, 2)),
                    Set.of("cs")
            ), 201).path("data").path("id").asLong();
            partBQuestions.add(new TestQuestionRequest(extraId, new BigDecimal("1.00"), BigDecimal.ZERO, i - 1));
        }

        // Step 3 (valid): Create multi-section test with negative marking enabled (10 questions total = 17.00 marks)
        JsonNode createdTest = postJson("/api/v1/tests", facultyToken, new CreateTestRequest(
                "Comprehensive CS Midterm", "E2E examination", "CS", "Read carefully", 60,
                now.minus(5, ChronoUnit.MINUTES), now.plus(3, ChronoUnit.HOURS),
                new BigDecimal("17.00"), new BigDecimal("7.00"), true, true, true,
                List.of(
                        new TestSectionRequest("Part A", null, 1, new BigDecimal("4.00"),
                                List.of(new TestQuestionRequest(q1Id, new BigDecimal("4.00"), new BigDecimal("1.00"), 1))),
                        new TestSectionRequest("Part B", null, 2, new BigDecimal("13.00"),
                                partBQuestions)
                )
        ), 201).path("data");
        Long testId = createdTest.path("id").asLong();
        Long tq1Id = createdTest.path("sections").get(0).path("questions").get(0).path("id").asLong();
        Long tq2Id = createdTest.path("sections").get(1).path("questions").get(0).path("id").asLong();
        Long tq3Id = createdTest.path("sections").get(1).path("questions").get(1).path("id").asLong();

        // Step 4: Publish & assign to Batch A
        mockMvc.perform(post("/api/v1/tests/" + testId + "/publish")
                        .header("Authorization", "Bearer " + facultyToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("PUBLISHED"));

        postJson("/api/v1/tests/" + testId + "/assign", facultyToken,
                new AssignTestRequest(List.of(batchId), null), 201);

        // Step 5: Students log in, list assigned exams, and start attempts
        String stu1Token = login("stu1.e2e@exam.local", "StuPass123!");
        String stu2Token = login("stu2.e2e@exam.local", "StuPass123!");

        mockMvc.perform(get("/api/v1/tests/assigned")
                        .header("Authorization", "Bearer " + stu1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].testId").value(testId));

        Long att1Id = startAttempt(stu1Token, testId);
        Long att2Id = startAttempt(stu2Token, testId);

        // Step 6 & 7: Student1 saves answers -> modifies/clears Q3 -> resumes -> submits -> gets 8.00/10.00 (PASS)
        putJson("/api/v1/attempts/" + att1Id + "/answers", stu1Token, new SaveAnswersRequest(List.of(
                new AnswerSubmissionItem(tq1Id, List.of(q1WrongOpt), true),
                new AnswerSubmissionItem(tq2Id, List.of(q2Opt1, q2Opt2), false),
                new AnswerSubmissionItem(tq3Id, List.of(q3RightOpt), false)
        )), 200);
        // Change Q1 to right answer, clear Q3 -> score should be 4.00 + 4.00 + 0.00 = 8.00
        putJson("/api/v1/attempts/" + att1Id + "/answers", stu1Token, new SaveAnswersRequest(List.of(
                new AnswerSubmissionItem(tq1Id, List.of(q1RightOpt), false),
                new AnswerSubmissionItem(tq3Id, List.of(), false)
        )), 200);

        mockMvc.perform(get("/api/v1/attempts/" + att1Id + "/resume")
                        .header("Authorization", "Bearer " + stu1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.answeredCount").value(2))
                .andExpect(jsonPath("$.data.remainingSeconds").isNumber());

        // Student2 answers Q1 wrong (-1.00), Q2 partial wrong (-1.00), Q3 right (+2.00) -> 0.00 (FAIL)
        putJson("/api/v1/attempts/" + att2Id + "/answers", stu2Token, new SaveAnswersRequest(List.of(
                new AnswerSubmissionItem(tq1Id, List.of(q1WrongOpt), false),
                new AnswerSubmissionItem(tq2Id, List.of(q2Opt1), false),
                new AnswerSubmissionItem(tq3Id, List.of(q3RightOpt), false)
        )), 200);

        // Step 8: Submit both attempts
        mockMvc.perform(post("/api/v1/attempts/" + att1Id + "/submit")
                        .header("Authorization", "Bearer " + stu1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("SUBMITTED"));
        mockMvc.perform(post("/api/v1/attempts/" + att2Id + "/submit")
                        .header("Authorization", "Bearer " + stu2Token))
                .andExpect(status().isOk());

        // Step 9: Evaluate bulk
        mockMvc.perform(post("/api/v1/tests/" + testId + "/evaluate")
                        .header("Authorization", "Bearer " + facultyToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.evaluatedCount").value(2))
                .andExpect(jsonPath("$.data.failedCount").value(0));

        // Step 10: Publish results
        mockMvc.perform(post("/api/v1/tests/" + testId + "/results/publish")
                        .header("Authorization", "Bearer " + facultyToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.publishedCount").value(2));

        // Step 11: Student1 views published result + review explanations
        MvcResult myResults = mockMvc.perform(get("/api/v1/results/my")
                        .header("Authorization", "Bearer " + stu1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items[0].obtainedMarks").value(8.00))
                .andExpect(jsonPath("$.data.items[0].passed").value(true))
                .andReturn();
        Long stu1ResultId = objectMapper.readTree(myResults.getResponse().getContentAsString())
                .path("data").path("items").get(0).path("resultId").asLong();

        mockMvc.perform(get("/api/v1/results/my/" + stu1ResultId)
                        .header("Authorization", "Bearer " + stu1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.questionReviews[0].explanation").isNotEmpty());

        // Step 12: Faculty views analytics & downloads all 4 CSV reports
        mockMvc.perform(get("/api/v1/tests/" + testId + "/analytics")
                        .header("Authorization", "Bearer " + facultyToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalEvaluatedStudents").value(2))
                .andExpect(jsonPath("$.data.passedCount").value(1))
                .andExpect(jsonPath("$.data.failedCount").value(1))
                .andExpect(jsonPath("$.data.averageMarks").value(4.00));

        for (String export : List.of("results", "toppers", "questions", "sections")) {
            MvcResult csv = mockMvc.perform(get("/api/v1/tests/" + testId + "/analytics/export/" + export)
                            .header("Authorization", "Bearer " + facultyToken))
                    .andExpect(status().isOk())
                    .andReturn();
            assertThat(csv.getResponse().getContentAsString(StandardCharsets.UTF_8)).isNotBlank();
        }
    }

    @Test
    void concurrentAnswerSavesOnSameAttemptRemainConsistentWithoutDuplicates() throws Exception {
        Long batchId = postJson("/api/v1/batches", adminToken,
                new BatchRequest("CONC-2026", "Concurrent Batch", "CSE", "2025-2026", true), 201)
                .path("data").path("id").asLong();
        postJson("/api/v1/admin/users/faculty", adminToken,
                new CreateFacultyRequest("fac.conc@exam.local", "FacPass123!", "Prof Conc", null,
                        "FAC-CONC-1", "CSE", "Prof"), 201);
        String concFacOtp = testMailCapture.getLastOtpFor("fac.conc@exam.local");
        postJson("/api/v1/auth/verify-email", null,
                new com.janus.exam.auth.dto.VerifyEmailRequest("fac.conc@exam.local", concFacOtp), 200);
        postJson("/api/v1/admin/users/students", adminToken,
                new CreateStudentRequest("stu.conc@exam.local", "StuPass123!", "Conc Student", null,
                        "CONC-01", batchId, 6), 201);

        String facToken = login("fac.conc@exam.local", "FacPass123!");
        String stuToken = login("stu.conc@exam.local", "StuPass123!");

        JsonNode q = postJson("/api/v1/questions", facToken, new QuestionRequest(
                "Concurrent Q1", "Select Yes", QuestionType.MCQ, "CS", "Concurrency",
                DifficultyLevel.EASY, new BigDecimal("5.00"), BigDecimal.ZERO, null,
                List.of(new OptionRequest("Opt 1", true, 1), new OptionRequest("Opt 2", false, 2)),
                Set.of("conc")
        ), 201).path("data");
        Long qId = q.path("id").asLong();
        Long opt1 = q.path("options").get(0).path("id").asLong();
        Long opt2 = q.path("options").get(1).path("id").asLong();

        List<TestQuestionRequest> concQuestions = new java.util.ArrayList<>();
        concQuestions.add(new TestQuestionRequest(qId, new BigDecimal("5.00"), BigDecimal.ZERO, 1));
        for (int i = 2; i <= 10; i++) {
            Long extraId = postJson("/api/v1/questions", facToken, new QuestionRequest(
                    "Concurrent Extra Q" + i, "Select Yes " + i, QuestionType.TRUE_FALSE, "CS", "Concurrency",
                    DifficultyLevel.EASY, new BigDecimal("1.00"), BigDecimal.ZERO, null,
                    List.of(new OptionRequest("True", true, 1), new OptionRequest("False", false, 2)),
                    Set.of("conc")
            ), 201).path("data").path("id").asLong();
            concQuestions.add(new TestQuestionRequest(extraId, new BigDecimal("1.00"), BigDecimal.ZERO, i));
        }

        Instant now = Instant.now();
        JsonNode created = postJson("/api/v1/tests", facToken, new CreateTestRequest(
                "Concurrent Save Exam", "Test race", "CS", null, 30,
                now.minus(5, ChronoUnit.MINUTES), now.plus(2, ChronoUnit.HOURS),
                new BigDecimal("14.00"), new BigDecimal("5.00"), false, false, false,
                List.of(new TestSectionRequest("S1", null, 1, new BigDecimal("14.00"), concQuestions))
        ), 201).path("data");
        Long testId = created.path("id").asLong();
        Long tqId = created.path("sections").get(0).path("questions").get(0).path("id").asLong();

        mockMvc.perform(post("/api/v1/tests/" + testId + "/publish").header("Authorization", "Bearer " + facToken))
                .andExpect(status().isOk());
        postJson("/api/v1/tests/" + testId + "/assign", facToken, new AssignTestRequest(List.of(batchId), null), 201);

        Long attemptId = startAttempt(stuToken, testId);

        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            List<Callable<Integer>> tasks = List.of(
                    () -> {
                        ready.countDown();
                        start.await();
                        return mockMvc.perform(put("/api/v1/attempts/" + attemptId + "/answers")
                                        .header("Authorization", "Bearer " + stuToken)
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content(objectMapper.writeValueAsString(new SaveAnswersRequest(List.of(
                                                new AnswerSubmissionItem(tqId, List.of(opt1), false))))))
                                .andReturn().getResponse().getStatus();
                    },
                    () -> {
                        ready.countDown();
                        start.await();
                        return mockMvc.perform(put("/api/v1/attempts/" + attemptId + "/answers")
                                        .header("Authorization", "Bearer " + stuToken)
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content(objectMapper.writeValueAsString(new SaveAnswersRequest(List.of(
                                                new AnswerSubmissionItem(tqId, List.of(opt2), true))))))
                                .andReturn().getResponse().getStatus();
                    }
            );
            List<Future<Integer>> futures = new ArrayList<>();
            for (Callable<Integer> t : tasks) {
                futures.add(pool.submit(t));
            }
            ready.await();
            start.countDown();

            for (Future<Integer> f : futures) {
                assertThat(f.get()).isEqualTo(200);
            }
        } finally {
            pool.shutdownNow();
        }

        assertThat(answerRepository.findByAttemptId(attemptId)).hasSize(1);
    }

    private Long startAttempt(String studentToken, Long testId) throws Exception {
        MvcResult res = mockMvc.perform(get("/api/v1/tests/" + testId + "/start")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString())
                .path("data").path("attemptId").asLong();
    }

    private JsonNode postJson(String url, String token, Object body, int expectedStatus) throws Exception {
        MvcResult res = mockMvc.perform(post(url)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().is(expectedStatus))
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString());
    }

    private void putJson(String url, String token, Object body, int expectedStatus) throws Exception {
        mockMvc.perform(put(url)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().is(expectedStatus));
    }

    private String login(String email, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest(email, password))))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString())
                .path("data").path("accessToken").asText();
    }
}
