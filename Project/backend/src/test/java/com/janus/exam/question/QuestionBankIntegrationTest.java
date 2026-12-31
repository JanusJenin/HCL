package com.janus.exam.question;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.janus.exam.auth.dto.LoginRequest;
import com.janus.exam.question.dto.OptionRequest;
import com.janus.exam.question.dto.QuestionRequest;
import com.janus.exam.question.dto.StudentQuestionResponse;
import com.janus.exam.question.dto.UpdateQuestionTagsRequest;
import com.janus.exam.question.entity.DifficultyLevel;
import com.janus.exam.question.entity.QuestionEntity;
import com.janus.exam.question.entity.QuestionType;
import com.janus.exam.question.repository.QuestionRepository;
import com.janus.exam.question.repository.TagRepository;
import com.janus.exam.question.service.QuestionService;
import com.janus.exam.support.TestDatabaseCleaner;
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
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class QuestionBankIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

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

    @BeforeEach
    void setUp() throws Exception {
        databaseCleaner.clearAll();

        Role adminRole = roleRepository.findByName(RoleName.ADMIN).orElseThrow();
        Role facultyRole = roleRepository.findByName(RoleName.FACULTY).orElseThrow();
        Role studentRole = roleRepository.findByName(RoleName.STUDENT).orElseThrow();

        AppUser admin = createUser("admin.q@exam.local", "AdminPass123!", "Admin User", adminRole);
        AppUser facultyUser = createUser("faculty.q@exam.local", "FacultyPass123!", "Prof. Sharma", facultyRole);

        Faculty faculty = new Faculty();
        faculty.setUser(facultyUser);
        faculty.setEmployeeCode("FAC-Q01");
        faculty.setDepartment("Computer Science");
        faculty.setDesignation("Professor");
        facultyRepository.save(faculty);

        Batch batch = new Batch();
        batch.setCode("CSE-Q-2026");
        batch.setName("CSE Question Test Batch");
        batch.setDepartment("CSE");
        batch.setAcademicYear("2025-2026");
        batch.setActive(true);
        batch = batchRepository.save(batch);

        AppUser studentUser = createUser("student.q@exam.local", "StudentPass123!", "Ravi Student", studentRole);
        Student student = new Student();
        student.setUser(studentUser);
        student.setRollNumber("Q-STU-01");
        student.setBatch(batch);
        student.setSemester(6);
        studentRepository.save(student);

        adminToken = login(admin.getEmail(), "AdminPass123!");
        facultyToken = login(facultyUser.getEmail(), "FacultyPass123!");
        studentToken = login(studentUser.getEmail(), "StudentPass123!");
    }

    @Test
    void crudSearchFilterTagsPaginationAndAuthorizationWork() throws Exception {
        // Unauthenticated rejected -> 401
        mockMvc.perform(get("/api/v1/questions"))
                .andExpect(status().isUnauthorized());

        // Student cannot create or read question bank -> 403
        QuestionRequest mcqRequest = buildMcqRequest("Java Collections", "Java", DifficultyLevel.EASY, Set.of("java", "collections"));
        mockMvc.perform(post("/api/v1/questions")
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(mcqRequest)))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/questions")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isForbidden());

        // Faculty creates MCQ -> 201
        MvcResult mcqResult = mockMvc.perform(post("/api/v1/questions")
                        .header("Authorization", "Bearer " + facultyToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(mcqRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.questionType").value("MCQ"))
                .andExpect(jsonPath("$.data.tags.length()").value(2))
                .andReturn();
        Long mcqId = objectMapper.readTree(mcqResult.getResponse().getContentAsString())
                .path("data").path("id").asLong();

        // Duplicate active question in same subject rejected -> 409
        mockMvc.perform(post("/api/v1/questions")
                        .header("Authorization", "Bearer " + facultyToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(mcqRequest)))
                .andExpect(status().isConflict());

        // Admin creates MULTI_SELECT and TRUE_FALSE -> 201
        QuestionRequest multiReq = new QuestionRequest(
                "SQL Constraints", "Select valid SQL constraints", QuestionType.MULTI_SELECT,
                "DBMS", "Constraints", DifficultyLevel.MEDIUM, new BigDecimal("4.00"), new BigDecimal("1.00"),
                "PRIMARY KEY and UNIQUE enforce uniqueness",
                List.of(
                        new OptionRequest("PRIMARY KEY", true, 1),
                        new OptionRequest("UNIQUE", true, 2),
                        new OptionRequest("ORDER BY", false, 3)
                ),
                Set.of("sql", "dbms")
        );
        mockMvc.perform(post("/api/v1/questions")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(multiReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.questionType").value("MULTI_SELECT"));

        QuestionRequest tfReq = new QuestionRequest(
                "Binary Search Complexity", "Binary search runs in O(log n) worst-case time", QuestionType.TRUE_FALSE,
                "Algorithms", "Searching", DifficultyLevel.HARD, new BigDecimal("1.00"), BigDecimal.ZERO,
                null,
                List.of(new OptionRequest("True", true, 1), new OptionRequest("False", false, 2)),
                Set.of("algorithms")
        );
        mockMvc.perform(post("/api/v1/questions")
                        .header("Authorization", "Bearer " + facultyToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(tfReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.questionType").value("TRUE_FALSE"));

        // Filter by type, difficulty, subject, keyword, and tag + pagination
        mockMvc.perform(get("/api/v1/questions")
                        .header("Authorization", "Bearer " + facultyToken)
                        .param("questionType", "MULTI_SELECT")
                        .param("difficulty", "MEDIUM")
                        .param("subject", "DBMS")
                        .param("keyword", "Constraints"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.items[0].title").value("SQL Constraints"));

        mockMvc.perform(get("/api/v1/questions")
                        .header("Authorization", "Bearer " + facultyToken)
                        .param("page", "0")
                        .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items.length()").value(2))
                .andExpect(jsonPath("$.data.totalElements").value(3))
                .andExpect(jsonPath("$.data.totalPages").value(2));

        // Update question & tags
        QuestionRequest updatedMcq = new QuestionRequest(
                "Java Collections Updated", "Which interface maps unique keys to values?", QuestionType.MCQ,
                "Java", "Collections", DifficultyLevel.MEDIUM, new BigDecimal("3.00"), new BigDecimal("0.50"),
                "Map stores key-value pairs",
                List.of(new OptionRequest("List", false, 1), new OptionRequest("Map", true, 2)),
                Set.of("java")
        );
        mockMvc.perform(put("/api/v1/questions/" + mcqId)
                        .header("Authorization", "Bearer " + facultyToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedMcq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.title").value("Java Collections Updated"));

        mockMvc.perform(put("/api/v1/questions/" + mcqId + "/tags")
                        .header("Authorization", "Bearer " + facultyToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UpdateQuestionTagsRequest(Set.of("java21", "core")))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.tags.length()").value(2));

        mockMvc.perform(get("/api/v1/questions/by-tag/java21")
                        .header("Authorization", "Bearer " + facultyToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1));

        // Student-safe view never exposes correct answers or explanations
        QuestionEntity entity = questionRepository.findByIdWithDetails(mcqId).orElseThrow();
        StudentQuestionResponse safeView = questionService.toStudentSafeView(entity);
        String safeJson = objectMapper.writeValueAsString(safeView);
        assertThat(safeJson).doesNotContain("correct");
        assertThat(safeJson).doesNotContain("explanation");

        // Delete question -> 204, then GET -> 404
        mockMvc.perform(delete("/api/v1/questions/" + mcqId)
                        .header("Authorization", "Bearer " + facultyToken))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/questions/" + mcqId)
                        .header("Authorization", "Bearer " + facultyToken))
                .andExpect(status().isNotFound());
    }

    @Test
    void csvImportHandlesValidAndInvalidRowsWithoutExposingAnswersToStudents() throws Exception {
        String csvContent = """
                title,description,questionType,subject,topic,difficulty,marks,negativeMarks,explanation,options,correctOptions,tags
                "CSV MCQ","Which keyword creates a subclass?",MCQ,Java,OOP,EASY,2.00,0.50,"extends inherits class",implements|extends|super,2,java|oop
                "CSV Multi","Select valid HTTP status codes",MULTI_SELECT,Web,HTTP,MEDIUM,3.00,0.50,"200 and 201 are success codes",200|201|999,1|2,http
                "CSV Invalid TF","Bad true false",TRUE_FALSE,Java,Basics,EASY,1.00,0.00,,Yes|No,1,java
                "CSV MCQ","Duplicate title in same subject",MCQ,Java,OOP,EASY,2.00,0.00,,A|B,1,java
                """;

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "questions.csv",
                "text/csv",
                csvContent.getBytes(StandardCharsets.UTF_8)
        );

        // Student forbidden from importing CSV
        mockMvc.perform(multipart("/api/v1/questions/import")
                        .file(file)
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isForbidden());

        // Faculty imports CSV: 2 valid, 2 failed (invalid TRUE_FALSE options + duplicate title)
        mockMvc.perform(multipart("/api/v1/questions/import")
                        .file(file)
                        .header("Authorization", "Bearer " + facultyToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalRows").value(4))
                .andExpect(jsonPath("$.data.importedCount").value(2))
                .andExpect(jsonPath("$.data.failedCount").value(2))
                .andExpect(jsonPath("$.data.errors.length()").value(2));

        assertThat(questionRepository.count()).isEqualTo(2);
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

    private QuestionRequest buildMcqRequest(String title, String subject, DifficultyLevel difficulty, Set<String> tags) {
        return new QuestionRequest(
                title,
                "Which collection guarantees uniqueness?",
                QuestionType.MCQ,
                subject,
                "Collections",
                difficulty,
                new BigDecimal("2.00"),
                new BigDecimal("0.50"),
                "Set prevents duplicate elements",
                List.of(
                        new OptionRequest("List", false, 1),
                        new OptionRequest("Set", true, 2),
                        new OptionRequest("Queue", false, 3)
                ),
                tags
        );
    }
}
