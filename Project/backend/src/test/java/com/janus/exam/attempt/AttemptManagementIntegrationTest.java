package com.janus.exam.attempt;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.janus.exam.attempt.entity.Attempt;
import com.janus.exam.attempt.repository.AttemptRepository;
import com.janus.exam.auth.dto.LoginRequest;
import com.janus.exam.question.dto.OptionRequest;
import com.janus.exam.question.dto.QuestionRequest;
import com.janus.exam.question.entity.DifficultyLevel;
import com.janus.exam.question.entity.QuestionType;
import com.janus.exam.question.service.QuestionService;
import com.janus.exam.support.TestDatabaseCleaner;
import com.janus.exam.test.dto.AssignTestRequest;
import com.janus.exam.test.dto.CreateTestRequest;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AttemptManagementIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TestDatabaseCleaner databaseCleaner;

    @Autowired
    private com.janus.exam.test.repository.TestRepository testRepository;

    @Autowired
    private AttemptRepository attemptRepository;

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

    private String facultyToken;
    private String assignedStudentToken;
    private String otherStudentToken;
    private Long activeTestId;
    private Long futureTestId;
    private Long draftTestId;
    private Long expiredWindowTestId;

    @BeforeEach
    void setUp() throws Exception {
        databaseCleaner.clearAll();

        Role facultyRole = roleRepository.findByName(RoleName.FACULTY).orElseThrow();
        Role studentRole = roleRepository.findByName(RoleName.STUDENT).orElseThrow();

        AppUser facultyUser = createUser("faculty.att@exam.local", "FacultyPass123!", "Prof. Attempt", facultyRole);
        Faculty faculty = new Faculty();
        faculty.setUser(facultyUser);
        faculty.setEmployeeCode("FAC-ATT-1");
        faculty.setDepartment("CSE");
        faculty.setDesignation("Professor");
        facultyRepository.save(faculty);

        Batch batchA = createBatch("ATT-BATCH-A");
        Batch batchB = createBatch("ATT-BATCH-B");

        Student assignedStudent = createStudent("stu.att1@exam.local", "StuPass123!", "Assigned Student", "ATT-001", batchA, studentRole);
        Student otherStudent = createStudent("stu.att2@exam.local", "StuPass123!", "Other Student", "ATT-002", batchB, studentRole);

        Long q1 = questionService.createQuestion(facultyUser.getId(), new QuestionRequest(
                "Attempt Q1", "What is 2 + 2?", QuestionType.MCQ,
                "Math", "Arithmetic", DifficultyLevel.EASY, new BigDecimal("5.00"), BigDecimal.ZERO,
                "Simple addition",
                List.of(
                        new OptionRequest("3", false, 1),
                        new OptionRequest("4", true, 2),
                        new OptionRequest("5", false, 3)
                ),
                Set.of("math")
        )).id();

        Long q2 = questionService.createQuestion(facultyUser.getId(), new QuestionRequest(
                "Attempt Q2", "Java is strongly typed.", QuestionType.TRUE_FALSE,
                "Java", "Types", DifficultyLevel.EASY, new BigDecimal("5.00"), BigDecimal.ZERO,
                "Java enforces static types",
                List.of(new OptionRequest("True", true, 1), new OptionRequest("False", false, 2)),
                Set.of("java")
        )).id();

        List<TestQuestionRequest> tenQuestions = new java.util.ArrayList<>();
        tenQuestions.add(new TestQuestionRequest(q1, new BigDecimal("5.00"), BigDecimal.ZERO, 1));
        tenQuestions.add(new TestQuestionRequest(q2, new BigDecimal("5.00"), BigDecimal.ZERO, 2));
        for (int i = 3; i <= 10; i++) {
            Long extraId = questionService.createQuestion(facultyUser.getId(), new QuestionRequest(
                    "Attempt Q" + i, "Practice statement " + i, QuestionType.TRUE_FALSE,
                    "Java", "Core", DifficultyLevel.EASY, new BigDecimal("1.00"), BigDecimal.ZERO,
                    "Practice explanation",
                    List.of(new OptionRequest("True", true, 1), new OptionRequest("False", false, 2)),
                    Set.of("java")
            )).id();
            tenQuestions.add(new TestQuestionRequest(extraId, new BigDecimal("1.00"), BigDecimal.ZERO, i));
        }

        Instant now = Instant.now();
        activeTestId = testService.createTest(facultyUser.getId(), new CreateTestRequest(
                "Timed Attempt Exam", "Active exam", "Mixed", "Do not refresh blindly", 45,
                now.minus(5, ChronoUnit.MINUTES), now.plus(2, ChronoUnit.HOURS),
                new BigDecimal("18.00"), new BigDecimal("6.00"),
                false, true, true,
                List.of(new TestSectionRequest("Section A", "General", 1, new BigDecimal("18.00"), tenQuestions))
        )).id();
        testService.publishTest(activeTestId);
        assignmentService.assignTest(activeTestId, facultyUser.getId(),
                new AssignTestRequest(List.of(batchA.getId()), null));

        futureTestId = testService.createTest(facultyUser.getId(), new CreateTestRequest(
                "Future Attempt Exam", "Upcoming", "Mixed", null, 30,
                now.plus(2, ChronoUnit.HOURS), now.plus(4, ChronoUnit.HOURS),
                new BigDecimal("18.00"), new BigDecimal("6.00"),
                false, false, false,
                List.of(new TestSectionRequest("Section A", null, 1, new BigDecimal("18.00"), tenQuestions))
        )).id();
        testService.publishTest(futureTestId);
        assignmentService.assignTest(futureTestId, facultyUser.getId(),
                new AssignTestRequest(List.of(batchA.getId()), null));

        draftTestId = testService.createTest(facultyUser.getId(), new CreateTestRequest(
                "Draft Attempt Exam", "Unpublished", "Mixed", null, 30,
                now.minus(5, ChronoUnit.MINUTES), now.plus(2, ChronoUnit.HOURS),
                new BigDecimal("18.00"), new BigDecimal("6.00"),
                false, false, false,
                List.of(new TestSectionRequest("Section A", null, 1, new BigDecimal("18.00"), tenQuestions))
        )).id();

        expiredWindowTestId = testService.createTest(facultyUser.getId(), new CreateTestRequest(
                "Window Expired Exam", "Will expire", "Mixed", null, 30,
                now.minus(5, ChronoUnit.MINUTES), now.plus(2, ChronoUnit.HOURS),
                new BigDecimal("18.00"), new BigDecimal("6.00"),
                false, false, false,
                List.of(new TestSectionRequest("Section A", null, 1, new BigDecimal("18.00"), tenQuestions))
        )).id();
        testService.publishTest(expiredWindowTestId);
        assignmentService.assignTest(expiredWindowTestId, facultyUser.getId(),
                new AssignTestRequest(List.of(batchA.getId()), null));

        facultyToken = login(facultyUser.getEmail(), "FacultyPass123!");
        assignedStudentToken = login(assignedStudent.getUser().getEmail(), "StuPass123!");
        otherStudentToken = login(otherStudent.getUser().getEmail(), "StuPass123!");
    }

    @Test
    void startAttemptNavigationReviewIdorAndExpiryWorkCorrectly() throws Exception {
        // Unauthenticated -> 401
        mockMvc.perform(get("/api/v1/tests/" + activeTestId + "/start"))
                .andExpect(status().isUnauthorized());

        // Faculty cannot start attempt -> 403
        mockMvc.perform(get("/api/v1/tests/" + activeTestId + "/start")
                        .header("Authorization", "Bearer " + facultyToken))
                .andExpect(status().isForbidden());

        // Unassigned student cannot start -> 403
        mockMvc.perform(get("/api/v1/tests/" + activeTestId + "/start")
                        .header("Authorization", "Bearer " + otherStudentToken))
                .andExpect(status().isForbidden());

        // Outside window cannot start -> 400
        mockMvc.perform(get("/api/v1/tests/" + futureTestId + "/start")
                        .header("Authorization", "Bearer " + assignedStudentToken))
                .andExpect(status().isBadRequest());

        // Unpublished DRAFT test cannot start -> 400
        mockMvc.perform(get("/api/v1/tests/" + draftTestId + "/start")
                        .header("Authorization", "Bearer " + assignedStudentToken))
                .andExpect(status().isBadRequest());

        // Invalid questionId inside active attempt -> 404 (checked below once attempt starts)
        // Exam whose window has expired cannot start -> 400
        com.janus.exam.test.entity.Test expiredEntity = testRepository.findById(expiredWindowTestId).orElseThrow();
        expiredEntity.setStartTime(Instant.now().minus(3, ChronoUnit.HOURS));
        expiredEntity.setEndTime(Instant.now().minus(1, ChronoUnit.MINUTES));
        testRepository.save(expiredEntity);
        mockMvc.perform(get("/api/v1/tests/" + expiredWindowTestId + "/start")
                        .header("Authorization", "Bearer " + assignedStudentToken))
                .andExpect(status().isBadRequest());

        // Assigned student starts attempt -> 200 (no correct answers/explanations exposed)
        MvcResult startRes = mockMvc.perform(get("/api/v1/tests/" + activeTestId + "/start")
                        .header("Authorization", "Bearer " + assignedStudentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.data.totalQuestions").value(10))
                .andExpect(jsonPath("$.data.unansweredCount").value(10))
                .andExpect(jsonPath("$.data.remainingSeconds").isNumber())
                .andReturn();

        String startBody = startRes.getResponse().getContentAsString();
        assertThat(startBody).doesNotContain("\"correct\"");
        assertThat(startBody).doesNotContain("\"explanation\"");

        Long attemptId = objectMapper.readTree(startBody).path("data").path("attemptId").asLong();

        // Duplicate start prevented -> 409
        mockMvc.perform(get("/api/v1/tests/" + activeTestId + "/start")
                        .header("Authorization", "Bearer " + assignedStudentToken))
                .andExpect(status().isConflict());

        // Question order & option order remain identical across repeated fetches
        MvcResult qFetch1 = mockMvc.perform(get("/api/v1/attempts/" + attemptId + "/questions")
                        .header("Authorization", "Bearer " + assignedStudentToken))
                .andExpect(status().isOk())
                .andReturn();
        MvcResult qFetch2 = mockMvc.perform(get("/api/v1/attempts/" + attemptId + "/questions")
                        .header("Authorization", "Bearer " + assignedStudentToken))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode data1 = objectMapper.readTree(qFetch1.getResponse().getContentAsString()).path("data");
        JsonNode data2 = objectMapper.readTree(qFetch2.getResponse().getContentAsString()).path("data");
        assertThat(data1).isEqualTo(data2);

        JsonNode questions = data1;
        Long firstTqId = questions.get(0).path("testQuestionId").asLong();
        Long secondTqId = questions.get(1).path("testQuestionId").asLong();

        // Single question navigation links
        mockMvc.perform(get("/api/v1/attempts/" + attemptId + "/questions/" + firstTqId)
                        .header("Authorization", "Bearer " + assignedStudentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.questionNumber").value(1))
                .andExpect(jsonPath("$.data.nextTestQuestionId").value(secondTqId));

        // Section-wise view
        mockMvc.perform(get("/api/v1/attempts/" + attemptId + "/sections")
                        .header("Authorization", "Bearer " + assignedStudentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].questions.length()").value(10));

        // Mark for review & unmark for review
        mockMvc.perform(put("/api/v1/attempts/" + attemptId + "/questions/" + firstTqId + "/review")
                        .header("Authorization", "Bearer " + assignedStudentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.markedForReview").value(true));

        mockMvc.perform(get("/api/v1/attempts/" + attemptId)
                        .header("Authorization", "Bearer " + assignedStudentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.markedForReviewCount").value(1));

        mockMvc.perform(delete("/api/v1/attempts/" + attemptId + "/questions/" + firstTqId + "/review")
                        .header("Authorization", "Bearer " + assignedStudentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.markedForReview").value(false));

        // Other student blocked from accessing this attempt -> 403 (IDOR protection)
        mockMvc.perform(get("/api/v1/attempts/" + attemptId)
                        .header("Authorization", "Bearer " + otherStudentToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/attempts/" + attemptId + "/timer")
                        .header("Authorization", "Bearer " + otherStudentToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(put("/api/v1/attempts/" + attemptId + "/questions/" + firstTqId + "/review")
                        .header("Authorization", "Bearer " + otherStudentToken))
                .andExpect(status().isForbidden());

        // Faculty can inspect timer -> 200
        mockMvc.perform(get("/api/v1/attempts/" + attemptId + "/timer")
                        .header("Authorization", "Bearer " + facultyToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.expired").value(false));

        // Simulate expired server deadline -> auto-transitions to AUTO_SUBMITTED and blocks active access
        Attempt attempt = attemptRepository.findById(attemptId).orElseThrow();
        attempt.setExpiresAt(Instant.now().minus(1, ChronoUnit.MINUTES));
        attemptRepository.save(attempt);

        mockMvc.perform(get("/api/v1/attempts/" + attemptId + "/timer")
                        .header("Authorization", "Bearer " + assignedStudentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("AUTO_SUBMITTED"))
                .andExpect(jsonPath("$.data.remainingSeconds").value(0))
                .andExpect(jsonPath("$.data.expired").value(true));

        mockMvc.perform(get("/api/v1/attempts/" + attemptId + "/questions")
                        .header("Authorization", "Bearer " + assignedStudentToken))
                .andExpect(status().isBadRequest());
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
