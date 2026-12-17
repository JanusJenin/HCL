package com.janus.exam.user.service;

import com.janus.exam.user.dto.AdminResetPasswordRequest;
import com.janus.exam.user.dto.AdminUpdateUserRequest;
import com.janus.exam.user.dto.CreateAdminRequest;
import com.janus.exam.user.dto.CreateFacultyRequest;
import com.janus.exam.user.dto.CreateStudentRequest;
import com.janus.exam.user.dto.PagedResponse;
import com.janus.exam.user.dto.UpdateProfileRequest;
import com.janus.exam.user.dto.UserProfileResponse;
import com.janus.exam.user.entity.RoleName;
import org.springframework.data.domain.Pageable;

/**
 * Service contract for user profile operations and admin account management.
 */
public interface UserService {

    UserProfileResponse getMyProfile(Long currentUserId);

    UserProfileResponse updateMyProfile(Long currentUserId, UpdateProfileRequest request);

    PagedResponse<UserProfileResponse> searchUsers(RoleName role, Boolean enabled, String search, Pageable pageable);

    UserProfileResponse getUserById(Long userId);

    UserProfileResponse createAdmin(CreateAdminRequest request);

    UserProfileResponse createFaculty(CreateFacultyRequest request);

    UserProfileResponse createStudent(CreateStudentRequest request);

    UserProfileResponse updateUserByAdmin(Long userId, AdminUpdateUserRequest request);

    UserProfileResponse updateUserStatus(Long targetUserId, Long currentAdminId, boolean enabled);

    void resetUserPasswordByAdmin(Long targetUserId, AdminResetPasswordRequest request);

    PagedResponse<UserProfileResponse> listStudents(Long batchId, Pageable pageable);

    PagedResponse<UserProfileResponse> listFaculty(Pageable pageable);
}
