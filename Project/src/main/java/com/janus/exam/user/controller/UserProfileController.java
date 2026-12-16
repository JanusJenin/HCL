package com.janus.exam.user.controller;

import com.janus.exam.common.response.ApiResponse;
import com.janus.exam.security.SecurityUtils;
import com.janus.exam.user.dto.PagedResponse;
import com.janus.exam.user.dto.UpdateProfileRequest;
import com.janus.exam.user.dto.UserProfileResponse;
import com.janus.exam.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Self-service user profile endpoints and authorized directory queries.
 */
@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "Users & Profile", description = "Self-service user profile and authorized student/faculty lookup")
public class UserProfileController {

    private final UserService userService;

    public UserProfileController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    @Operation(summary = "Get current authenticated user's profile")
    public ResponseEntity<ApiResponse<UserProfileResponse>> getMyProfile() {
        UserProfileResponse profile = userService.getMyProfile(SecurityUtils.getCurrentUserId());
        return ResponseEntity.ok(ApiResponse.ok(profile));
    }

    @PutMapping("/me")
    @Operation(summary = "Update current authenticated user's profile")
    public ResponseEntity<ApiResponse<UserProfileResponse>> updateMyProfile(
            @Valid @RequestBody UpdateProfileRequest request
    ) {
        UserProfileResponse updated = userService.updateMyProfile(SecurityUtils.getCurrentUserId(), request);
        return ResponseEntity.ok(ApiResponse.ok("Profile updated successfully", updated));
    }

    @GetMapping("/students")
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY')")
    @Operation(summary = "List student accounts (Admin and Faculty only)")
    public ResponseEntity<ApiResponse<PagedResponse<UserProfileResponse>>> listStudents(
            @RequestParam(required = false) Long batchId,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return ResponseEntity.ok(ApiResponse.ok(userService.listStudents(batchId, pageable)));
    }

    @GetMapping("/faculty")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "List faculty accounts (Admin only)")
    public ResponseEntity<ApiResponse<PagedResponse<UserProfileResponse>>> listFaculty(
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return ResponseEntity.ok(ApiResponse.ok(userService.listFaculty(pageable)));
    }
}
