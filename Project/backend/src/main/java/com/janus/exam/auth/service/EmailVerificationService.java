package com.janus.exam.auth.service;

import com.janus.exam.auth.dto.ResendOtpResponse;
import com.janus.exam.auth.dto.VerifyEmailResponse;
import com.janus.exam.auth.entity.VerificationPurpose;
import com.janus.exam.user.dto.UserVerificationStatusResponse;
import com.janus.exam.user.entity.AppUser;

/**
 * Coordinates 6-digit OTP generation, BCrypt hashing, expiry/attempt enforcement, cooldowns, and verification status.
 */
public interface EmailVerificationService {

    void issueAndSendOtp(AppUser user, VerificationPurpose purpose, boolean enforceCooldown);

    VerifyEmailResponse verifyOtp(String email, String otp);

    ResendOtpResponse resendOtpForEmail(String email);

    UserVerificationStatusResponse getStatusForUser(Long userId);

    UserVerificationStatusResponse resendByAdmin(Long userId);

    UserVerificationStatusResponse updateVerificationByAdmin(Long userId, Long currentAdminId, boolean verified);

    long getOtpExpirySeconds();

    long getResendCooldownSeconds();
}
