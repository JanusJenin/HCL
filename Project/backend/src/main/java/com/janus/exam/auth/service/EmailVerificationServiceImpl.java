package com.janus.exam.auth.service;

import com.janus.exam.auth.dto.ResendOtpResponse;
import com.janus.exam.auth.dto.VerifyEmailResponse;
import com.janus.exam.auth.entity.EmailVerificationOtp;
import com.janus.exam.auth.entity.VerificationPurpose;
import com.janus.exam.auth.repository.EmailVerificationOtpRepository;
import com.janus.exam.common.exception.BadRequestException;
import com.janus.exam.common.exception.ResourceNotFoundException;
import com.janus.exam.common.exception.TooManyRequestsException;
import com.janus.exam.user.dto.UserVerificationStatusResponse;
import com.janus.exam.user.entity.AppUser;
import com.janus.exam.user.entity.RoleName;
import com.janus.exam.user.repository.AppUserRepository;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implements secure 6-digit OTP generation, BCrypt hashing, expiry enforcement,
 * brute-force attempt limits, resend cooldowns, and Admin verification controls.
 */
@Service
public class EmailVerificationServiceImpl implements EmailVerificationService {

    private final EmailVerificationOtpRepository otpRepository;
    private final AppUserRepository userRepository;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;
    private final OtpAttemptRecorder otpAttemptRecorder;
    private final SecureRandom secureRandom = new SecureRandom();
    private final long otpExpirySeconds;
    private final long resendCooldownSeconds;
    private final int maxAttempts;

    public EmailVerificationServiceImpl(
            EmailVerificationOtpRepository otpRepository,
            AppUserRepository userRepository,
            EmailService emailService,
            PasswordEncoder passwordEncoder,
            OtpAttemptRecorder otpAttemptRecorder,
            @Value("${app.verification.otp-expiry-seconds:300}") long otpExpirySeconds,
            @Value("${app.verification.resend-cooldown-seconds:60}") long resendCooldownSeconds,
            @Value("${app.verification.max-attempts:5}") int maxAttempts
    ) {
        this.otpRepository = otpRepository;
        this.userRepository = userRepository;
        this.emailService = emailService;
        this.passwordEncoder = passwordEncoder;
        this.otpAttemptRecorder = otpAttemptRecorder;
        this.otpExpirySeconds = Math.max(60L, otpExpirySeconds);
        this.resendCooldownSeconds = Math.max(10L, resendCooldownSeconds);
        this.maxAttempts = Math.max(1, maxAttempts);
    }

    @Override
    @Transactional
    public void issueAndSendOtp(AppUser user, VerificationPurpose purpose, boolean enforceCooldown) {
        emailService.assertConfigured();

        Instant now = Instant.now();
        if (enforceCooldown) {
            Optional<EmailVerificationOtp> latestOpt = otpRepository.findTopByUserIdOrderByCreatedAtDesc(user.getId());
            if (latestOpt.isPresent()) {
                Instant nextAllowedAt = latestOpt.get().getCreatedAt().plusSeconds(resendCooldownSeconds);
                if (now.isBefore(nextAllowedAt)) {
                    long waitSeconds = Math.max(1L, Duration.between(now, nextAllowedAt).toSeconds() + 1L);
                    throw new TooManyRequestsException(
                            "Please wait " + waitSeconds + " second(s) before requesting a new verification OTP.",
                            waitSeconds
                    );
                }
            }
        }

        // Invalidate any previously issued unconsumed OTPs for this user
        otpRepository.invalidateActiveOtpsForUser(user.getId());

        String rawOtp = generateSixDigitOtp();
        EmailVerificationOtp otp = new EmailVerificationOtp();
        otp.setUser(user);
        otp.setOtpHash(passwordEncoder.encode(rawOtp));
        otp.setPurpose(purpose);
        otp.setExpiresAt(now.plusSeconds(otpExpirySeconds));
        otp.setAttempts(0);
        otp.setMaxAttempts(maxAttempts);
        otp.setConsumed(false);
        otp.setInvalidated(false);
        otpRepository.saveAndFlush(otp);

        // Fails loudly if SMTP fails so outer @Transactional rolls back consistently
        emailService.sendVerificationOtpEmail(
                user.getEmail(),
                user.getFullName(),
                rawOtp,
                purpose,
                otpExpirySeconds
        );
    }

    @Override
    @Transactional
    public VerifyEmailResponse verifyOtp(String email, String otp) {
        String normalizedEmail = email.trim().toLowerCase();
        String cleanOtp = otp.trim();

        AppUser user = userRepository.findByEmailWithRole(normalizedEmail)
                .orElseThrow(() -> new BadRequestException("Invalid email or verification OTP"));

        if (user.isEmailVerified() && user.isEnabled()) {
            return new VerifyEmailResponse(
                    user.getEmail(),
                    user.getRole().getName(),
                    true,
                    true,
                    "Email address is already verified. You can sign in."
            );
        }

        EmailVerificationOtp activeOtp = otpRepository
                .findTopByUserIdAndConsumedFalseAndInvalidatedFalseOrderByCreatedAtDesc(user.getId())
                .orElseThrow(() -> new BadRequestException(
                        "No active verification OTP found. Please request a new OTP."
                ));

        Instant now = Instant.now();
        if (now.isAfter(activeOtp.getExpiresAt())) {
            otpAttemptRecorder.markInvalidated(activeOtp.getId());
            throw new BadRequestException("Verification OTP has expired. Please request a new OTP.");
        }

        if (activeOtp.getAttempts() >= activeOtp.getMaxAttempts()) {
            otpAttemptRecorder.markInvalidated(activeOtp.getId());
            throw new TooManyRequestsException(
                    "Maximum verification attempts exceeded. Please request a new OTP.",
                    resendCooldownSeconds
            );
        }

        if (!passwordEncoder.matches(cleanOtp, activeOtp.getOtpHash())) {
            int remaining = otpAttemptRecorder.recordFailedAttempt(activeOtp.getId());
            if (remaining <= 0) {
                throw new TooManyRequestsException(
                        "Maximum verification attempts exceeded. Please request a new OTP.",
                        resendCooldownSeconds
                );
            }
            throw new BadRequestException("Invalid verification OTP. " + remaining + " attempt(s) remaining.");
        }

        activeOtp.setConsumed(true);
        activeOtp.setConsumedAt(now);
        otpRepository.save(activeOtp);
        otpRepository.invalidateActiveOtpsForUser(user.getId());

        user.setEmailVerified(true);
        user.setEmailVerifiedAt(now);
        user.setEnabled(true);
        userRepository.save(user);

        return new VerifyEmailResponse(
                user.getEmail(),
                user.getRole().getName(),
                true,
                true,
                "Email verified successfully. Your account is now active and you may sign in."
        );
    }

    @Override
    @Transactional
    public ResendOtpResponse resendOtpForEmail(String email) {
        emailService.assertConfigured();
        String normalizedEmail = email.trim().toLowerCase();
        Optional<AppUser> userOpt = userRepository.findByEmailWithRole(normalizedEmail);

        // Protect against public account enumeration when email does not exist or is already verified
        if (userOpt.isPresent()) {
            AppUser user = userOpt.get();
            if (!user.isEmailVerified()) {
                VerificationPurpose purpose = user.getRole().getName() == RoleName.FACULTY
                        ? VerificationPurpose.FACULTY_VERIFICATION
                        : VerificationPurpose.STUDENT_REGISTRATION;
                issueAndSendOtp(user, purpose, true);
            }
        }

        return new ResendOtpResponse(
                normalizedEmail,
                otpExpirySeconds,
                resendCooldownSeconds,
                "If an unverified account matches this email address, a new 6-digit verification OTP has been sent."
        );
    }

    @Override
    @Transactional(readOnly = true)
    public UserVerificationStatusResponse getStatusForUser(Long userId) {
        AppUser user = userRepository.findByIdWithRole(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        return toStatusResponse(user);
    }

    @Override
    @Transactional
    public UserVerificationStatusResponse resendByAdmin(Long userId) {
        AppUser user = userRepository.findByIdWithRole(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));

        if (user.isEmailVerified()) {
            throw new BadRequestException("User email is already verified");
        }

        VerificationPurpose purpose = user.getRole().getName() == RoleName.FACULTY
                ? VerificationPurpose.FACULTY_VERIFICATION
                : VerificationPurpose.ADMIN_RESEND;
        issueAndSendOtp(user, purpose, true);
        return toStatusResponse(user);
    }

    @Override
    @Transactional
    public UserVerificationStatusResponse updateVerificationByAdmin(Long userId, Long currentAdminId, boolean verified) {
        AppUser user = userRepository.findByIdWithRole(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));

        if (userId.equals(currentAdminId) && !verified) {
            throw new BadRequestException("Administrators cannot revoke their own verification status");
        }
        if (user.getRole().getName() == RoleName.ADMIN && !verified) {
            throw new BadRequestException("Administrator accounts cannot be marked unverified");
        }

        if (verified) {
            user.setEmailVerified(true);
            user.setEmailVerifiedAt(Instant.now());
            user.setEnabled(true);
            otpRepository.invalidateActiveOtpsForUser(userId);
        } else {
            user.setEmailVerified(false);
            user.setEmailVerifiedAt(null);
            user.incrementTokenVersion();
        }
        userRepository.save(user);
        return toStatusResponse(user);
    }

    @Override
    public long getOtpExpirySeconds() {
        return otpExpirySeconds;
    }

    @Override
    public long getResendCooldownSeconds() {
        return resendCooldownSeconds;
    }

    private UserVerificationStatusResponse toStatusResponse(AppUser user) {
        Optional<EmailVerificationOtp> activeOpt = otpRepository
                .findTopByUserIdAndConsumedFalseAndInvalidatedFalseOrderByCreatedAtDesc(user.getId());
        Instant now = Instant.now();
        boolean hasActiveOtp = activeOpt.isPresent() && now.isBefore(activeOpt.get().getExpiresAt());
        return new UserVerificationStatusResponse(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getRole().getName(),
                user.isEnabled(),
                user.isEmailVerified(),
                user.getEmailVerifiedAt(),
                hasActiveOtp,
                hasActiveOtp ? activeOpt.get().getExpiresAt() : null,
                activeOpt.map(EmailVerificationOtp::getCreatedAt).orElse(null)
        );
    }

    private String generateSixDigitOtp() {
        int code = 100_000 + secureRandom.nextInt(900_000);
        return String.valueOf(code);
    }
}
