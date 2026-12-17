package com.janus.exam.user.controller;

import com.janus.exam.auth.service.EmailVerificationService;
import com.janus.exam.common.response.ApiResponse;
import com.janus.exam.security.SecurityUtils;
import com.janus.exam.user.dto.AdminResetPasswordRequest;
import com.janus.exam.user.dto.AdminUpdateUserRequest;
import com.janus.exam.user.dto.AdminVerificationUpdateRequest;
import com.janus.exam.user.dto.CreateAdminRequest;
import com.janus.exam.user.dto.CreateFacultyRequest;
import com.janus.exam.user.dto.CreateStudentRequest;
import com.janus.exam.user.dto.PagedResponse;
import com.janus.exam.user.dto.UpdateUserStatusRequest;
import com.janus.exam.user.dto.UserProfileResponse;
import com.janus.exam.user.dto.UserVerificationStatusResponse;
import com.janus.exam.user.entity.RoleName;
import com.janus.exam.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Administrative REST endpoints for managing user accounts across all roles.
 */
@RestController
@RequestMapping("/api/v1/admin/users")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin User Management", description = "Admin-only user provisioning, updates, and account status")
public class AdminUserController {

    private final UserService userService;
    private final EmailVerificationService emailVerificationService;

    public AdminUserController(UserService userService, EmailVerificationService emailVerificationService) {
        this.userService = userService;
        this.emailVerificationService = emailVerificationService;
    }

    @GetMapping
    @Operation(summary = "Search and list users with optional role, status, and text filters")
    public ResponseEntity<ApiResponse<PagedResponse<UserProfileResponse>>> searchUsers(
            @RequestParam(required = false) RoleName role,
            @RequestParam(required = false) Boolean enabled,
            @RequestParam(required = false) String search,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return ResponseEntity.ok(ApiResponse.ok(userService.searchUsers(role, enabled, search, pageable)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a user account by ID")
    public ResponseEntity<ApiResponse<UserProfileResponse>> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(userService.getUserById(id)));
    }

    @PostMapping("/admins")
    @Operation(summary = "Create an administrator account")
    public ResponseEntity<ApiResponse<UserProfileResponse>> createAdmin(
            @Valid @RequestBody CreateAdminRequest request
    ) {
        UserProfileResponse created = userService.createAdmin(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Admin account created", created));
    }

    @PostMapping("/faculty")
    @Operation(summary = "Create a faculty account and profile")
    public ResponseEntity<ApiResponse<UserProfileResponse>> createFaculty(
            @Valid @RequestBody CreateFacultyRequest request
    ) {
        UserProfileResponse created = userService.createFaculty(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Faculty account created", created));
    }

    @PostMapping("/students")
    @Operation(summary = "Create a student account and profile")
    public ResponseEntity<ApiResponse<UserProfileResponse>> createStudent(
            @Valid @RequestBody CreateStudentRequest request
    ) {
        UserProfileResponse created = userService.createStudent(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Student account created", created));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update user account and role-specific profile details")
    public ResponseEntity<ApiResponse<UserProfileResponse>> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody AdminUpdateUserRequest request
    ) {
        UserProfileResponse updated = userService.updateUserByAdmin(id, request);
        return ResponseEntity.ok(ApiResponse.ok("User updated successfully", updated));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Enable or disable a user account")
    public ResponseEntity<ApiResponse<UserProfileResponse>> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserStatusRequest request
    ) {
        UserProfileResponse updated = userService.updateUserStatus(
                id,
                SecurityUtils.getCurrentUserId(),
                request.enabled()
        );
        return ResponseEntity.ok(ApiResponse.ok("User status updated", updated));
    }

    @PatchMapping("/{id}/password")
    @Operation(summary = "Reset a user account password and revoke existing JWT sessions")
    public ResponseEntity<ApiResponse<Void>> resetPassword(
            @PathVariable Long id,
            @Valid @RequestBody AdminResetPasswordRequest request
    ) {
        userService.resetUserPasswordByAdmin(id, request);
        return ResponseEntity.ok(ApiResponse.ok("User password reset successfully", null));
    }

    @GetMapping("/{id}/verification")
    @Operation(summary = "Check email verification status and active OTP metadata for a user")
    public ResponseEntity<ApiResponse<UserVerificationStatusResponse>> getVerificationStatus(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(emailVerificationService.getStatusForUser(id)));
    }

    @PostMapping("/{id}/verification/resend")
    @Operation(summary = "Send or resend verification OTP email to a pending Faculty or Student account")
    public ResponseEntity<ApiResponse<UserVerificationStatusResponse>> resendVerificationEmail(@PathVariable Long id) {
        UserVerificationStatusResponse status = emailVerificationService.resendByAdmin(id);
        return ResponseEntity.ok(ApiResponse.ok("Verification email sent to " + status.email(), status));
    }

    @PatchMapping("/{id}/verification")
    @Operation(summary = "Explicitly verify or revoke email verification status for a user under Admin control")
    public ResponseEntity<ApiResponse<UserVerificationStatusResponse>> updateVerificationStatus(
            @PathVariable Long id,
            @Valid @RequestBody AdminVerificationUpdateRequest request
    ) {
        UserVerificationStatusResponse status = emailVerificationService.updateVerificationByAdmin(
                id,
                SecurityUtils.getCurrentUserId(),
                request.verified()
        );
        return ResponseEntity.ok(ApiResponse.ok("User verification status updated", status));
    }
}
