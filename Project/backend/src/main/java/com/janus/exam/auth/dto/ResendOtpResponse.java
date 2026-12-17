package com.janus.exam.auth.dto;

/**
 * Response returned after requesting a verification OTP resend.
 */
public record ResendOtpResponse(
        String email,
        long otpExpiresInSeconds,
        long resendCooldownSeconds,
        String message
) {
}
