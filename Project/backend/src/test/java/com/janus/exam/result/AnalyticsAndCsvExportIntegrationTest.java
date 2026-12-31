package com.janus.exam.result;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.janus.exam.attempt.dto.AnswerSubmissionItem;
import com.janus.exam.attempt.dto.SaveAnswersRequest;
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
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Set;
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
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AnalyticsAndCsvExportIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TestDatabaseCleaner databaseCleaner;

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

    private String adminToken;
    private String ownerFacultyToken;
    private String otherFacultyToken;
    private String stu1Token;
    private String stu2Token;
    private String stu3Token;

    private Long testId;
    private Long emptyTestId;
    private Long tq1Id;
    private Long tq2Id;
    private Long q1RightOptId;
    private Long q2RightOptId;
    private Long q2WrongOptId;

    @BeforeEach
    void setUp() throws Exception {
        databaseCleaner.clearAll();

        Role adminRole = roleRepository.findByName(RoleName.ADMIN).orElseThrow();
        Role facultyRole = roleRepository.findByName(RoleName.FACULTY).orElseThrow();
        Role studentRole = roleRepository.findByName(RoleName.STUDENT).orElseThrow();

        AppUser admin = createUser("admin.an@exam.local", "AdminPass123!", "Analytics Admin", adminRole);
        AppUser ownerFaculty = createUser("fac1.an@exam.local", "FacPass123!", "Owner Faculty", facultyRole);
        AppUser otherFaculty = createUser("fac2.an@exam.local", "FacPass123!", "Other Faculty", facultyRole);
        saveFaculty(ownerFaculty, "FAC-AN-1");
        saveFaculty(otherFaculty, "FAC-AN-2");

        Batch batchA = createBatch("AN-2026-A");

        Student stu1 = createStudent("stu1.an@exam.local", "StuPass123!", "Alice, Topper", "AN-001", batchA, studentRole);
        Student stu2 = createStudent("stu2.an@exam.local", "StuPass123!", "Bob \"Quoted\" Tied", "AN-002", batchA, studentRole);
        Student stu3 = createStudent("stu3.an@exam.local", "StuPass123!", "Charlie Fail", "AN-003", batchA, studentRole);

        QuestionResponse q1 = questionService.createQuestion(ownerFaculty.getId(), new QuestionRequest(
                "Core, Basics \"Q1\"", "Select Java 21 LTS", QuestionType.MCQ,
                "Java", "Basics", DifficultyLevel.EASY, new BigDecimal("4.00"), new BigDecimal("1.00"),
                "Secret explanation for Q1",
                List.of(new OptionRequest("Java 19", false, 1), new OptionRequest("Java 21", true, 2)),
                Set.of("java")
        ));
        q1RightOptId = q1.options().get(1).id();

        QuestionResponse q2 = questionService.createQuestion(ownerFaculty.getId(), new QuestionRequest(
                "Records Immutable?", "Are Java records shallowly immutable?", QuestionType.TRUE_FALSE,
                "Java", "Records", DifficultyLevel.MEDIUM, new BigDecimal("6.00"), new BigDecimal("1.50"),
                "Secret explanation for Q2",
                List.of(new OptionRequest("True", true, 1), new OptionRequest("False", false, 2)),
                Set.of("records")
        ));
        q2RightOptId = q2.options().get(0).id();
        q2WrongOptId = q2.options().get(1).id();

        QuestionResponse q3 = questionService.createQuestion(ownerFaculty.getId(), new QuestionRequest(
                "Unanswered MultiSelect", "Which are JVM languages?", QuestionType.MULTI_SELECT,
                "Java", "JVM", DifficultyLevel.HARD, new BigDecimal("2.00"), BigDecimal.ZERO,
                "Secret explanation for Q3",
                List.of(
                        new OptionRequest("Kotlin", true, 1),
                        new OptionRequest("Scala", true, 2),
                        new OptionRequest("COBOL", false, 3)
                ),
                Set.of("jvm")
        ));

        List<TestQuestionRequest> sectionCQuestions = new java.util.ArrayList<>();
        List<TestQuestionRequest> emptyTestQuestions = new java.util.ArrayList<>();
        emptyTestQuestions.add(new TestQuestionRequest(q1.id(), new BigDecimal("4.00"), BigDecimal.ZERO, 1));
        for (int i = 4; i <= 10; i++) {
            Long extraId = questionService.createQuestion(ownerFaculty.getId(), new QuestionRequest(
                    "Analytics Extra Q" + i, "Statement " + i, QuestionType.TRUE_FALSE,
                    "Java", "Core", DifficultyLevel.EASY, new BigDecimal("1.00"), BigDecimal.ZERO,
                    null, List.of(new OptionRequest("True", true, 1), new OptionRequest("False", false, 2)),
                    Set.of("java")
            )).id();
            sectionCQuestions.add(new TestQuestionRequest(extraId, new BigDecimal("1.00"), BigDecimal.ZERO, i - 3));
            emptyTestQuestions.add(new TestQuestionRequest(extraId, new BigDecimal("1.00"), BigDecimal.ZERO, i - 2));
        }
        for (int i = 11; i <= 12; i++) {
            Long extraId = questionService.createQuestion(ownerFaculty.getId(), new QuestionRequest(
                    "Empty Extra Q" + i, "Statement " + i, QuestionType.TRUE_FALSE,
                    "Java", "Core", DifficultyLevel.EASY, new BigDecimal("1.00"), BigDecimal.ZERO,
                    null, List.of(new OptionRequest("True", true, 1), new OptionRequest("False", false, 2)),
                    Set.of("java")
            )).id();
            emptyTestQuestions.add(new TestQuestionRequest(extraId, new BigDecimal("1.00"), BigDecimal.ZERO, i - 2));
        }

        Instant now = Instant.now();
        TestDetailResponse test = testService.createTest(ownerFaculty.getId(), new CreateTestRequest(
                "Java Analytics Exam", "Phase 12 test", "Java", null, 45,
                now.minus(5, ChronoUnit.MINUTES), now.plus(2, ChronoUnit.HOURS),
                new BigDecimal("19.00"), new BigDecimal("6.00"),
                true, false, false,
                List.of(
                        new TestSectionRequest("Section A: Core, Basics", null, 1, new BigDecimal("4.00"),
                                List.of(new TestQuestionRequest(q1.id(), new BigDecimal("4.00"), new BigDecimal("1.00"), 1))),
                        new TestSectionRequest("Section B: Advanced", null, 2, new BigDecimal("8.00"),
                                List.of(
                                        new TestQuestionRequest(q2.id(), new BigDecimal("6.00"), new BigDecimal("1.50"), 1),
                                        new TestQuestionRequest(q3.id(), new BigDecimal("2.00"), BigDecimal.ZERO, 2)
                                )),
                        new TestSectionRequest("Section C: Unanswered", null, 3, new BigDecimal("7.00"),
                                sectionCQuestions)
                )
        ));
        testId = test.id();
        tq1Id = test.sections().get(0).questions().get(0).id();
        tq2Id = test.sections().get(1).questions().get(0).id();
        testService.publishTest(testId);
        assignmentService.assignTest(testId, ownerFaculty.getId(),
                new AssignTestRequest(List.of(batchA.getId()), null));

        emptyTestId = testService.createTest(ownerFaculty.getId(), new CreateTestRequest(
                "Empty Analytics Exam", "Zero results check", "Java", null, 30,
                now.minus(5, ChronoUnit.MINUTES), now.plus(2, ChronoUnit.HOURS),
                new BigDecimal("13.00"), new BigDecimal("5.00"),
                false, false, false,
                List.of(new TestSectionRequest("Only Section", null, 1, new BigDecimal("13.00"),
                        emptyTestQuestions))
        )).id();
        testService.publishTest(emptyTestId);

        adminToken = login(admin.getEmail(), "AdminPass123!");
        ownerFacultyToken = login(ownerFaculty.getEmail(), "FacPass123!");
        otherFacultyToken = login(otherFaculty.getEmail(), "FacPass123!");
        stu1Token = login(stu1.getUser().getEmail(), "StuPass123!");
        stu2Token = login(stu2.getUser().getEmail(), "StuPass123!");
        stu3Token = login(stu3.getUser().getEmail(), "StuPass123!");
    }

    @Test
    void fullAnalyticsTopperTiesSectionsDifficultyCsvAndAuthorizationWork() throws Exception {
        // Stu1: Q1 right (+4), Q2 right (+6), Q3 blank -> 10.00 (PASS, rank 1)
        Long att1 = startSaveSubmit(stu1Token, q1RightOptId, q2RightOptId);
        // Stu2: Q1 right (+4), Q2 right (+6), Q3 blank -> 10.00 (PASS, rank 1 tied)
        Long att2 = startSaveSubmit(stu2Token, q1RightOptId, q2RightOptId);
        // Stu3: Q1 right (+4), Q2 wrong (-1.50), Q3 blank -> 2.50 (FAIL, rank 3)
        Long att3 = startSaveSubmit(stu3Token, q1RightOptId, q2WrongOptId);

        // Bulk evaluate (unpublished so far -> verify unpublished privacy for students)
        mockMvc.perform(post("/api/v1/tests/" + testId + "/evaluate")
                        .header("Authorization", "Bearer " + ownerFacultyToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.evaluatedCount").value(3));

        // 1. Unpublished result privacy: students cannot see unpublished results
        mockMvc.perform(get("/api/v1/results/my")
                        .header("Authorization", "Bearer " + stu1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(0));

        // 2. Owner faculty gets full ResultReport analytics
        mockMvc.perform(get("/api/v1/tests/" + testId + "/analytics")
                        .header("Authorization", "Bearer " + ownerFacultyToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.testId").value(testId))
                .andExpect(jsonPath("$.data.resultsPublished").value(false))
                .andExpect(jsonPath("$.data.totalEvaluatedStudents").value(3))
                .andExpect(jsonPath("$.data.passedCount").value(2))
                .andExpect(jsonPath("$.data.failedCount").value(1))
                .andExpect(jsonPath("$.data.passPercentage").value(66.67))
                .andExpect(jsonPath("$.data.averageMarks").value(7.50))
                .andExpect(jsonPath("$.data.highestMarks").value(10.00))
                .andExpect(jsonPath("$.data.lowestMarks").value(2.50))
                .andExpect(jsonPath("$.data.toppers[0].rank").value(1))
                .andExpect(jsonPath("$.data.toppers[1].rank").value(1))
                .andExpect(jsonPath("$.data.toppers[2].rank").value(3));

        // 3. Topper pagination (page 0 size 2, page 1 size 2)
        mockMvc.perform(get("/api/v1/tests/" + testId + "/analytics/toppers")
                        .header("Authorization", "Bearer " + adminToken)
                        .param("page", "0")
                        .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(3))
                .andExpect(jsonPath("$.data.totalPages").value(2))
                .andExpect(jsonPath("$.data.items.length()").value(2))
                .andExpect(jsonPath("$.data.items[0].rank").value(1))
                .andExpect(jsonPath("$.data.items[1].rank").value(1));

        mockMvc.perform(get("/api/v1/tests/" + testId + "/analytics/toppers")
                        .header("Authorization", "Bearer " + adminToken)
                        .param("page", "1")
                        .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items.length()").value(1))
                .andExpect(jsonPath("$.data.items[0].rank").value(3))
                .andExpect(jsonPath("$.data.items[0].obtainedMarks").value(2.50));

        // 4. Section-wise analytics (Section A: 4.00/4.00=100%; Section B: (6+6-1.5)/3 = 3.50/8.00 = 43.75%)
        mockMvc.perform(get("/api/v1/tests/" + testId + "/analytics/sections")
                        .header("Authorization", "Bearer " + ownerFacultyToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(3))
                .andExpect(jsonPath("$.data[0].sectionTitle").value("Section A: Core, Basics"))
                .andExpect(jsonPath("$.data[0].averageObtainedMarks").value(4.00))
                .andExpect(jsonPath("$.data[0].performancePercentage").value(100.00))
                .andExpect(jsonPath("$.data[1].sectionTitle").value("Section B: Advanced"))
                .andExpect(jsonPath("$.data[1].averageObtainedMarks").value(3.50))
                .andExpect(jsonPath("$.data[1].highestObtainedMarks").value(6.00))
                .andExpect(jsonPath("$.data[1].lowestObtainedMarks").value(-1.50))
                .andExpect(jsonPath("$.data[1].performancePercentage").value(43.75));

        // 5. Question difficulty index & division-by-zero safety
        mockMvc.perform(get("/api/v1/tests/" + testId + "/analytics/questions")
                        .header("Authorization", "Bearer " + ownerFacultyToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(10))
                .andExpect(jsonPath("$.data[0].validResponses").value(3))
                .andExpect(jsonPath("$.data[0].correctCount").value(3))
                .andExpect(jsonPath("$.data[0].difficultyIndex").value(100.00))
                .andExpect(jsonPath("$.data[0].interpretation").value("EASY"))
                .andExpect(jsonPath("$.data[1].validResponses").value(3))
                .andExpect(jsonPath("$.data[1].correctCount").value(2))
                .andExpect(jsonPath("$.data[1].difficultyIndex").value(66.67))
                .andExpect(jsonPath("$.data[1].interpretation").value("MEDIUM"))
                .andExpect(jsonPath("$.data[2].validResponses").value(0))
                .andExpect(jsonPath("$.data[2].correctCount").value(0))
                .andExpect(jsonPath("$.data[2].difficultyIndex").value(0.00))
                .andExpect(jsonPath("$.data[2].interpretation").value("NO_RESPONSES"));

        // 6. Zero-result test handling
        mockMvc.perform(get("/api/v1/tests/" + emptyTestId + "/analytics")
                        .header("Authorization", "Bearer " + ownerFacultyToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalEvaluatedStudents").value(0))
                .andExpect(jsonPath("$.data.passPercentage").value(0.00))
                .andExpect(jsonPath("$.data.averageMarks").value(0.00))
                .andExpect(jsonPath("$.data.highestMarks").value(0.00))
                .andExpect(jsonPath("$.data.lowestMarks").value(0.00))
                .andExpect(jsonPath("$.data.toppers.length()").value(0))
                .andExpect(jsonPath("$.data.sectionPerformance[0].evaluatedAttempts").value(0));

        // 7. CSV exports with proper escaping, UTF-8 Content-Type, safe headers, and zero secret leaks
        MvcResult resultsCsv = mockMvc.perform(get("/api/v1/tests/" + testId + "/analytics/export/results")
                        .header("Authorization", "Bearer " + ownerFacultyToken))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", containsString("text/csv")))
                .andExpect(header().string("Content-Type", containsString("UTF-8")))
                .andExpect(header().string("Content-Disposition", containsString("attachment; filename=")))
                .andReturn();
        String resultsText = resultsCsv.getResponse().getContentAsString(StandardCharsets.UTF_8);
        assertThat(resultsText).contains("\"Alice, Topper\"");
        assertThat(resultsText).contains("\"Bob \"\"Quoted\"\" Tied\"");
        assertThat(resultsText).doesNotContain("stu1.an@exam.local");
        assertThat(resultsText).doesNotContain("Secret explanation");

        MvcResult toppersCsv = mockMvc.perform(get("/api/v1/tests/" + testId + "/analytics/export/toppers")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString("-toppers.csv")))
                .andReturn();
        assertThat(toppersCsv.getResponse().getContentAsString(StandardCharsets.UTF_8))
                .contains("Rank,Attempt ID,Student ID,Roll Number");

        MvcResult questionsCsv = mockMvc.perform(get("/api/v1/tests/" + testId + "/analytics/export/questions")
                        .header("Authorization", "Bearer " + ownerFacultyToken))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString("-questions.csv")))
                .andReturn();
        assertThat(questionsCsv.getResponse().getContentAsString(StandardCharsets.UTF_8))
                .contains("\"Core, Basics \"\"Q1\"\"\"");

        MvcResult sectionsCsv = mockMvc.perform(get("/api/v1/tests/" + testId + "/analytics/export/sections")
                        .header("Authorization", "Bearer " + ownerFacultyToken))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString("-sections.csv")))
                .andReturn();
        assertThat(sectionsCsv.getResponse().getContentAsString(StandardCharsets.UTF_8))
                .contains("\"Section A: Core, Basics\"");

        // 8. Access control: other faculty 403, student 403 even after publishing
        mockMvc.perform(get("/api/v1/tests/" + testId + "/analytics")
                        .header("Authorization", "Bearer " + otherFacultyToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/tests/" + testId + "/analytics/export/results")
                        .header("Authorization", "Bearer " + otherFacultyToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/v1/tests/" + testId + "/results/publish")
                        .header("Authorization", "Bearer " + ownerFacultyToken))
                .andExpect(status().isOk());

        for (String studentEndpoint : List.of(
                "/api/v1/tests/" + testId + "/analytics",
                "/api/v1/tests/" + testId + "/analytics/toppers",
                "/api/v1/tests/" + testId + "/analytics/sections",
                "/api/v1/tests/" + testId + "/analytics/questions",
                "/api/v1/tests/" + testId + "/analytics/export/results",
                "/api/v1/tests/" + testId + "/analytics/export/toppers",
                "/api/v1/tests/" + testId + "/analytics/export/questions",
                "/api/v1/tests/" + testId + "/analytics/export/sections"
        )) {
            mockMvc.perform(get(studentEndpoint)
                            .header("Authorization", "Bearer " + stu1Token))
                    .andExpect(status().isForbidden());
        }

        // Verify att1/att2/att3 were referenced cleanly
        assertThat(att1).isLessThan(att2);
        assertThat(att2).isLessThan(att3);
    }

    private Long startSaveSubmit(String studentToken, Long q1Opt, Long q2Opt) throws Exception {
        MvcResult start = mockMvc.perform(get("/api/v1/tests/" + testId + "/start")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andReturn();
        Long attemptId = objectMapper.readTree(start.getResponse().getContentAsString())
                .path("data").path("attemptId").asLong();

        mockMvc.perform(put("/api/v1/attempts/" + attemptId + "/answers")
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new SaveAnswersRequest(List.of(
                                new AnswerSubmissionItem(tq1Id, List.of(q1Opt), false),
                                new AnswerSubmissionItem(tq2Id, List.of(q2Opt), false)
                        )))))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/attempts/" + attemptId + "/submit")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk());
        return attemptId;
    }

    private Batch createBatch(String code) {
        Batch batch = new Batch();
        batch.setCode(code);
        batch.setName(code);
        batch.setDepartment("CSE");
        batch.setAcademicYear("2025-2026");
        batch.setActive(true);
        return batchRepository.save(batch);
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
