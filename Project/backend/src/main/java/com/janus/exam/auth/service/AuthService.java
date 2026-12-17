package com.janus.exam.auth.service;

import com.janus.exam.auth.dto.AuthResponse;
import com.janus.exam.auth.dto.ChangePasswordRequest;
import com.janus.exam.auth.dto.LoginRequest;
import com.janus.exam.auth.dto.RegisterStudentRequest;
import com.janus.exam.auth.dto.RegisterStudentResponse;
import com.janus.exam.auth.dto.ResendOtpRequest;
import com.janus.exam.auth.dto.ResendOtpResponse;
import com.janus.exam.auth.dto.VerifyEmailRequest;
import com.janus.exam.auth.dto.VerifyEmailResponse;

/**
 * Contract for student registration, email OTP verification, login, logout, and password management.
 */
public interface AuthService {

    RegisterStudentResponse registerStudent(RegisterStudentRequest request);

    VerifyEmailResponse verifyEmail(VerifyEmailRequest request);

    ResendOtpResponse resendOtp(ResendOtpRequest request);

    AuthResponse login(LoginRequest request);

    void logout(Long currentUserId);

    void changePassword(Long currentUserId, ChangePasswordRequest request);
}
