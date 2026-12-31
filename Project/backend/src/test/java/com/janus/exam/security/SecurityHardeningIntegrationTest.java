package com.janus.exam.security;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.janus.exam.attempt.dto.AnswerSubmissionItem;
import com.janus.exam.attempt.dto.SaveAnswersRequest;
import com.janus.exam.auth.dto.ChangePasswordRequest;
import com.janus.exam.auth.dto.LoginRequest;
import com.janus.exam.config.JwtProperties;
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
import com.janus.exam.test.dto.UpdateTestRequest;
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
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SecurityHardeningIntegrationTest {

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
    private JwtProperties jwtProperties;

    @Autowired
    private QuestionService questionService;

    @Autowired
    private TestService testService;

    @Autowired
    private TestAssignmentService assignmentService;

    private AppUser adminUser;
    private AppUser ownerFacultyUser;
    private AppUser otherFacultyUser;
    private AppUser disabledUser;
    private AppUser stu1User;
    private Batch batchA;
    private Long draftTestId;
    private Long publishedTestId;
    private Long questionId;
    private Long qRightOptId;
    private Long tqId;

    private String adminToken;
    private String ownerFacultyToken;
    private String otherFacultyToken;
    private String stu1Token;
    private String stu2Token;

    @BeforeEach
    void setUp() throws Exception {
        databaseCleaner.clearAll();

        Role adminRole = roleRepository.findByName(RoleName.ADMIN).orElseThrow();
        Role facultyRole = roleRepository.findByName(RoleName.FACULTY).orElseThrow();
        Role studentRole = roleRepository.findByName(RoleName.STUDENT).orElseThrow();

        adminUser = createUser("admin.sec@exam.local", "AdminPass123!", "Sec Admin", adminRole, true);
        ownerFacultyUser = createUser("fac1.sec@exam.local", "FacPass123!", "Sec Owner Prof", facultyRole, true);
        otherFacultyUser = createUser("fac2.sec@exam.local", "FacPass123!", "Sec Other Prof", facultyRole, true);
        disabledUser = createUser("disabled.sec@exam.local", "DisPass123!", "Disabled User", studentRole, false);

        saveFaculty(ownerFacultyUser, "FAC-SEC-1");
        saveFaculty(otherFacultyUser, "FAC-SEC-2");

        batchA = new Batch();
        batchA.setCode("SEC-2026-A");
        batchA.setName("Security Batch A");
        batchA.setDepartment("CSE");
        batchA.setAcademicYear("2025-2026");
        batchA.setActive(true);
        batchA = batchRepository.save(batchA);

        Student stu1 = createStudent("stu1.sec@exam.local", "StuPass123!", "Sec Student 1", "SEC-001", batchA, studentRole);
        Student stu2 = createStudent("stu2.sec@exam.local", "StuPass123!", "Sec Student 2", "SEC-002", batchA, studentRole);
        stu1User = stu1.getUser();

        QuestionResponse q = questionService.createQuestion(ownerFacultyUser.getId(), new QuestionRequest(
                "Security Check Q1", "Which class validates JWT signatures?", QuestionType.MCQ,
                "Security", "JWT", DifficultyLevel.EASY, new BigDecimal("5.00"), BigDecimal.ZERO,
                "Confidential explanation text",
                List.of(new OptionRequest("PlainTextParser", false, 1), new OptionRequest("JwtService", true, 2)),
                Set.of("security")
        ));
        questionId = q.id();
        qRightOptId = q.options().get(1).id();

        List<TestQuestionRequest> tenQuestions = new java.util.ArrayList<>();
        tenQuestions.add(new TestQuestionRequest(questionId, new BigDecimal("5.00"), BigDecimal.ZERO, 1));
        for (int i = 2; i <= 10; i++) {
            Long extraId = questionService.createQuestion(ownerFacultyUser.getId(), new QuestionRequest(
                    "Security Q" + i, "JWT check " + i, QuestionType.TRUE_FALSE,
                    "Security", "JWT", DifficultyLevel.EASY, new BigDecimal("1.00"), BigDecimal.ZERO,
                    "Confidential explanation text",
                    List.of(new OptionRequest("True", true, 1), new OptionRequest("False", false, 2)),
                    Set.of("security")
            )).id();
            tenQuestions.add(new TestQuestionRequest(extraId, new BigDecimal("1.00"), BigDecimal.ZERO, i));
        }

        Instant now = Instant.now();
        draftTestId = testService.createTest(ownerFacultyUser.getId(), new CreateTestRequest(
                "Owner Draft Test", "Draft only", "Security", null, 30,
                now.plus(1, ChronoUnit.HOURS), now.plus(3, ChronoUnit.HOURS),
                new BigDecimal("14.00"), new BigDecimal("5.00"),
                false, false, false,
                List.of(new TestSectionRequest("Sec 1", null, 1, new BigDecimal("14.00"), tenQuestions))
        )).id();

        TestDetailResponse pub = testService.createTest(ownerFacultyUser.getId(), new CreateTestRequest(
                "Owner Published Test", "Published test", "Security", null, 30,
                now.minus(5, ChronoUnit.MINUTES), now.plus(2, ChronoUnit.HOURS),
                new BigDecimal("14.00"), new BigDecimal("5.00"),
                false, false, false,
                List.of(new TestSectionRequest("Sec 1", null, 1, new BigDecimal("14.00"), tenQuestions))
        ));
        publishedTestId = pub.id();
        tqId = pub.sections().get(0).questions().get(0).id();
        testService.publishTest(publishedTestId);
        assignmentService.assignTest(publishedTestId, ownerFacultyUser.getId(),
                new AssignTestRequest(List.of(batchA.getId()), null));

        adminToken = login(adminUser.getEmail(), "AdminPass123!");
        ownerFacultyToken = login(ownerFacultyUser.getEmail(), "FacPass123!");
        otherFacultyToken = login(otherFacultyUser.getEmail(), "FacPass123!");
        stu1Token = login(stu1User.getEmail(), "StuPass123!");
        stu2Token = login(stu2.getUser().getEmail(), "StuPass123!");
    }

    @Test
    void jwtSecurityPasswordInvalidationAndDisabledAccountChecksHold() throws Exception {
        // 1. Missing JWT -> 401 + no-store
        mockMvc.perform(get("/api/v1/users/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string("Cache-Control", containsString("no-store")));

        // 2. Invalid/malformed JWT -> 401 without echoing token
        mockMvc.perform(get("/api/v1/users/me")
                        .header("Authorization", "Bearer malformed.jwt.token.value"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false));

        // 3. Expired JWT -> 401
        JwtService zeroExpiryService = new JwtService(new JwtProperties(jwtProperties.secret(), -5000L));
        String expiredJwt = zeroExpiryService.generateToken(new UserPrincipal(stu1User));
        mockMvc.perform(get("/api/v1/users/me")
                        .header("Authorization", "Bearer " + expiredJwt))
                .andExpect(status().isUnauthorized());

        // 4. Disabled user blocked from login (403) and with stale JWT (401)
        String disabledJwt = new JwtService(jwtProperties).generateToken(new UserPrincipal(disabledUser));
        mockMvc.perform(get("/api/v1/users/me")
                        .header("Authorization", "Bearer " + disabledJwt))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest(disabledUser.getEmail(), "DisPass123!"))))
                .andExpect(status().isForbidden());

        // 5 & 7. Wrong password vs unknown email yield identical generic 401 response
        MvcResult badPassRes = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest(stu1User.getEmail(), "WrongPass!"))))
                .andExpect(status().isUnauthorized())
                .andReturn();
        MvcResult unknownEmailRes = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("nobody.here@exam.local", "WrongPass!"))))
                .andExpect(status().isUnauthorized())
                .andReturn();
        JsonNode badPassNode = objectMapper.readTree(badPassRes.getResponse().getContentAsString());
        JsonNode unknownEmailNode = objectMapper.readTree(unknownEmailRes.getResponse().getContentAsString());
        assertThat(badPassNode.path("message").asText())
                .isEqualTo(unknownEmailNode.path("message").asText())
                .isEqualTo("Invalid email or password");
        assertThat(badPassNode.path("success").asBoolean()).isFalse();
        assertThat(badPassRes.getResponse().getContentAsString()).doesNotContain("nobody.here");

        // 6. Password change confirmation mismatch (400), change succeeds, and old JWT is revoked (401)
        mockMvc.perform(post("/api/v1/auth/change-password")
                        .header("Authorization", "Bearer " + stu1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new ChangePasswordRequest("StuPass123!", "NewStuPass123!", "Mismatch123!"))))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/v1/auth/change-password")
                        .header("Authorization", "Bearer " + stu1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new ChangePasswordRequest("StuPass123!", "NewStuPass123!", "NewStuPass123!"))))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/users/me")
                        .header("Authorization", "Bearer " + stu1Token))
                .andExpect(status().isUnauthorized());

        // Logout invalidation
        String reLoggedIn = login(stu1User.getEmail(), "NewStuPass123!");
        mockMvc.perform(post("/api/v1/auth/logout")
                        .header("Authorization", "Bearer " + reLoggedIn))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/users/me")
                        .header("Authorization", "Bearer " + reLoggedIn))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rbacAndCrossUserIdorProtectionsAndConfidentialityHold() throws Exception {
        // 8 & 9. Student cannot access ADMIN or FACULTY endpoints
        mockMvc.perform(get("/api/v1/admin/users").header("Authorization", "Bearer " + stu1Token))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/v1/batches")
                        .header("Authorization", "Bearer " + stu1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\":\"B1\",\"name\":\"B1\",\"department\":\"CSE\",\"academicYear\":\"2026\"}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/questions").header("Authorization", "Bearer " + stu1Token))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/tests").header("Authorization", "Bearer " + stu1Token))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/tests/" + publishedTestId + "/analytics")
                        .header("Authorization", "Bearer " + stu1Token))
                .andExpect(status().isForbidden());

        // 10. Non-owning faculty blocked from another faculty's test, assignments, questions, attempts, analytics
        mockMvc.perform(get("/api/v1/tests/" + draftTestId)
                        .header("Authorization", "Bearer " + otherFacultyToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(put("/api/v1/tests/" + draftTestId)
                        .header("Authorization", "Bearer " + otherFacultyToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UpdateTestRequest(
                                "Hijacked", null, "Security", null, 30,
                                Instant.now().plus(1, ChronoUnit.HOURS), Instant.now().plus(3, ChronoUnit.HOURS),
                                new BigDecimal("5.00"), new BigDecimal("2.00"), false, false, false))))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/v1/tests/" + draftTestId)
                        .header("Authorization", "Bearer " + otherFacultyToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/v1/tests/" + draftTestId + "/publish")
                        .header("Authorization", "Bearer " + otherFacultyToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/tests/" + publishedTestId + "/assignments")
                        .header("Authorization", "Bearer " + otherFacultyToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/v1/questions/" + questionId)
                        .header("Authorization", "Bearer " + otherFacultyToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/tests")
                        .header("Authorization", "Bearer " + otherFacultyToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(0));

        // 11 & 13. Student1 starts attempt -> no correct answers exposed; Student2 & otherFaculty cannot view attempt
        MvcResult startRes = mockMvc.perform(get("/api/v1/tests/" + publishedTestId + "/start")
                        .header("Authorization", "Bearer " + stu1Token))
                .andExpect(status().isOk())
                .andReturn();
        String startJson = startRes.getResponse().getContentAsString();
        assertThat(startJson).doesNotContain("correct");
        assertThat(startJson).doesNotContain("Confidential explanation text");
        Long stu1AttemptId = objectMapper.readTree(startJson).path("data").path("attemptId").asLong();

        mockMvc.perform(get("/api/v1/attempts/" + stu1AttemptId)
                        .header("Authorization", "Bearer " + stu2Token))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/attempts/" + stu1AttemptId)
                        .header("Authorization", "Bearer " + otherFacultyToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/attempts/" + stu1AttemptId)
                        .header("Authorization", "Bearer " + ownerFacultyToken))
                .andExpect(status().isOk());

        // Student1 saves answer & submits; Owner evaluates -> unpublished result stays hidden from student!
        mockMvc.perform(put("/api/v1/attempts/" + stu1AttemptId + "/answers")
                        .header("Authorization", "Bearer " + stu1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new SaveAnswersRequest(List.of(
                                new AnswerSubmissionItem(tqId, List.of(qRightOptId), false))))))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/attempts/" + stu1AttemptId + "/submit")
                        .header("Authorization", "Bearer " + stu1Token))
                .andExpect(status().isOk());
        MvcResult evalRes = mockMvc.perform(post("/api/v1/attempts/" + stu1AttemptId + "/evaluate")
                        .header("Authorization", "Bearer " + ownerFacultyToken))
                .andExpect(status().isOk())
                .andReturn();
        Long resultId = objectMapper.readTree(evalRes.getResponse().getContentAsString())
                .path("data").path("resultId").asLong();

        // 12. Unpublished result inaccessible to student
        mockMvc.perform(get("/api/v1/results/my/" + resultId)
                        .header("Authorization", "Bearer " + stu1Token))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/results/my")
                        .header("Authorization", "Bearer " + stu1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(0));

        // Admin still has full access to tests and analytics
        mockMvc.perform(get("/api/v1/tests/" + draftTestId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());
    }

    @Test
    void inputValidationSqlInjectionResilienceSecurityHeadersCorsAndNoSecretLeakageHold() throws Exception {
        // 14. Negative IDs and invalid request body return consistent 400 validation errors
        mockMvc.perform(post("/api/v1/tests/" + publishedTestId + "/assign")
                        .header("Authorization", "Bearer " + ownerFacultyToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AssignTestRequest(List.of(-5L), null))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"));

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"not-an-email\",\"password\":\"short\",\"fullName\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"));

        // 15. SQL/script-like input treated strictly as literal search string via parameterized JPA queries
        mockMvc.perform(get("/api/v1/questions")
                        .header("Authorization", "Bearer " + ownerFacultyToken)
                        .param("keyword", "' OR '1'='1; DROP TABLE app_user; -- <script>alert(1)</script>"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(0));
        assertThat(userRepository.count()).isGreaterThanOrEqualTo(5);

        // 16. Security headers present on API endpoints, no passwordHash/secret/stack traces in responses
        MvcResult profileRes = mockMvc.perform(get("/api/v1/admin/users/" + adminUser.getId())
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(header().string("X-Frame-Options", "DENY"))
                .andExpect(header().string("Referrer-Policy", "no-referrer"))
                .andExpect(header().string("Cache-Control", containsString("no-store")))
                .andExpect(header().string("Content-Security-Policy", "default-src 'none'; frame-ancestors 'none'"))
                .andReturn();
        String profileJson = profileRes.getResponse().getContentAsString();
        assertThat(profileJson).doesNotContain("passwordHash");
        assertThat(profileJson).doesNotContain(jwtProperties.secret());

        // CORS preflight: allowed origin succeeds on public & protected routes, disallowed origin rejected
        mockMvc.perform(options("/api/v1/auth/login")
                        .header("Origin", "http://localhost:3000")
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "Content-Type, Accept"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:3000"))
                .andExpect(header().string("Access-Control-Allow-Credentials", "true"));

        mockMvc.perform(options("/api/v1/tests")
                        .header("Origin", "http://localhost:5173")
                        .header("Access-Control-Request-Method", "GET")
                        .header("Access-Control-Request-Headers", "Authorization, Content-Type, X-Requested-With"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"))
                .andExpect(header().string("Access-Control-Allow-Headers", containsString("Authorization")));

        mockMvc.perform(options("/api/v1/auth/login")
                        .header("Origin", "https://evil.example.com")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
    }

    private void saveFaculty(AppUser user, String code) {
        Faculty f = new Faculty();
        f.setUser(user);
        f.setEmployeeCode(code);
        f.setDepartment("CSE");
        facultyRepository.save(f);
    }

    private Student createStudent(String email, String rawPass, String name, String roll, Batch batch, Role role) {
        AppUser user = createUser(email, rawPass, name, role, true);
        Student student = new Student();
        student.setUser(user);
        student.setRollNumber(roll);
        student.setBatch(batch);
        student.setSemester(6);
        return studentRepository.save(student);
    }

    private AppUser createUser(String email, String rawPassword, String fullName, Role role, boolean enabled) {
        AppUser user = new AppUser();
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(rawPassword));
        user.setFullName(fullName);
        user.setRole(role);
        user.setEnabled(enabled);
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
