package com.janus.exam.attempt;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.janus.exam.attempt.dto.AnswerSubmissionItem;
import com.janus.exam.attempt.dto.SaveAnswersRequest;
import com.janus.exam.attempt.entity.Attempt;
import com.janus.exam.attempt.entity.AttemptStatus;
import com.janus.exam.attempt.repository.AttemptAnswerRepository;
import com.janus.exam.attempt.repository.AttemptRepository;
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
class AutosaveAndResumeIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TestDatabaseCleaner databaseCleaner;

    @Autowired
    private AttemptRepository attemptRepository;

    @Autowired
    private AttemptAnswerRepository answerRepository;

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

    private String studentToken;
    private String otherStudentToken;
    private Long testId;
    private Long mcqTqId;
    private Long multiTqId;
    private Long tfTqId;
    private List<Long> mcqOptIds;
    private List<Long> multiOptIds;
    private List<Long> tfOptIds;

    @BeforeEach
    void setUp() throws Exception {
        databaseCleaner.clearAll();

        Role facultyRole = roleRepository.findByName(RoleName.FACULTY).orElseThrow();
        Role studentRole = roleRepository.findByName(RoleName.STUDENT).orElseThrow();

        AppUser facultyUser = createUser("faculty.auto@exam.local", "FacultyPass123!", "Prof. Save", facultyRole);
        Faculty faculty = new Faculty();
        faculty.setUser(facultyUser);
        faculty.setEmployeeCode("FAC-AUTO-1");
        faculty.setDepartment("CSE");
        facultyRepository.save(faculty);

        Batch batch = new Batch();
        batch.setCode("AUTO-2026");
        batch.setName("Autosave Batch");
        batch.setDepartment("CSE");
        batch.setAcademicYear("2025-2026");
        batch.setActive(true);
        batch = batchRepository.save(batch);

        Student stu1 = createStudent("stu1.auto@exam.local", "StuPass123!", "Student One", "AUTO-001", batch, studentRole);
        Student stu2 = createStudent("stu2.auto@exam.local", "StuPass123!", "Student Two", "AUTO-002", batch, studentRole);

        QuestionResponse mcq = questionService.createQuestion(facultyUser.getId(), new QuestionRequest(
                "Autosave MCQ", "Capital of France?", QuestionType.MCQ,
                "Geo", "Capitals", DifficultyLevel.EASY, new BigDecimal("2.00"), BigDecimal.ZERO,
                "Paris is the capital",
                List.of(new OptionRequest("London", false, 1), new OptionRequest("Paris", true, 2)),
                Set.of("geo")
        ));
        QuestionResponse multi = questionService.createQuestion(facultyUser.getId(), new QuestionRequest(
                "Autosave Multi", "Select prime numbers", QuestionType.MULTI_SELECT,
                "Math", "Numbers", DifficultyLevel.MEDIUM, new BigDecimal("4.00"), BigDecimal.ZERO,
                "2 and 3 are prime",
                List.of(
                        new OptionRequest("2", true, 1),
                        new OptionRequest("3", true, 2),
                        new OptionRequest("4", false, 3)
                ),
                Set.of("math")
        ));
        QuestionResponse tf = questionService.createQuestion(facultyUser.getId(), new QuestionRequest(
                "Autosave TF", "Water boils at 100C at sea level.", QuestionType.TRUE_FALSE,
                "Science", "Physics", DifficultyLevel.EASY, new BigDecimal("2.00"), BigDecimal.ZERO,
                "Standard boiling point",
                List.of(new OptionRequest("True", true, 1), new OptionRequest("False", false, 2)),
                Set.of("science")
        ));

        mcqOptIds = mcq.options().stream().map(o -> o.id()).toList();
        multiOptIds = multi.options().stream().map(o -> o.id()).toList();
        tfOptIds = tf.options().stream().map(o -> o.id()).toList();

        List<TestQuestionRequest> tenQuestions = new java.util.ArrayList<>();
        tenQuestions.add(new TestQuestionRequest(mcq.id(), new BigDecimal("2.00"), BigDecimal.ZERO, 1));
        tenQuestions.add(new TestQuestionRequest(multi.id(), new BigDecimal("4.00"), BigDecimal.ZERO, 2));
        tenQuestions.add(new TestQuestionRequest(tf.id(), new BigDecimal("2.00"), BigDecimal.ZERO, 3));
        for (int i = 4; i <= 10; i++) {
            Long extraId = questionService.createQuestion(facultyUser.getId(), new QuestionRequest(
                    "Autosave Extra Q" + i, "Statement " + i, QuestionType.TRUE_FALSE,
                    "Science", "General", DifficultyLevel.EASY, new BigDecimal("1.00"), BigDecimal.ZERO,
                    null,
                    List.of(new OptionRequest("True", true, 1), new OptionRequest("False", false, 2)),
                    Set.of("science")
            )).id();
            tenQuestions.add(new TestQuestionRequest(extraId, new BigDecimal("1.00"), BigDecimal.ZERO, i));
        }

        Instant now = Instant.now();
        TestDetailResponse test = testService.createTest(facultyUser.getId(), new CreateTestRequest(
                "Autosave & Resume Exam", "Test autosave", "Mixed", null, 30,
                now.minus(5, ChronoUnit.MINUTES), now.plus(2, ChronoUnit.HOURS),
                new BigDecimal("15.00"), new BigDecimal("5.00"),
                false, false, false,
                List.of(new TestSectionRequest("All Questions", null, 1, new BigDecimal("15.00"), tenQuestions))
        ));
        testId = test.id();
        var mapped = test.sections().get(0).questions();
        mcqTqId = mapped.get(0).id();
        multiTqId = mapped.get(1).id();
        tfTqId = mapped.get(2).id();

        testService.publishTest(testId);
        assignmentService.assignTest(testId, facultyUser.getId(),
                new AssignTestRequest(List.of(batch.getId()), null));

        studentToken = login(stu1.getUser().getEmail(), "StuPass123!");
        otherStudentToken = login(stu2.getUser().getEmail(), "StuPass123!");
    }

    @Test
    void saveAutosaveResumeChangeClearValidationAndHistoryWork() throws Exception {
        MvcResult startRes = mockMvc.perform(get("/api/v1/tests/" + testId + "/start")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andReturn();
        Long attemptId = objectMapper.readTree(startRes.getResponse().getContentAsString())
                .path("data").path("attemptId").asLong();

        // 1. Immediate save of MCQ answer
        SaveAnswersRequest immediateMcq = new SaveAnswersRequest(List.of(
                new AnswerSubmissionItem(mcqTqId, List.of(mcqOptIds.get(0)), false)
        ));
        mockMvc.perform(put("/api/v1/attempts/" + attemptId + "/answers")
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(immediateMcq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.savedCount").value(1))
                .andExpect(jsonPath("$.data.answeredCount").value(1))
                .andExpect(jsonPath("$.data.unansweredCount").value(9));

        // 2. Reject invalid option ID and >1 option on MCQ
        mockMvc.perform(put("/api/v1/attempts/" + attemptId + "/answers")
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new SaveAnswersRequest(List.of(
                                new AnswerSubmissionItem(mcqTqId, List.of(multiOptIds.get(0)), false)
                        )))))
                .andExpect(status().isBadRequest());

        mockMvc.perform(put("/api/v1/attempts/" + attemptId + "/answers")
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new SaveAnswersRequest(List.of(
                                new AnswerSubmissionItem(mcqTqId, mcqOptIds, false)
                        )))))
                .andExpect(status().isBadRequest());

        // 3. Batch 30-second autosave: change MCQ, save MULTI_SELECT (2 options), save TRUE_FALSE + mark for review
        SaveAnswersRequest batchAutosave = new SaveAnswersRequest(List.of(
                new AnswerSubmissionItem(mcqTqId, List.of(mcqOptIds.get(1)), false),
                new AnswerSubmissionItem(multiTqId, List.of(multiOptIds.get(0), multiOptIds.get(1)), true),
                new AnswerSubmissionItem(tfTqId, List.of(tfOptIds.get(0)), false)
        ));
        mockMvc.perform(put("/api/v1/attempts/" + attemptId + "/answers")
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(batchAutosave)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.savedCount").value(3))
                .andExpect(jsonPath("$.data.answeredCount").value(3))
                .andExpect(jsonPath("$.data.markedForReviewCount").value(1));

        // Idempotent repeat autosave does not create duplicate attempt_answer rows
        mockMvc.perform(put("/api/v1/attempts/" + attemptId + "/answers")
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(batchAutosave)))
                .andExpect(status().isOk());
        assertThat(answerRepository.findByAttemptId(attemptId)).hasSize(3);

        // 4. Clear TF answer -> answeredCount drops to 2
        mockMvc.perform(put("/api/v1/attempts/" + attemptId + "/answers")
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new SaveAnswersRequest(List.of(
                                new AnswerSubmissionItem(tfTqId, List.of(), null)
                        )))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.answeredCount").value(2))
                .andExpect(jsonPath("$.data.unansweredCount").value(8));

        // 5. IDOR protection on /answers and /resume
        mockMvc.perform(put("/api/v1/attempts/" + attemptId + "/answers")
                        .header("Authorization", "Bearer " + otherStudentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(immediateMcq)))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/attempts/" + attemptId + "/resume")
                        .header("Authorization", "Bearer " + otherStudentToken))
                .andExpect(status().isForbidden());

        // 6. Resume after refresh/disconnect restores answers, review flag, and timer without leaking secrets
        MvcResult resumeRes = mockMvc.perform(get("/api/v1/attempts/" + attemptId + "/resume")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.answeredCount").value(2))
                .andExpect(jsonPath("$.data.markedForReviewCount").value(1))
                .andExpect(jsonPath("$.data.lastSavedAt").isNotEmpty())
                .andExpect(jsonPath("$.data.sections[0].questions[0].selectedOptionIds[0]").value(mcqOptIds.get(1)))
                .andExpect(jsonPath("$.data.sections[0].questions[1].selectedOptionIds.length()").value(2))
                .andExpect(jsonPath("$.data.sections[0].questions[1].markedForReview").value(true))
                .andExpect(jsonPath("$.data.sections[0].questions[2].answered").value(false))
                .andReturn();
        String resumeBody = resumeRes.getResponse().getContentAsString();
        assertThat(resumeBody).doesNotContain("\"correct\"");
        assertThat(resumeBody).doesNotContain("\"explanation\"");

        // 7. Student attempt history
        mockMvc.perform(get("/api/v1/attempts/history")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].attemptId").value(attemptId));

        // 8. Submitted or expired attempts reject answer saves and resume
        Attempt attempt = attemptRepository.findById(attemptId).orElseThrow();
        attempt.setStatus(AttemptStatus.SUBMITTED);
        attempt.setSubmittedAt(Instant.now());
        attemptRepository.save(attempt);

        mockMvc.perform(put("/api/v1/attempts/" + attemptId + "/answers")
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(immediateMcq)))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/v1/attempts/" + attemptId + "/resume")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isBadRequest());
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
