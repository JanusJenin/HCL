package com.janus.exam.test;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.janus.exam.attempt.entity.Attempt;
import com.janus.exam.attempt.entity.AttemptStatus;
import com.janus.exam.attempt.repository.AttemptRepository;
import com.janus.exam.auth.dto.LoginRequest;
import com.janus.exam.question.dto.OptionRequest;
import com.janus.exam.question.dto.QuestionRequest;
import com.janus.exam.question.entity.DifficultyLevel;
import com.janus.exam.question.entity.QuestionType;
import com.janus.exam.question.repository.QuestionRepository;
import com.janus.exam.question.repository.TagRepository;
import com.janus.exam.question.service.QuestionService;
import com.janus.exam.support.TestDatabaseCleaner;
import com.janus.exam.test.dto.AssignTestRequest;
import com.janus.exam.test.dto.CreateTestRequest;
import com.janus.exam.test.dto.TestQuestionRequest;
import com.janus.exam.test.dto.TestSectionRequest;
import com.janus.exam.test.entity.TestStatus;
import com.janus.exam.test.repository.TestAssignmentRepository;
import com.janus.exam.test.repository.TestRepository;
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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TestAssignmentIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AttemptRepository attemptRepository;

    @Autowired
    private TestAssignmentRepository assignmentRepository;

    @Autowired
    private TestRepository testRepository;

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private TagRepository tagRepository;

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
    private TestDatabaseCleaner databaseCleaner;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private QuestionService questionService;

    @Autowired
    private TestService testService;

    private String adminToken;
    private String facultyToken;
    private String student1Token;
    private String student2Token;

    private Batch activeBatchA;
    private Batch activeBatchB;
    private Batch inactiveBatch;
    private Student student1;
    private Student student2;
    private Long draftTestId;
    private Long activePublishedTestId;
    private Long futurePublishedTestId;

    @BeforeEach
    void setUp() throws Exception {
        databaseCleaner.clearAll();

        Role adminRole = roleRepository.findByName(RoleName.ADMIN).orElseThrow();
        Role facultyRole = roleRepository.findByName(RoleName.FACULTY).orElseThrow();
        Role studentRole = roleRepository.findByName(RoleName.STUDENT).orElseThrow();

        AppUser admin = createUser("admin.a@exam.local", "AdminPass123!", "Assign Admin", adminRole);
        AppUser facultyUser = createUser("faculty.a@exam.local", "FacultyPass123!", "Prof. Nair", facultyRole);

        Faculty faculty = new Faculty();
        faculty.setUser(facultyUser);
        faculty.setEmployeeCode("FAC-A01");
        faculty.setDepartment("CSE");
        faculty.setDesignation("Professor");
        facultyRepository.save(faculty);

        activeBatchA = createBatch("CSE-A-2026", true);
        activeBatchB = createBatch("CSE-B-2026", true);
        inactiveBatch = createBatch("CSE-OLD-2020", false);

        student1 = createStudent("stu1.a@exam.local", "StuPass123!", "Student One", "A-001", activeBatchA, studentRole);
        student2 = createStudent("stu2.a@exam.local", "StuPass123!", "Student Two", "A-002", activeBatchB, studentRole);

        Long qId = questionService.createQuestion(facultyUser.getId(), new QuestionRequest(
                "Assignment Question", "Select true", QuestionType.TRUE_FALSE,
                "Java", "Basics", DifficultyLevel.EASY, new BigDecimal("5.00"), BigDecimal.ZERO,
                null,
                List.of(new OptionRequest("True", true, 1), new OptionRequest("False", false, 2)),
                Set.of("java")
        )).id();

        List<TestQuestionRequest> tenQuestions = new java.util.ArrayList<>();
        tenQuestions.add(new TestQuestionRequest(qId, new BigDecimal("5.00"), BigDecimal.ZERO, 1));
        for (int i = 2; i <= 10; i++) {
            Long extraId = questionService.createQuestion(facultyUser.getId(), new QuestionRequest(
                    "Assignment Q" + i, "Statement " + i, QuestionType.TRUE_FALSE,
                    "Java", "Basics", DifficultyLevel.EASY, new BigDecimal("1.00"), BigDecimal.ZERO,
                    null,
                    List.of(new OptionRequest("True", true, 1), new OptionRequest("False", false, 2)),
                    Set.of("java")
            )).id();
            tenQuestions.add(new TestQuestionRequest(extraId, new BigDecimal("1.00"), BigDecimal.ZERO, i));
        }

        Instant now = Instant.now();
        draftTestId = testService.createTest(facultyUser.getId(), new CreateTestRequest(
                "Draft Exam", "Draft", "Java", null, 30,
                now.minus(5, ChronoUnit.MINUTES), now.plus(2, ChronoUnit.HOURS),
                new BigDecimal("14.00"), new BigDecimal("5.00"),
                false, false, false,
                List.of(new TestSectionRequest("Sec 1", null, 1, new BigDecimal("14.00"), tenQuestions))
        )).id();

        activePublishedTestId = testService.createTest(facultyUser.getId(), new CreateTestRequest(
                "Active Published Exam", "Live window", "Java", "Read carefully", 30,
                now.minus(5, ChronoUnit.MINUTES), now.plus(2, ChronoUnit.HOURS),
                new BigDecimal("14.00"), new BigDecimal("5.00"),
                false, false, false,
                List.of(new TestSectionRequest("Sec 1", null, 1, new BigDecimal("14.00"), tenQuestions))
        )).id();
        testService.publishTest(activePublishedTestId);

        futurePublishedTestId = testService.createTest(facultyUser.getId(), new CreateTestRequest(
                "Future Published Exam", "Starts tomorrow", "Java", null, 30,
                now.plus(24, ChronoUnit.HOURS), now.plus(26, ChronoUnit.HOURS),
                new BigDecimal("14.00"), new BigDecimal("5.00"),
                false, false, false,
                List.of(new TestSectionRequest("Sec 1", null, 1, new BigDecimal("14.00"), tenQuestions))
        )).id();
        testService.publishTest(futurePublishedTestId);

        adminToken = login(admin.getEmail(), "AdminPass123!");
        facultyToken = login(facultyUser.getEmail(), "FacultyPass123!");
        student1Token = login(student1.getUser().getEmail(), "StuPass123!");
        student2Token = login(student2.getUser().getEmail(), "StuPass123!");
    }

    @Test
    void assignTestsToBatchesAndStudentsEnforceValidationDuplicatesAndActiveWindow() throws Exception {
        // Student cannot assign tests -> 403
        mockMvc.perform(post("/api/v1/tests/" + activePublishedTestId + "/assign")
                        .header("Authorization", "Bearer " + student1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AssignTestRequest(List.of(activeBatchA.getId()), null))))
                .andExpect(status().isForbidden());

        // Cannot assign DRAFT test -> 400
        mockMvc.perform(post("/api/v1/tests/" + draftTestId + "/assign")
                        .header("Authorization", "Bearer " + facultyToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AssignTestRequest(List.of(activeBatchA.getId()), null))))
                .andExpect(status().isBadRequest());

        // Cannot assign to inactive batch -> 400
        mockMvc.perform(post("/api/v1/tests/" + activePublishedTestId + "/assign")
                        .header("Authorization", "Bearer " + facultyToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AssignTestRequest(List.of(inactiveBatch.getId()), null))))
                .andExpect(status().isBadRequest());

        // Faculty assigns activePublishedTest to Batch A and individual Student 2 -> 201
        MvcResult assignRes = mockMvc.perform(post("/api/v1/tests/" + activePublishedTestId + "/assign")
                        .header("Authorization", "Bearer " + facultyToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new AssignTestRequest(List.of(activeBatchA.getId()), List.of(student2.getId())))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.length()").value(2))
                .andReturn();
        Long student2AssignmentId = objectMapper.readTree(assignRes.getResponse().getContentAsString())
                .path("data").get(1).path("id").asLong();

        // Duplicate batch assignment rejected -> 409
        mockMvc.perform(post("/api/v1/tests/" + activePublishedTestId + "/assign")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AssignTestRequest(List.of(activeBatchA.getId()), null))))
                .andExpect(status().isConflict());

        // Duplicate student assignment rejected -> 409
        mockMvc.perform(post("/api/v1/tests/" + activePublishedTestId + "/assign")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AssignTestRequest(null, List.of(student2.getId())))))
                .andExpect(status().isConflict());

        // Assign futurePublishedTest to Batch A (should NOT appear in student1's active-window list!)
        mockMvc.perform(post("/api/v1/tests/" + futurePublishedTestId + "/assign")
                        .header("Authorization", "Bearer " + facultyToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AssignTestRequest(List.of(activeBatchA.getId()), null))))
                .andExpect(status().isCreated());

        // View assignments for test
        mockMvc.perform(get("/api/v1/tests/" + activePublishedTestId + "/assignments")
                        .header("Authorization", "Bearer " + facultyToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(2));

        // View assignments for student1 (both active and future assigned to Batch A)
        mockMvc.perform(get("/api/v1/tests/assignments/student/" + student1.getId())
                        .header("Authorization", "Bearer " + facultyToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(2));

        // Student1 queries /api/v1/tests/assigned -> sees ONLY activePublishedTest (not futurePublishedTest!)
        mockMvc.perform(get("/api/v1/tests/assigned")
                        .header("Authorization", "Bearer " + student1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].title").value("Active Published Exam"));

        // Student2 also sees activePublishedTest via direct student assignment
        mockMvc.perform(get("/api/v1/tests/assigned")
                        .header("Authorization", "Bearer " + student2Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1));

        // Faculty cannot call student-only /assigned -> 403
        mockMvc.perform(get("/api/v1/tests/assigned")
                        .header("Authorization", "Bearer " + facultyToken))
                .andExpect(status().isForbidden());

        // Remove individual student2 assignment cleanly -> 204
        mockMvc.perform(delete("/api/v1/tests/" + activePublishedTestId + "/assignments/" + student2AssignmentId)
                        .header("Authorization", "Bearer " + facultyToken))
                .andExpect(status().isNoContent());

        // Student2 no longer sees the test
        mockMvc.perform(get("/api/v1/tests/assigned")
                        .header("Authorization", "Bearer " + student2Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(0));

        // If an attempt exists for student1 on activePublishedTest, batch assignment cannot be deleted -> 400
        com.janus.exam.test.entity.Test activeTestEntity = testRepository.findById(activePublishedTestId).orElseThrow();
        Attempt attempt = new Attempt();
        attempt.setTest(activeTestEntity);
        attempt.setStudent(student1);
        attempt.setStatus(AttemptStatus.IN_PROGRESS);
        attempt.setStartedAt(Instant.now());
        attempt.setExpiresAt(Instant.now().plus(30, ChronoUnit.MINUTES));
        attemptRepository.save(attempt);

        Long batchAssignmentId = assignmentRepository.findByTestId(activePublishedTestId).get(0).getId();
        mockMvc.perform(delete("/api/v1/tests/" + activePublishedTestId + "/assignments/" + batchAssignmentId)
                        .header("Authorization", "Bearer " + facultyToken))
                .andExpect(status().isBadRequest());
    }

    private Batch createBatch(String code, boolean active) {
        Batch batch = new Batch();
        batch.setCode(code);
        batch.setName(code + " Name");
        batch.setDepartment("CSE");
        batch.setAcademicYear("2025-2026");
        batch.setActive(active);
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
