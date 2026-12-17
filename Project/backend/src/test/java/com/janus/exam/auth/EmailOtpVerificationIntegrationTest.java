package com.janus.exam.auth;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.janus.exam.auth.dto.LoginRequest;
import com.janus.exam.auth.dto.RegisterStudentRequest;
import com.janus.exam.auth.dto.ResendOtpRequest;
import com.janus.exam.auth.dto.VerifyEmailRequest;
import com.janus.exam.auth.entity.EmailVerificationOtp;
import com.janus.exam.auth.repository.EmailVerificationOtpRepository;
import com.janus.exam.support.TestDatabaseCleaner;
import com.janus.exam.support.TestMailCapture;
import com.janus.exam.user.dto.AdminVerificationUpdateRequest;
import com.janus.exam.user.dto.CreateAdminRequest;
import com.janus.exam.user.dto.CreateFacultyRequest;
import com.janus.exam.user.entity.AppUser;
import com.janus.exam.user.entity.Batch;
import com.janus.exam.user.entity.Faculty;
import com.janus.exam.user.entity.Role;
import com.janus.exam.user.entity.RoleName;
import com.janus.exam.user.repository.AppUserRepository;
import com.janus.exam.user.repository.BatchRepository;
import com.janus.exam.user.repository.FacultyRepository;
import com.janus.exam.user.repository.RoleRepository;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class EmailOtpVerificationIntegrationTest {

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
    private FacultyRepository facultyRepository;

    @Autowired
    private EmailVerificationOtpRepository otpRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private TestDatabaseCleaner databaseCleaner;

    @Autowired
    private TestMailCapture testMailCapture;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private Batch activeBatch;
    private AppUser adminUser;

    @BeforeEach
    void setUp() {
        databaseCleaner.clearAll();

        Batch batch = new Batch();
        batch.setCode("CSE-2026-OTP");
        batch.setName("CSE OTP Batch");
        batch.setDepartment("Computer Science");
        batch.setAcademicYear("2025-2026");
        batch.setActive(true);
        activeBatch = batchRepository.save(batch);

        Role adminRole = roleRepository.findByName(RoleName.ADMIN).orElseThrow();
        AppUser admin = new AppUser();
        admin.setEmail("admin.otp@exam.local");
        admin.setPasswordHash(passwordEncoder.encode("AdminPass123!"));
        admin.setFullName("OTP Admin");
        admin.setRole(adminRole);
        admin.setEnabled(true);
        admin.setEmailVerified(true);
        admin.setEmailVerifiedAt(Instant.now());
        adminUser = userRepository.save(admin);
    }

    @Test
    void studentRegistrationSendsHashedOtpBlocksUnverifiedLoginAndActivatesAfterVerify() throws Exception {
        // Invalid email format rejected (400)
        RegisterStudentRequest invalidEmailReq = new RegisterStudentRequest(
                "invalid-email-format", "StudentPass123!", "StudentPass123!", "Bad Email", null, "ROLL-01", "CSE-2026-OTP", 6
        );
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidEmailReq)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"));

        // Password mismatch rejected (400)
        RegisterStudentRequest mismatchPassReq = new RegisterStudentRequest(
                "mismatch@exam.local", "StudentPass123!", "DifferentPass123!", "Mismatch User", null, "ROLL-01", "CSE-2026-OTP", 6
        );
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(mismatchPassReq)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Password and confirm password do not match"));

        // Successful registration -> inactive account, hashed OTP stored, HTML email captured, NO JWT
        RegisterStudentRequest validReq = new RegisterStudentRequest(
                "otp.student@exam.local", "StudentPass123!", "StudentPass123!", "OTP Student", null, "ROLL-101", "CSE-2026-OTP", 6
        );
        MvcResult regRes = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.email").value("otp.student@exam.local"))
                .andExpect(jsonPath("$.data.emailVerified").value(false))
                .andExpect(jsonPath("$.data.verificationRequired").value(true))
                .andExpect(jsonPath("$.data.otpExpiresInSeconds").value(300))
                .andReturn();
        assertThat(regRes.getResponse().getContentAsString()).doesNotContain("accessToken");

        // Duplicate email rejected (409)
        RegisterStudentRequest dupReq = new RegisterStudentRequest(
                "otp.student@exam.local", "StudentPass123!", "StudentPass123!", "Dup Student", null, "ROLL-102", "CSE-2026-OTP", 6
        );
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dupReq)))
                .andExpect(status().isConflict());

        // Captured OTP is 6 digits and never leaked plaintext in API response or DB hash
        String rawOtp = testMailCapture.getLastOtpFor("otp.student@exam.local");
        assertThat(rawOtp).matches("^[0-9]{6}$");
        assertThat(regRes.getResponse().getContentAsString()).doesNotContain(rawOtp);

        AppUser unverifiedUser = userRepository.findByEmailIgnoreCase("otp.student@exam.local").orElseThrow();
        assertThat(unverifiedUser.isEnabled()).isFalse();
        assertThat(unverifiedUser.isEmailVerified()).isFalse();

        EmailVerificationOtp otpRecord = otpRepository
                .findTopByUserIdAndConsumedFalseAndInvalidatedFalseOrderByCreatedAtDesc(unverifiedUser.getId())
                .orElseThrow();
        assertThat(otpRecord.getOtpHash()).isNotEqualTo(rawOtp);
        assertThat(passwordEncoder.matches(rawOtp, otpRecord.getOtpHash())).isTrue();

        // Unverified login rejected: wrong password -> 401 (no enumeration), right password -> 403
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("otp.student@exam.local", "WrongPass!", RoleName.STUDENT))))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("otp.student@exam.local", "StudentPass123!", RoleName.STUDENT))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Email verification pending. Please verify your email using the 6-digit OTP before signing in."));

        // Incorrect OTP decrements attempts (400)
        String wrongOtp = rawOtp.equals("000000") ? "111111" : "000000";
        mockMvc.perform(post("/api/v1/auth/verify-email")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new VerifyEmailRequest("otp.student@exam.local", wrongOtp))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid verification OTP. 4 attempt(s) remaining."));

        // Valid OTP verifies account & enables login
        mockMvc.perform(post("/api/v1/auth/verify-email")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new VerifyEmailRequest("otp.student@exam.local", rawOtp))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.emailVerified").value(true))
                .andExpect(jsonPath("$.data.enabled").value(true));

        AppUser verifiedUser = userRepository.findByEmailIgnoreCase("otp.student@exam.local").orElseThrow();
        assertThat(verifiedUser.isEnabled()).isTrue();
        assertThat(verifiedUser.isEmailVerified()).isTrue();
        assertThat(verifiedUser.getEmailVerifiedAt()).isNotNull();

        // Verified student login succeeds (200 + JWT)
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("otp.student@exam.local", "StudentPass123!", RoleName.STUDENT))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.data.user.emailVerified").value(true));
    }

    @Test
    void enforcesOtpExpiryAttemptLimitsResendCooldownAndInvalidatesPreviousOtps() throws Exception {
        RegisterStudentRequest regReq = new RegisterStudentRequest(
                "limits.student@exam.local", "StudentPass123!", "StudentPass123!", "Limit Tester", null, "ROLL-201", "CSE-2026-OTP", 6
        );
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(regReq)))
                .andExpect(status().isCreated());

        AppUser studentUser = userRepository.findByEmailIgnoreCase("limits.student@exam.local").orElseThrow();
        String firstOtp = testMailCapture.getLastOtpFor("limits.student@exam.local");

        // Resend immediately hits 60s cooldown -> 429 with Retry-After header
        mockMvc.perform(post("/api/v1/auth/resend-otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ResendOtpRequest("limits.student@exam.local"))))
                .andExpect(status().isTooManyRequests())
                .andExpect(header().exists("Retry-After"));

        // Backdate first OTP createdAt beyond cooldown to allow resend
        EmailVerificationOtp firstRecord = otpRepository.findTopByUserIdOrderByCreatedAtDesc(studentUser.getId()).orElseThrow();
        jdbcTemplate.update(
                "UPDATE email_verification_otp SET created_at = ? WHERE id = ?",
                Timestamp.from(Instant.now().minusSeconds(120)),
                firstRecord.getId()
        );

        // Resend generates new OTP and invalidates previous OTP
        mockMvc.perform(post("/api/v1/auth/resend-otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ResendOtpRequest("limits.student@exam.local"))))
                .andExpect(status().isOk());

        String secondOtp = testMailCapture.getLastOtpFor("limits.student@exam.local");
        assertThat(secondOtp).matches("^[0-9]{6}$");

        EmailVerificationOtp reloadedFirst = otpRepository.findById(firstRecord.getId()).orElseThrow();
        assertThat(reloadedFirst.isInvalidated()).isTrue();

        if (!firstOtp.equals(secondOtp)) {
            mockMvc.perform(post("/api/v1/auth/verify-email")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(new VerifyEmailRequest("limits.student@exam.local", firstOtp))))
                    .andExpect(status().isBadRequest());
        }

        // Backdate second OTP past expiresAt -> expired OTP rejected
        EmailVerificationOtp secondRecord = otpRepository
                .findTopByUserIdAndConsumedFalseAndInvalidatedFalseOrderByCreatedAtDesc(studentUser.getId())
                .orElseThrow();
        jdbcTemplate.update(
                "UPDATE email_verification_otp SET created_at = ?, expires_at = ? WHERE id = ?",
                Timestamp.from(Instant.now().minusSeconds(400)),
                Timestamp.from(Instant.now().minus(1, ChronoUnit.MINUTES)),
                secondRecord.getId()
        );

        mockMvc.perform(post("/api/v1/auth/verify-email")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new VerifyEmailRequest("limits.student@exam.local", secondOtp))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Verification OTP has expired. Please request a new OTP."));

        // Request 3rd OTP -> test brute-force attempt limit (5 failed attempts lock OTP cleanly)
        mockMvc.perform(post("/api/v1/auth/resend-otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ResendOtpRequest("limits.student@exam.local"))))
                .andExpect(status().isOk());

        String thirdOtp = testMailCapture.getLastOtpFor("limits.student@exam.local");
        String wrongOtp = thirdOtp.equals("000000") ? "999999" : "000000";

        for (int attempt = 1; attempt <= 4; attempt++) {
            mockMvc.perform(post("/api/v1/auth/verify-email")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(new VerifyEmailRequest("limits.student@exam.local", wrongOtp))))
                    .andExpect(status().isBadRequest());
        }
        // 5th failed attempt hits maxAttempts -> 429 and invalidates OTP even across TX rollback boundary
        mockMvc.perform(post("/api/v1/auth/verify-email")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new VerifyEmailRequest("limits.student@exam.local", wrongOtp))))
                .andExpect(status().isTooManyRequests());

        // Subsequent correct OTP cannot bypass exhausted OTP
        mockMvc.perform(post("/api/v1/auth/verify-email")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new VerifyEmailRequest("limits.student@exam.local", thirdOtp))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void facultyVerificationAdminPreservationAndAdminEndpointAuthorizationWork() throws Exception {
        String adminToken = loginAndExtractToken("admin.otp@exam.local", "AdminPass123!", RoleName.ADMIN);

        // Admin creates another Admin -> immediately verified and can sign in without OTP lockout
        CreateAdminRequest adminReq = new CreateAdminRequest("second.admin@exam.local", "AdminPass123!", "Second Admin", null);
        mockMvc.perform(post("/api/v1/admin/users/admins")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(adminReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.emailVerified").value(true));

        loginAndExtractToken("second.admin@exam.local", "AdminPass123!", RoleName.ADMIN);

        // Admin cannot revoke their own or another Admin's verification status
        mockMvc.perform(patch("/api/v1/admin/users/" + adminUser.getId() + "/verification")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AdminVerificationUpdateRequest(false))))
                .andExpect(status().isBadRequest());

        // Admin creates Faculty -> sends verification email, blocks unverified login
        CreateFacultyRequest facReq = new CreateFacultyRequest(
                "new.faculty@exam.local", "FacPass123!", "Prof. Jane", null, "FAC-OTP-01", "CSE", "Associate Prof"
        );
        MvcResult facCreateRes = mockMvc.perform(post("/api/v1/admin/users/faculty")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(facReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.emailVerified").value(false))
                .andReturn();
        Long newFacultyId = objectMapper.readTree(facCreateRes.getResponse().getContentAsString()).path("data").path("id").asLong();

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("new.faculty@exam.local", "FacPass123!", RoleName.FACULTY))))
                .andExpect(status().isForbidden());

        // Admin checks verification status & resends OTP after cooldown
        mockMvc.perform(get("/api/v1/admin/users/" + newFacultyId + "/verification")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.emailVerified").value(false))
                .andExpect(jsonPath("$.data.hasActiveOtp").value(true));

        EmailVerificationOtp facOtpRow = otpRepository.findTopByUserIdOrderByCreatedAtDesc(newFacultyId).orElseThrow();
        jdbcTemplate.update(
                "UPDATE email_verification_otp SET created_at = ? WHERE id = ?",
                Timestamp.from(Instant.now().minusSeconds(120)),
                facOtpRow.getId()
        );

        mockMvc.perform(post("/api/v1/admin/users/" + newFacultyId + "/verification/resend")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.hasActiveOtp").value(true));

        String facOtp = testMailCapture.getLastOtpFor("new.faculty@exam.local");
        mockMvc.perform(post("/api/v1/auth/verify-email")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new VerifyEmailRequest("new.faculty@exam.local", facOtp))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.role").value("FACULTY"))
                .andExpect(jsonPath("$.data.emailVerified").value(true));

        String facultyToken = loginAndExtractToken("new.faculty@exam.local", "FacPass123!", RoleName.FACULTY);

        // Unauthorized non-admin users cannot access Admin verification endpoints (403) or unauthenticated (401)
        mockMvc.perform(get("/api/v1/admin/users/" + newFacultyId + "/verification"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/admin/users/" + newFacultyId + "/verification")
                        .header("Authorization", "Bearer " + facultyToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/v1/admin/users/" + newFacultyId + "/verification/resend")
                        .header("Authorization", "Bearer " + facultyToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(patch("/api/v1/admin/users/" + newFacultyId + "/verification")
                        .header("Authorization", "Bearer " + facultyToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AdminVerificationUpdateRequest(true))))
                .andExpect(status().isForbidden());

        // Existing pre-migration institutional faculty account can be safely verified by Admin control
        Role facultyRole = roleRepository.findByName(RoleName.FACULTY).orElseThrow();
        AppUser legacyFacUser = new AppUser();
        legacyFacUser.setEmail("legacy.faculty@exam.local");
        legacyFacUser.setPasswordHash(passwordEncoder.encode("LegacyPass123!"));
        legacyFacUser.setFullName("Legacy Faculty");
        legacyFacUser.setRole(facultyRole);
        legacyFacUser.setEnabled(true);
        legacyFacUser.setEmailVerified(false);
        legacyFacUser = userRepository.save(legacyFacUser);

        Faculty legacyProfile = new Faculty();
        legacyProfile.setUser(legacyFacUser);
        legacyProfile.setEmployeeCode("FAC-LEG-01");
        legacyProfile.setDepartment("CSE");
        facultyRepository.save(legacyProfile);

        // Blocked before Admin or OTP verification
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("legacy.faculty@exam.local", "LegacyPass123!", RoleName.FACULTY))))
                .andExpect(status().isForbidden());

        // Admin verifies existing institutional account explicitly
        mockMvc.perform(patch("/api/v1/admin/users/" + legacyFacUser.getId() + "/verification")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AdminVerificationUpdateRequest(true))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.emailVerified").value(true));

        loginAndExtractToken("legacy.faculty@exam.local", "LegacyPass123!", RoleName.FACULTY);
    }

    private String loginAndExtractToken(String email, String password, RoleName portalRole) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest(email, password, portalRole))))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
        return root.path("data").path("accessToken").asText();
    }
}
