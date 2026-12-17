package com.janus.exam.auth;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.janus.exam.auth.dto.ChangePasswordRequest;
import com.janus.exam.auth.dto.LoginRequest;
import com.janus.exam.auth.dto.RegisterStudentRequest;
import com.janus.exam.auth.dto.VerifyEmailRequest;
import com.janus.exam.support.TestDatabaseCleaner;
import com.janus.exam.support.TestMailCapture;
import com.janus.exam.user.dto.AdminResetPasswordRequest;
import com.janus.exam.user.dto.AdminUpdateUserRequest;
import com.janus.exam.user.dto.BatchRequest;
import com.janus.exam.user.dto.CreateFacultyRequest;
import com.janus.exam.user.dto.CreateStudentRequest;
import com.janus.exam.user.dto.UpdateProfileRequest;
import com.janus.exam.user.dto.UpdateUserStatusRequest;
import com.janus.exam.user.entity.AppUser;
import com.janus.exam.user.entity.Batch;
import com.janus.exam.user.entity.Role;
import com.janus.exam.user.entity.RoleName;
import com.janus.exam.user.repository.AppUserRepository;
import com.janus.exam.user.repository.BatchRepository;
import com.janus.exam.user.repository.FacultyRepository;
import com.janus.exam.user.repository.RoleRepository;
import com.janus.exam.user.repository.StudentRepository;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthAndUserIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AppUserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private BatchRepository batchRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private FacultyRepository facultyRepository;

    @Autowired
    private TestDatabaseCleaner databaseCleaner;

    @Autowired
    private TestMailCapture testMailCapture;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private Batch defaultBatch;
    private AppUser adminUser;

    @BeforeEach
    void setUp() {
        databaseCleaner.clearAll();

        Batch batch = new Batch();
        batch.setCode("CSE-2026-A");
        batch.setName("CSE 2026 Section A");
        batch.setDepartment("Computer Science");
        batch.setAcademicYear("2025-2026");
        batch.setActive(true);
        defaultBatch = batchRepository.save(batch);

        Role adminRole = roleRepository.findByName(RoleName.ADMIN).orElseThrow();
        AppUser admin = new AppUser();
        admin.setEmail("admin@exam.local");
        admin.setPasswordHash(passwordEncoder.encode("AdminPass123!"));
        admin.setFullName("System Admin");
        admin.setRole(adminRole);
        admin.setEnabled(true);
        admin.setEmailVerified(true);
        adminUser = userRepository.save(admin);
    }

    @Test
    void studentRegistrationHashesPasswordAndRejectsDuplicateEmail() throws Exception {
        RegisterStudentRequest request = new RegisterStudentRequest(
                "alice@exam.local",
                "StudentPass123!",
                "StudentPass123!",
                "Alice Student",
                "9876543210",
                "CSE001",
                "CSE-2026-A",
                6
        );

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.emailVerified").value(false))
                .andExpect(jsonPath("$.data.verificationRequired").value(true))
                .andExpect(jsonPath("$.data.accessToken").doesNotExist())
                .andExpect(jsonPath("$.data.role").value("STUDENT"));

        AppUser saved = userRepository.findByEmailIgnoreCase("alice@exam.local").orElseThrow();
        assertThat(saved.isEnabled()).isFalse();
        assertThat(saved.isEmailVerified()).isFalse();
        assertThat(saved.getPasswordHash()).isNotEqualTo("StudentPass123!");
        assertThat(passwordEncoder.matches("StudentPass123!", saved.getPasswordHash())).isTrue();

        // Duplicate email must be rejected with 409 Conflict
        RegisterStudentRequest duplicate = new RegisterStudentRequest(
                "alice@exam.local",
                "StudentPass123!",
                "StudentPass123!",
                "Alice Duplicate",
                null,
                "CSE002",
                "CSE-2026-A",
                6
        );
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(duplicate)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void loginLogoutChangePasswordAndProfileFlowWorks() throws Exception {
        registerSampleStudent("bob@exam.local", "BobPass123!", "CSE010");

        // Invalid password returns 401
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("bob@exam.local", "WrongPass"))))
                .andExpect(status().isUnauthorized());

        // Access protected endpoint without token returns 401
        mockMvc.perform(get("/api/v1/users/me"))
                .andExpect(status().isUnauthorized());

        // Valid login returns JWT
        String token = loginAndExtractToken("bob@exam.local", "BobPass123!");

        // Profile retrieval and update
        mockMvc.perform(get("/api/v1/users/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.email").value("bob@exam.local"))
                .andExpect(jsonPath("$.data.studentProfile.rollNumber").value("CSE010"));

        mockMvc.perform(put("/api/v1/users/me")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UpdateProfileRequest("Bob Updated", "9998887776"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.fullName").value("Bob Updated"));

        // Logout invalidates token immediately
        mockMvc.perform(post("/api/v1/auth/logout")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/users/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());

        // Login again and change password
        String freshToken = loginAndExtractToken("bob@exam.local", "BobPass123!");
        mockMvc.perform(post("/api/v1/auth/change-password")
                        .header("Authorization", "Bearer " + freshToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ChangePasswordRequest("BobPass123!", "BobNewPass456!"))))
                .andExpect(status().isOk());

        // Token issued before password change is rejected
        mockMvc.perform(get("/api/v1/users/me")
                        .header("Authorization", "Bearer " + freshToken))
                .andExpect(status().isUnauthorized());

        // Old password fails, new password succeeds
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("bob@exam.local", "BobPass123!"))))
                .andExpect(status().isUnauthorized());

        loginAndExtractToken("bob@exam.local", "BobNewPass456!");
    }

    @Test
    void roleBasedAuthorizationAndAdminUserAndBatchManagementWork() throws Exception {
        String adminToken = loginAndExtractToken("admin@exam.local", "AdminPass123!");
        String studentToken = registerSampleStudent("stud@exam.local", "StudPass123!", "CSE020");

        // Admin creates a new batch
        BatchRequest batchRequest = new BatchRequest("ECE-2026-A", "ECE 2026 A", "ECE", "2025-2026", true);
        MvcResult batchResult = mockMvc.perform(post("/api/v1/batches")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(batchRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.code").value("ECE-2026-A"))
                .andReturn();
        Long newBatchId = objectMapper.readTree(batchResult.getResponse().getContentAsString())
                .path("data").path("id").asLong();

        // Admin creates faculty (initially pending email verification)
        CreateFacultyRequest facultyReq = new CreateFacultyRequest(
                "prof@exam.local", "ProfPass123!", "Dr. Priya", "9000011111", "FAC-101", "CSE", "Associate Professor"
        );
        MvcResult facultyResult = mockMvc.perform(post("/api/v1/admin/users/faculty")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(facultyReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.role").value("FACULTY"))
                .andExpect(jsonPath("$.data.emailVerified").value(false))
                .andExpect(jsonPath("$.data.facultyProfile.employeeCode").value("FAC-101"))
                .andReturn();
        Long facultyUserId = objectMapper.readTree(facultyResult.getResponse().getContentAsString())
                .path("data").path("id").asLong();

        // Verify faculty email via captured OTP before first login
        String facultyOtp = testMailCapture.getLastOtpFor("prof@exam.local");
        assertThat(facultyOtp).matches("^[0-9]{6}$");
        mockMvc.perform(post("/api/v1/auth/verify-email")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new VerifyEmailRequest("prof@exam.local", facultyOtp))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.emailVerified").value(true));

        // Admin creates student in new batch
        CreateStudentRequest studentReq = new CreateStudentRequest(
                "kiran@exam.local", "KiranPass123!", "Kiran", null, "ECE001", newBatchId, 4
        );
        mockMvc.perform(post("/api/v1/admin/users/students")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(studentReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.studentProfile.batchCode").value("ECE-2026-A"));

        String facultyToken = loginAndExtractToken("prof@exam.local", "ProfPass123!");

        // Portal role validation: accounts can only log in through their matching portal role
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("admin@exam.local", "AdminPass123!", RoleName.ADMIN))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.user.role").value("ADMIN"));
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("admin@exam.local", "AdminPass123!", RoleName.FACULTY))))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("prof@exam.local", "ProfPass123!", RoleName.FACULTY))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.user.role").value("FACULTY"));
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("prof@exam.local", "ProfPass123!", RoleName.ADMIN))))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("kiran@exam.local", "KiranPass123!", RoleName.STUDENT))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.user.role").value("STUDENT"));
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("kiran@exam.local", "KiranPass123!", RoleName.FACULTY))))
                .andExpect(status().isForbidden());

        // Student forbidden on admin and batch endpoints
        mockMvc.perform(get("/api/v1/admin/users")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/batches")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isForbidden());

        // Faculty can view batches and students, but cannot access admin user endpoints or create batches
        mockMvc.perform(get("/api/v1/batches")
                        .header("Authorization", "Bearer " + facultyToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items.length()").value(2));
        mockMvc.perform(get("/api/v1/users/students")
                        .header("Authorization", "Bearer " + facultyToken))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/admin/users")
                        .header("Authorization", "Bearer " + facultyToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/v1/batches")
                        .header("Authorization", "Bearer " + facultyToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new BatchRequest("MECH-26", "Mech", "MECH", "2025-2026", true))))
                .andExpect(status().isForbidden());

        // Admin updates faculty details, resets password (revoking prior tokens), and disables account
        mockMvc.perform(put("/api/v1/admin/users/" + facultyUserId)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new AdminUpdateUserRequest("Dr. Priya Updated", null, null, null, "AI & DS", "Professor"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.facultyProfile.designation").value("Professor"));

        // Non-admin cannot reset another user's password -> 403
        mockMvc.perform(patch("/api/v1/admin/users/" + facultyUserId + "/password")
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new AdminResetPasswordRequest("NewFacultyPass123!", "NewFacultyPass123!"))))
                .andExpect(status().isForbidden());

        // Mismatched confirmation rejected -> 400
        mockMvc.perform(patch("/api/v1/admin/users/" + facultyUserId + "/password")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new AdminResetPasswordRequest("NewFacultyPass123!", "MismatchPass123!"))))
                .andExpect(status().isBadRequest());

        // Admin resets faculty password -> old token invalidated (401), new password logs in cleanly (200)
        mockMvc.perform(patch("/api/v1/admin/users/" + facultyUserId + "/password")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new AdminResetPasswordRequest("ResetFacultyPass123!", "ResetFacultyPass123!"))))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/users/me")
                        .header("Authorization", "Bearer " + facultyToken))
                .andExpect(status().isUnauthorized());

        facultyToken = loginAndExtractToken("prof@exam.local", "ResetFacultyPass123!");

        mockMvc.perform(patch("/api/v1/admin/users/" + facultyUserId + "/status")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UpdateUserStatusRequest(false))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.enabled").value(false));

        // Disabled faculty's token is rejected and login is blocked
        mockMvc.perform(get("/api/v1/users/me")
                        .header("Authorization", "Bearer " + facultyToken))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("prof@exam.local", "ResetFacultyPass123!"))))
                .andExpect(status().isForbidden());

        // Admin cannot disable their own account
        mockMvc.perform(patch("/api/v1/admin/users/" + adminUser.getId() + "/status")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UpdateUserStatusRequest(false))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void studentRegistrationEnforcesExistingActiveBatchAndHandlesCaseAndWhitespace() throws Exception {
        String adminToken = loginAndExtractToken("admin@exam.local", "AdminPass123!");

        // 1. Missing batch returns 404 Batch not found
        RegisterStudentRequest missingBatchReq = new RegisterStudentRequest(
                "missing.eie@exam.local", "StudentPass123!", "StudentPass123!", "EIE Candidate", null, "EIE-001", "EIE-2026-A", 6
        );
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(missingBatchReq)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Batch not found: EIE-2026-A"));

        // 2. Admin creates inactive batch with lowercase/padded code -> normalized to uppercase EIE-2026-A
        BatchRequest inactiveCreate = new BatchRequest("  eie-2026-a  ", "EIE 2026 A", "EIE", "2026-2027", false);
        MvcResult createdRes = mockMvc.perform(post("/api/v1/batches")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inactiveCreate)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.code").value("EIE-2026-A"))
                .andExpect(jsonPath("$.data.active").value(false))
                .andReturn();
        Long eieBatchId = objectMapper.readTree(createdRes.getResponse().getContentAsString())
                .path("data").path("id").asLong();

        // Admin views batch by ID
        mockMvc.perform(get("/api/v1/batches/" + eieBatchId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.code").value("EIE-2026-A"));

        // Inactive batch is excluded from public registration batch dropdown
        mockMvc.perform(get("/api/v1/auth/batches"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[?(@.code=='EIE-2026-A')]").isEmpty());

        // Inactive batch is rejected during registration (400 Bad Request)
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(missingBatchReq)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Cannot register into an inactive batch"));

        // 3. Admin updates and activates batch
        BatchRequest activateReq = new BatchRequest("EIE-2026-A", "EIE 2026 Section A", "EIE", "2026-2027", true);
        mockMvc.perform(put("/api/v1/batches/" + eieBatchId)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(activateReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.active").value(true));

        // Activated batch now appears automatically in public registration dropdown
        mockMvc.perform(get("/api/v1/auth/batches"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[?(@.code=='EIE-2026-A')].name").value("EIE 2026 Section A"));

        // 4. Registration succeeds case-insensitively with leading/trailing whitespace and sends OTP
        RegisterStudentRequest validMixedCaseReq = new RegisterStudentRequest(
                "valid.eie@exam.local", "StudentPass123!", "StudentPass123!", "EIE Candidate", null, "EIE-001", "  eie-2026-a  ", 6
        );
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validMixedCaseReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.role").value("STUDENT"))
                .andExpect(jsonPath("$.data.verificationRequired").value(true));
    }

    private String registerSampleStudent(String email, String password, String rollNumber) throws Exception {
        RegisterStudentRequest request = new RegisterStudentRequest(
                email, password, password, "Sample Student", null, rollNumber, defaultBatch.getCode(), 5
        );
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());
        String otp = testMailCapture.getLastOtpFor(email);
        mockMvc.perform(post("/api/v1/auth/verify-email")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new VerifyEmailRequest(email, otp))))
                .andExpect(status().isOk());
        return loginAndExtractToken(email, password);
    }

    private String loginAndExtractToken(String email, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest(email, password))))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
        return root.path("data").path("accessToken").asText();
    }
}
