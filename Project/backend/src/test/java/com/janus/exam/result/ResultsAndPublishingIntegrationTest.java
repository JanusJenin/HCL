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
import com.janus.exam.result.entity.EvaluationStatus;
import com.janus.exam.result.entity.Result;
import com.janus.exam.result.repository.ResultRepository;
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
class ResultsAndPublishingIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TestDatabaseCleaner databaseCleaner;

    @Autowired
    private ResultRepository resultRepository;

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

    private Batch batchA;
    private Batch batchB;
    private Student stu1;
    private Long testId;
    private Long emptyTestId;
    private Long tq1Id;
    private Long q1RightOptId;
    private Long q1WrongOptId;

    @BeforeEach
    void setUp() throws Exception {
        databaseCleaner.clearAll();

        Role adminRole = roleRepository.findByName(RoleName.ADMIN).orElseThrow();
        Role facultyRole = roleRepository.findByName(RoleName.FACULTY).orElseThrow();
        Role studentRole = roleRepository.findByName(RoleName.STUDENT).orElseThrow();

        AppUser admin = createUser("admin.res@exam.local", "AdminPass123!", "Result Admin", adminRole);
        AppUser ownerFaculty = createUser("fac1.res@exam.local", "FacPass123!", "Owner Prof", facultyRole);
        AppUser otherFaculty = createUser("fac2.res@exam.local", "FacPass123!", "Other Prof", facultyRole);
        saveFaculty(ownerFaculty, "FAC-RES-1");
        saveFaculty(otherFaculty, "FAC-RES-2");

        batchA = createBatch("RES-A-2026");
        batchB = createBatch("RES-B-2026");

        stu1 = createStudent("stu1.res@exam.local", "StuPass123!", "Student One", "RES-001", batchA, studentRole);
        Student stu2 = createStudent("stu2.res@exam.local", "StuPass123!", "Student Two", "RES-002", batchB, studentRole);

        QuestionResponse q1 = questionService.createQuestion(ownerFaculty.getId(), new QuestionRequest(
                "Result Q1", "Which is a Java 21 LTS release?", QuestionType.MCQ,
                "Java", "Versions", DifficultyLevel.EASY, new BigDecimal("10.00"), BigDecimal.ZERO,
                "Java 21 is the LTS release from 2023.",
                List.of(new OptionRequest("Java 19", false, 1), new OptionRequest("Java 21", true, 2)),
                Set.of("java")
        ));
        q1WrongOptId = q1.options().get(0).id();
        q1RightOptId = q1.options().get(1).id();

        List<TestQuestionRequest> tenQuestions = new java.util.ArrayList<>();
        tenQuestions.add(new TestQuestionRequest(q1.id(), new BigDecimal("10.00"), BigDecimal.ZERO, 1));
        for (int i = 2; i <= 10; i++) {
            Long extraId = questionService.createQuestion(ownerFaculty.getId(), new QuestionRequest(
                    "Result Extra Q" + i, "Statement " + i, QuestionType.TRUE_FALSE,
                    "Java", "Versions", DifficultyLevel.EASY, new BigDecimal("1.00"), BigDecimal.ZERO,
                    null, List.of(new OptionRequest("True", true, 1), new OptionRequest("False", false, 2)),
                    Set.of("java")
            )).id();
            tenQuestions.add(new TestQuestionRequest(extraId, new BigDecimal("1.00"), BigDecimal.ZERO, i));
        }

        Instant now = Instant.now();
        TestDetailResponse test = testService.createTest(ownerFaculty.getId(), new CreateTestRequest(
                "Result Publishing Exam", "Phase 11 test", "Java", null, 30,
                now.minus(5, ChronoUnit.MINUTES), now.plus(2, ChronoUnit.HOURS),
                new BigDecimal("19.00"), new BigDecimal("8.00"),
                false, false, false,
                List.of(new TestSectionRequest("Section 1", null, 1, new BigDecimal("19.00"), tenQuestions))
        ));
        testId = test.id();
        tq1Id = test.sections().get(0).questions().get(0).id();
        testService.publishTest(testId);
        assignmentService.assignTest(testId, ownerFaculty.getId(),
                new AssignTestRequest(List.of(batchA.getId(), batchB.getId()), null));

        emptyTestId = testService.createTest(ownerFaculty.getId(), new CreateTestRequest(
                "Empty Result Exam", "No attempts", "Java", null, 30,
                now.minus(5, ChronoUnit.MINUTES), now.plus(2, ChronoUnit.HOURS),
                new BigDecimal("19.00"), new BigDecimal("8.00"),
                false, false, false,
                List.of(new TestSectionRequest("Section 1", null, 1, new BigDecimal("19.00"), tenQuestions))
        )).id();
        testService.publishTest(emptyTestId);

        adminToken = login(admin.getEmail(), "AdminPass123!");
        ownerFacultyToken = login(ownerFaculty.getEmail(), "FacPass123!");
        otherFacultyToken = login(otherFaculty.getEmail(), "FacPass123!");
        stu1Token = login(stu1.getUser().getEmail(), "StuPass123!");
        stu2Token = login(stu2.getUser().getEmail(), "StuPass123!");
    }

    @Test
    void facultyResultFilteringPublishingAndStudentReviewWithIdorProtectionWork() throws Exception {
        // Stu1 passes (10/10), Stu2 fails (0/10)
        Long att1 = startSaveSubmit(stu1Token, q1RightOptId);
        Long att2 = startSaveSubmit(stu2Token, q1WrongOptId);

        // Cannot publish before evaluation -> 400
        mockMvc.perform(post("/api/v1/tests/" + emptyTestId + "/results/publish")
                        .header("Authorization", "Bearer " + ownerFacultyToken))
                .andExpect(status().isBadRequest());

        // Evaluate both attempts
        MvcResult eval1 = mockMvc.perform(post("/api/v1/attempts/" + att1 + "/evaluate")
                        .header("Authorization", "Bearer " + ownerFacultyToken))
                .andExpect(status().isOk())
                .andReturn();
        Long res1Id = objectMapper.readTree(eval1.getResponse().getContentAsString())
                .path("data").path("resultId").asLong();

        mockMvc.perform(post("/api/v1/attempts/" + att2 + "/evaluate")
                        .header("Authorization", "Bearer " + ownerFacultyToken))
                .andExpect(status().isOk());

        // Student cannot access staff result endpoints or publish -> 403
        mockMvc.perform(get("/api/v1/results")
                        .header("Authorization", "Bearer " + stu1Token))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/v1/tests/" + testId + "/results/publish")
                        .header("Authorization", "Bearer " + stu1Token))
                .andExpect(status().isForbidden());

        // Other faculty cannot access owner's test results, detail, or publish -> 403
        mockMvc.perform(get("/api/v1/tests/" + testId + "/results")
                        .header("Authorization", "Bearer " + otherFacultyToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/results/" + res1Id)
                        .header("Authorization", "Bearer " + otherFacultyToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/v1/tests/" + testId + "/results/publish")
                        .header("Authorization", "Bearer " + otherFacultyToken))
                .andExpect(status().isForbidden());

        // Other faculty's /results list returns 0 (scoped strictly to their own tests)
        mockMvc.perform(get("/api/v1/results")
                        .header("Authorization", "Bearer " + otherFacultyToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(0));

        // Owner faculty filters results by batch & pass status and views question-wise review with keys
        mockMvc.perform(get("/api/v1/tests/" + testId + "/results")
                        .header("Authorization", "Bearer " + ownerFacultyToken)
                        .param("batchId", String.valueOf(batchA.getId()))
                        .param("passed", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.items[0].studentRollNumber").value("RES-001"));

        mockMvc.perform(get("/api/v1/results/" + res1Id)
                        .header("Authorization", "Bearer " + ownerFacultyToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.questionReviews[0].explanation").value("Java 21 is the LTS release from 2023."))
                .andExpect(jsonPath("$.data.questionReviews[0].correctOptionIds[0]").value(q1RightOptId));

        // Before publishing: student sees 0 published results and cannot view unpublished detail -> 403
        mockMvc.perform(get("/api/v1/results/my")
                        .header("Authorization", "Bearer " + stu1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(0));
        mockMvc.perform(get("/api/v1/results/my/" + res1Id)
                        .header("Authorization", "Bearer " + stu1Token))
                .andExpect(status().isForbidden());

        // Incomplete evaluation blocks publishing -> 400
        Result r2 = resultRepository.findByAttemptId(att2).orElseThrow();
        r2.setEvaluationStatus(EvaluationStatus.PENDING);
        resultRepository.save(r2);
        mockMvc.perform(post("/api/v1/tests/" + testId + "/results/publish")
                        .header("Authorization", "Bearer " + ownerFacultyToken))
                .andExpect(status().isBadRequest());

        r2.setEvaluationStatus(EvaluationStatus.COMPLETED);
        resultRepository.save(r2);

        // Publish results -> 200 (publishes 2 results)
        mockMvc.perform(post("/api/v1/tests/" + testId + "/results/publish")
                        .header("Authorization", "Bearer " + ownerFacultyToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.publishedCount").value(2))
                .andExpect(jsonPath("$.data.publishedAt").isNotEmpty());

        // Duplicate publish rejected -> 409
        mockMvc.perform(post("/api/v1/tests/" + testId + "/results/publish")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isConflict());

        // After publishing: Stu1 sees published history and detailed answer review
        mockMvc.perform(get("/api/v1/results/my")
                        .header("Authorization", "Bearer " + stu1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.items[0].obtainedMarks").value(10.0))
                .andExpect(jsonPath("$.data.items[0].passed").value(true));

        mockMvc.perform(get("/api/v1/results/my/" + res1Id)
                        .header("Authorization", "Bearer " + stu1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.published").value(true))
                .andExpect(jsonPath("$.data.questionReviews[0].correct").value(true))
                .andExpect(jsonPath("$.data.questionReviews[0].explanation").value("Java 21 is the LTS release from 2023."));

        mockMvc.perform(get("/api/v1/results/my/attempt/" + att1)
                        .header("Authorization", "Bearer " + stu1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.resultId").value(res1Id));

        // IDOR check: Stu2 cannot view Stu1's published result -> 403
        mockMvc.perform(get("/api/v1/results/my/" + res1Id)
                        .header("Authorization", "Bearer " + stu2Token))
                .andExpect(status().isForbidden());

        // Admin can search all results filtered by studentId
        mockMvc.perform(get("/api/v1/results")
                        .header("Authorization", "Bearer " + adminToken)
                        .param("studentId", String.valueOf(stu1.getId()))
                        .param("published", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1));

        assertThat(resultRepository.findByAttemptId(att1).orElseThrow().getPublishedAt()).isNotNull();
    }

    private Long startSaveSubmit(String studentToken, Long optionId) throws Exception {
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
                                new AnswerSubmissionItem(tq1Id, List.of(optionId), false)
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
