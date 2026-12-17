package com.janus.exam.auth.service;

import com.janus.exam.auth.dto.AuthResponse;
import com.janus.exam.auth.dto.ChangePasswordRequest;
import com.janus.exam.auth.dto.LoginRequest;
import com.janus.exam.auth.dto.RegisterStudentRequest;

/**
 * Service contract for registration, login, logout, and password changes.
 */
public interface AuthService {

    AuthResponse registerStudent(RegisterStudentRequest request);

    AuthResponse login(LoginRequest request);

    void logout(Long currentUserId);

    void changePassword(Long currentUserId, ChangePasswordRequest request);
}
