package com.janus.exam.auth.controller;

import com.janus.exam.auth.dto.AuthResponse;
import com.janus.exam.auth.dto.ChangePasswordRequest;
import com.janus.exam.auth.dto.LoginRequest;
import com.janus.exam.auth.dto.RegisterStudentRequest;
import com.janus.exam.auth.dto.RegisterStudentResponse;
import com.janus.exam.auth.dto.ResendOtpRequest;
import com.janus.exam.auth.dto.ResendOtpResponse;
import com.janus.exam.auth.dto.VerifyEmailRequest;
import com.janus.exam.auth.dto.VerifyEmailResponse;
import com.janus.exam.auth.service.AuthService;
import com.janus.exam.common.response.ApiResponse;
import com.janus.exam.security.SecurityUtils;
import com.janus.exam.user.dto.PublicBatchOptionDto;
import com.janus.exam.user.service.BatchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST endpoints for student registration, login, logout, and password changes.
 */
@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Authentication", description = "Registration, JWT login, logout, and password management")
public class AuthController {

    private final AuthService authService;
    private final BatchService batchService;

    public AuthController(AuthService authService, BatchService batchService) {
        this.authService = authService;
        this.batchService = batchService;
    }

    @GetMapping("/batches")
    @SecurityRequirements
    @Operation(summary = "List active batches for student registration", description = "Public read-only endpoint returning active academic cohorts for the student registration dropdown.")
    public ResponseEntity<ApiResponse<List<PublicBatchOptionDto>>> listActiveBatches() {
        return ResponseEntity.ok(ApiResponse.ok(batchService.listActiveBatchOptions()));
    }

    @PostMapping("/register")
    @SecurityRequirements
    @Operation(summary = "Register a new student account", description = "Public endpoint; creates an unverified STUDENT account in an active batch and sends a 6-digit verification OTP to the student's email.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Registration received; OTP email sent"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid input, password mismatch, or inactive batch"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Batch code not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Duplicate email or roll number"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "429", description = "Rate limit exceeded (Retry-After header returned)"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "503", description = "Email service is not configured")
    })
    public ResponseEntity<ApiResponse<RegisterStudentResponse>> register(
            @Valid @RequestBody RegisterStudentRequest request
    ) {
        RegisterStudentResponse response = authService.registerStudent(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(response.message(), response));
    }

    @PostMapping("/verify-email")
    @SecurityRequirements
    @Operation(summary = "Verify email address using a 6-digit OTP", description = "Public endpoint; verifies the OTP, activates the account, and marks the email address verified.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Email verified successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid or expired OTP"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "429", description = "Maximum verification attempts or rate limit exceeded")
    })
    public ResponseEntity<ApiResponse<VerifyEmailResponse>> verifyEmail(
            @Valid @RequestBody VerifyEmailRequest request
    ) {
        VerifyEmailResponse response = authService.verifyEmail(request);
        return ResponseEntity.ok(ApiResponse.ok(response.message(), response));
    }

    @PostMapping("/resend-otp")
    @SecurityRequirements
    @Operation(summary = "Resend a 6-digit verification OTP", description = "Public endpoint; enforces resend cooldown, invalidates prior OTPs, and emails a new 6-digit OTP for unverified accounts.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Resend request processed"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "429", description = "Resend cooldown or rate limit active"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "503", description = "Email service is not configured")
    })
    public ResponseEntity<ApiResponse<ResendOtpResponse>> resendOtp(
            @Valid @RequestBody ResendOtpRequest request
    ) {
        ResendOtpResponse response = authService.resendOtp(request);
        return ResponseEntity.ok(ApiResponse.ok(response.message(), response));
    }

    @PostMapping("/login")
    @SecurityRequirements
    @Operation(summary = "Authenticate user and obtain JWT Bearer token", description = "Public endpoint; returns a signed HMAC-SHA256 JWT without exposing password hashes.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Authentication succeeded"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation error"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Invalid email or password"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "User account is disabled or does not match expected portal role"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "429", description = "Rate limit exceeded")
    })
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.ok("Login successful", response));
    }

    @PostMapping("/logout")
    @Operation(summary = "Invalidate all active JWT tokens for the current user")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Logged out; tokenVersion incremented"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Missing or invalid JWT")
    })
    public ResponseEntity<ApiResponse<Void>> logout() {
        authService.logout(SecurityUtils.getCurrentUserId());
        return ResponseEntity.ok(ApiResponse.ok("Logged out successfully", null));
    }

    @PostMapping("/change-password")
    @Operation(summary = "Change current user's password and invalidate existing tokens")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Password updated and prior JWTs revoked"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Current password incorrect or confirmation mismatch"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Missing or invalid JWT"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "429", description = "Rate limit exceeded")
    })
    public ResponseEntity<ApiResponse<Void>> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        authService.changePassword(SecurityUtils.getCurrentUserId(), request);
        return ResponseEntity.ok(ApiResponse.ok("Password changed successfully. Please login again.", null));
    }
}
