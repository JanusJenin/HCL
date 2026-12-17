package com.janus.exam.auth.service;

import com.janus.exam.auth.entity.EmailVerificationOtp;
import com.janus.exam.auth.repository.EmailVerificationOtpRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Persists OTP verification attempt increments and invalidations in an isolated transaction
 * so brute-force attempts are never rolled back when validation exceptions are thrown.
 */
@Component
public class OtpAttemptRecorder {

    private final EmailVerificationOtpRepository otpRepository;

    public OtpAttemptRecorder(EmailVerificationOtpRepository otpRepository) {
        this.otpRepository = otpRepository;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public int recordFailedAttempt(Long otpId) {
        EmailVerificationOtp otp = otpRepository.findById(otpId).orElse(null);
        if (otp == null) {
            return 0;
        }
        int nextAttempts = otp.getAttempts() + 1;
        otp.setAttempts(nextAttempts);
        if (nextAttempts >= otp.getMaxAttempts()) {
            otp.setInvalidated(true);
        }
        otpRepository.save(otp);
        return Math.max(0, otp.getMaxAttempts() - nextAttempts);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void markInvalidated(Long otpId) {
        otpRepository.findById(otpId).ifPresent(otp -> {
            otp.setInvalidated(true);
            otpRepository.save(otp);
        });
    }
}
