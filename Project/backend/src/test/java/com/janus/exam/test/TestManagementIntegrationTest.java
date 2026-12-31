package com.janus.exam.test;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.janus.exam.auth.dto.LoginRequest;
import com.janus.exam.question.dto.OptionRequest;
import com.janus.exam.question.dto.QuestionRequest;
import com.janus.exam.question.entity.DifficultyLevel;
import com.janus.exam.question.entity.QuestionType;
import com.janus.exam.question.repository.QuestionRepository;
import com.janus.exam.question.repository.TagRepository;
import com.janus.exam.question.service.QuestionService;
import com.janus.exam.test.dto.AddQuestionsByFilterRequest;
import com.janus.exam.test.dto.CreateTestRequest;
import com.janus.exam.test.dto.TestQuestionRequest;
import com.janus.exam.test.dto.TestSectionRequest;
import com.janus.exam.test.dto.UpdateTestRequest;
import com.janus.exam.support.TestDatabaseCleaner;
import com.janus.exam.test.repository.TestRepository;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TestManagementIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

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

    private String adminToken;
    private String facultyToken;
    private String studentToken;
    private Long q1Id;
    private Long q2Id;

    @BeforeEach
    void setUp() throws Exception {
        databaseCleaner.clearAll();

        Role adminRole = roleRepository.findByName(RoleName.ADMIN).orElseThrow();
        Role facultyRole = roleRepository.findByName(RoleName.FACULTY).orElseThrow();
        Role studentRole = roleRepository.findByName(RoleName.STUDENT).orElseThrow();

        AppUser admin = createUser("admin.t@exam.local", "AdminPass123!", "Test Admin", adminRole);
        AppUser facultyUser = createUser("faculty.t@exam.local", "FacultyPass123!", "Prof. Rao", facultyRole);

        Faculty faculty = new Faculty();
        faculty.setUser(facultyUser);
        faculty.setEmployeeCode("FAC-T01");
        faculty.setDepartment("CSE");
        faculty.setDesignation("Professor");
        facultyRepository.save(faculty);

        Batch batch = new Batch();
        batch.setCode("CSE-T-2026");
        batch.setName("CSE Test Batch");
        batch.setDepartment("CSE");
        batch.setAcademicYear("2025-2026");
        batch.setActive(true);
        batch = batchRepository.save(batch);

        AppUser studentUser = createUser("student.t@exam.local", "StudentPass123!", "Anu Student", studentRole);
        Student student = new Student();
        student.setUser(studentUser);
        student.setRollNumber("T-STU-01");
        student.setBatch(batch);
        student.setSemester(6);
        studentRepository.save(student);

        q1Id = questionService.createQuestion(facultyUser.getId(), new QuestionRequest(
                "Java Virtual Threads", "What feature introduced virtual threads?", QuestionType.MCQ,
                "Java", "Concurrency", DifficultyLevel.MEDIUM, new BigDecimal("5.00"), new BigDecimal("1.00"),
                "Project Loom introduced virtual threads in Java 21.",
                List.of(new OptionRequest("Java 21", true, 1), new OptionRequest("Java 8", false, 2)),
                Set.of("java21")
        )).id();

        q2Id = questionService.createQuestion(facultyUser.getId(), new QuestionRequest(
                "Spring Boot Port", "Default Spring Boot HTTP port is 8080.", QuestionType.TRUE_FALSE,
                "Java", "Spring Boot", DifficultyLevel.EASY, new BigDecimal("5.00"), new BigDecimal("1.00"),
                null,
                List.of(new OptionRequest("True", true, 1), new OptionRequest("False", false, 2)),
                Set.of("spring")
        )).id();

        for (int i = 3; i <= 11; i++) {
            questionService.createQuestion(facultyUser.getId(), new QuestionRequest(
                    "Extra Midterm Q" + i, "Statement " + i + " is true.", QuestionType.TRUE_FALSE,
                    "Java", "Core", DifficultyLevel.EASY, new BigDecimal("1.00"), BigDecimal.ZERO,
                    null,
                    List.of(new OptionRequest("True", true, 1), new OptionRequest("False", false, 2)),
                    Set.of("extra")
            ));
        }

        adminToken = login(admin.getEmail(), "AdminPass123!");
        facultyToken = login(facultyUser.getEmail(), "FacultyPass123!");
        studentToken = login(studentUser.getEmail(), "StudentPass123!");
    }

    @Test
    void testCreationValidationSectionsQuestionsPublishAndCloseFlowWorks() throws Exception {
        Instant start = Instant.now().plus(1, ChronoUnit.HOURS);
        Instant end = start.plus(2, ChronoUnit.HOURS);

        // Unauthenticated -> 401
        mockMvc.perform(get("/api/v1/tests"))
                .andExpect(status().isUnauthorized());

        // Student forbidden -> 403
        CreateTestRequest validCreate = new CreateTestRequest(
                "Java Midterm 2026",
                "Midterm covering Java 21 & Spring Boot",
                "Java",
                "Read each question carefully. Negative marking applies.",
                60,
                start,
                end,
                new BigDecimal("10.00"),
                new BigDecimal("4.00"),
                true,
                true,
                false,
                List.of(new TestSectionRequest(
                        "Part A",
                        "Core & Spring",
                        1,
                        new BigDecimal("10.00"),
                        List.of(new TestQuestionRequest(q1Id, new BigDecimal("5.00"), new BigDecimal("1.00"), 1))
                ))
        );

        mockMvc.perform(post("/api/v1/tests")
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validCreate)))
                .andExpect(status().isForbidden());

        // Invalid schedule: endTime before startTime -> 400
        CreateTestRequest badWindow = new CreateTestRequest(
                "Bad Schedule", null, "Java", null, 60,
                start, start.minus(10, ChronoUnit.MINUTES),
                new BigDecimal("10.00"), new BigDecimal("4.00"),
                false, false, false, null
        );
        mockMvc.perform(post("/api/v1/tests")
                        .header("Authorization", "Bearer " + facultyToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(badWindow)))
                .andExpect(status().isBadRequest());

        // Faculty creates DRAFT test -> 201
        MvcResult createResult = mockMvc.perform(post("/api/v1/tests")
                        .header("Authorization", "Bearer " + facultyToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validCreate)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.status").value("DRAFT"))
                .andExpect(jsonPath("$.data.instructions").value("Read each question carefully. Negative marking applies."))
                .andExpect(jsonPath("$.data.sections.length()").value(1))
                .andExpect(jsonPath("$.data.totalQuestionCount").value(1))
                .andReturn();

        JsonNode createdData = objectMapper.readTree(createResult.getResponse().getContentAsString()).path("data");
        Long testId = createdData.path("id").asLong();
        Long sectionId = createdData.path("sections").get(0).path("id").asLong();

        // Duplicate (title + subject) rejected -> 409
        mockMvc.perform(post("/api/v1/tests")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validCreate)))
                .andExpect(status().isConflict());

        // Cannot publish yet because section question marks (5.00) != sectionMarks (10.00)
        mockMvc.perform(post("/api/v1/tests/" + testId + "/publish")
                        .header("Authorization", "Bearer " + facultyToken))
                .andExpect(status().isBadRequest());

        // Select second question from Question Bank via filter
        AddQuestionsByFilterRequest filterReq = new AddQuestionsByFilterRequest(
                null, "Java", QuestionType.TRUE_FALSE, DifficultyLevel.EASY, "spring", 5
        );
        mockMvc.perform(post("/api/v1/tests/" + testId + "/sections/" + sectionId + "/questions/by-filter")
                        .header("Authorization", "Bearer " + facultyToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(filterReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalQuestionCount").value(2))
                .andExpect(jsonPath("$.data.configuredMarks").value(10.0));

        // Test with 2 questions cannot be published (requires >= 10 questions) -> 400
        mockMvc.perform(post("/api/v1/tests/" + testId + "/publish")
                        .header("Authorization", "Bearer " + facultyToken))
                .andExpect(status().isBadRequest());

        // Adjust marks to fit 10 questions total (q1=5 + q2=5 + 8*1 = 18.00) and update metadata -> 200
        List<com.janus.exam.question.dto.QuestionResponse> extraQuestions = questionService.searchQuestions(
                null, null, null, null, "extra", null, org.springframework.data.domain.PageRequest.of(0, 20)
        ).items();
        List<TestQuestionRequest> sevenMore = extraQuestions.stream()
                .limit(7)
                .map(q -> new TestQuestionRequest(q.id(), new BigDecimal("1.00"), BigDecimal.ZERO, null))
                .toList();
        mockMvc.perform(post("/api/v1/tests/" + testId + "/sections/" + sectionId + "/questions")
                        .header("Authorization", "Bearer " + facultyToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sevenMore)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalQuestionCount").value(9));

        UpdateTestRequest updateReqNine = new UpdateTestRequest(
                "Java Midterm 2026 Updated",
                "Updated description",
                "Java",
                "Updated exam instructions",
                90,
                start,
                end,
                new BigDecimal("17.00"),
                new BigDecimal("5.00"),
                true,
                true,
                true
        );
        mockMvc.perform(put("/api/v1/tests/" + testId)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateReqNine)))
                .andExpect(status().isOk());
        mockMvc.perform(put("/api/v1/tests/" + testId + "/sections/" + sectionId)
                        .header("Authorization", "Bearer " + facultyToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new TestSectionRequest("Part A", "Core & Spring", 1, new BigDecimal("17.00"), null))))
                .andExpect(status().isOk());

        // Still 9 questions -> publish rejected -> 400
        mockMvc.perform(post("/api/v1/tests/" + testId + "/publish")
                        .header("Authorization", "Bearer " + facultyToken))
                .andExpect(status().isBadRequest());

        // Add the 10th question and update marks to 18.00
        mockMvc.perform(post("/api/v1/tests/" + testId + "/sections/" + sectionId + "/questions")
                        .header("Authorization", "Bearer " + facultyToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(List.of(
                                new TestQuestionRequest(extraQuestions.get(7).id(), new BigDecimal("1.00"), BigDecimal.ZERO, null)))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalQuestionCount").value(10));

        mockMvc.perform(put("/api/v1/tests/" + testId + "/sections/" + sectionId)
                        .header("Authorization", "Bearer " + facultyToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new TestSectionRequest("Part A", "Core & Spring", 1, new BigDecimal("18.00"), null))))
                .andExpect(status().isOk());

        UpdateTestRequest updateReq = new UpdateTestRequest(
                "Java Midterm 2026 Updated",
                "Updated description",
                "Java",
                "Updated exam instructions",
                90,
                start,
                end,
                new BigDecimal("18.00"),
                new BigDecimal("5.00"),
                true,
                true,
                true
        );
        mockMvc.perform(put("/api/v1/tests/" + testId)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.title").value("Java Midterm 2026 Updated"))
                .andExpect(jsonPath("$.data.durationMinutes").value(90));

        // Publish test with 10 questions -> 200 PUBLISHED
        mockMvc.perform(post("/api/v1/tests/" + testId + "/publish")
                        .header("Authorization", "Bearer " + facultyToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("PUBLISHED"))
                .andExpect(jsonPath("$.data.totalQuestionCount").value(10));

        // More than 10 questions (11 questions) is also allowed to publish -> 200 PUBLISHED
        List<TestQuestionRequest> elevenItems = new java.util.ArrayList<>();
        elevenItems.add(new TestQuestionRequest(q1Id, new BigDecimal("1.00"), BigDecimal.ZERO, 1));
        elevenItems.add(new TestQuestionRequest(q2Id, new BigDecimal("1.00"), BigDecimal.ZERO, 2));
        for (int i = 0; i < 9; i++) {
            elevenItems.add(new TestQuestionRequest(extraQuestions.get(i).id(), new BigDecimal("1.00"), BigDecimal.ZERO, i + 3));
        }
        CreateTestRequest elevenReq = new CreateTestRequest(
                "Java 11-Question Exam", "Exceeds minimum 10", "Java", null, 45,
                start, end, new BigDecimal("11.00"), new BigDecimal("4.00"),
                false, false, false,
                List.of(new TestSectionRequest("Part A", null, 1, new BigDecimal("11.00"), elevenItems))
        );
        MvcResult elevenCreate = mockMvc.perform(post("/api/v1/tests")
                        .header("Authorization", "Bearer " + facultyToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(elevenReq)))
                .andExpect(status().isCreated())
                .andReturn();
        Long elevenTestId = objectMapper.readTree(elevenCreate.getResponse().getContentAsString())
                .path("data").path("id").asLong();
        mockMvc.perform(post("/api/v1/tests/" + elevenTestId + "/publish")
                        .header("Authorization", "Bearer " + facultyToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("PUBLISHED"))
                .andExpect(jsonPath("$.data.totalQuestionCount").value(11));

        // Published test cannot be edited or deleted -> 400
        mockMvc.perform(put("/api/v1/tests/" + testId)
                        .header("Authorization", "Bearer " + facultyToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateReq)))
                .andExpect(status().isBadRequest());
        mockMvc.perform(delete("/api/v1/tests/" + testId)
                        .header("Authorization", "Bearer " + facultyToken))
                .andExpect(status().isBadRequest());

        // Close published test -> 200 CLOSED
        mockMvc.perform(post("/api/v1/tests/" + testId + "/close")
                        .header("Authorization", "Bearer " + facultyToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("CLOSED"));

        // List & filter tests
        mockMvc.perform(get("/api/v1/tests")
                        .header("Authorization", "Bearer " + facultyToken)
                        .param("status", "CLOSED")
                        .param("subject", "Java"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1));
    }

    @Test
    void draftTestCanBeDeletedSafely() throws Exception {
        Instant start = Instant.now().plus(2, ChronoUnit.HOURS);
        CreateTestRequest draft = new CreateTestRequest(
                "Temporary Draft Test", null, "DBMS", null, 30,
                start, start.plus(1, ChronoUnit.HOURS),
                new BigDecimal("20.00"), new BigDecimal("8.00"),
                false, false, false, null
        );

        MvcResult res = mockMvc.perform(post("/api/v1/tests")
                        .header("Authorization", "Bearer " + facultyToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(draft)))
                .andExpect(status().isCreated())
                .andReturn();
        Long draftId = objectMapper.readTree(res.getResponse().getContentAsString())
                .path("data").path("id").asLong();

        // Adding a section via POST must return the new section in sections list immediately
        MvcResult addSecRes = mockMvc.perform(post("/api/v1/tests/" + draftId + "/sections")
                        .header("Authorization", "Bearer " + facultyToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new TestSectionRequest("Section 1", null, 1, new BigDecimal("10.00"), null))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.sections.length()").value(1))
                .andExpect(jsonPath("$.data.sections[0].title").value("Section 1"))
                .andReturn();
        Long createdSecId = objectMapper.readTree(addSecRes.getResponse().getContentAsString())
                .path("data").path("sections").get(0).path("id").asLong();

        // Deleting that section via DELETE must return an empty sections list immediately
        mockMvc.perform(delete("/api/v1/tests/" + draftId + "/sections/" + createdSecId)
                        .header("Authorization", "Bearer " + facultyToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.sections.length()").value(0));

        mockMvc.perform(delete("/api/v1/tests/" + draftId)
                        .header("Authorization", "Bearer " + facultyToken))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/tests/" + draftId)
                        .header("Authorization", "Bearer " + facultyToken))
                .andExpect(status().isNotFound());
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
