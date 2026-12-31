package com.janus.exam.auth.service;

import com.janus.exam.auth.entity.VerificationPurpose;
import com.janus.exam.common.exception.EmailDeliveryException;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.web.util.HtmlUtils;

/**
 * Delivers HTML email OTP notifications via Spring Boot JavaMailSender.
 * Fails loudly when SMTP credentials are absent or delivery fails.
 */
@Service
public class EmailServiceImpl implements EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailServiceImpl.class);

    private final ObjectProvider<JavaMailSender> mailSenderProvider;
    private final String mailHost;
    private final int mailPort;
    private final String mailUsername;
    private final String mailPassword;
    private final String mailFrom;
    private final String mailFromName;
    private final boolean smtpAuth;

    public EmailServiceImpl(
            ObjectProvider<JavaMailSender> mailSenderProvider,
            @Value("${spring.mail.host:}") String mailHost,
            @Value("${spring.mail.port:0}") int mailPort,
            @Value("${spring.mail.username:}") String mailUsername,
            @Value("${spring.mail.password:}") String mailPassword,
            @Value("${app.mail.from:}") String mailFrom,
            @Value("${app.mail.from-name:Online Examination & Assessment Platform}") String mailFromName,
            @Value("${spring.mail.properties.mail.smtp.auth:true}") boolean smtpAuth
    ) {
        this.mailSenderProvider = mailSenderProvider;
        this.mailHost = mailHost != null ? mailHost.trim() : "";
        this.mailPort = mailPort;
        this.mailUsername = mailUsername != null ? mailUsername.trim() : "";
        this.mailPassword = mailPassword != null ? mailPassword : "";
        this.mailFrom = mailFrom != null ? mailFrom.trim() : "";
        this.mailFromName = mailFromName != null ? mailFromName.trim() : "Online Examination & Assessment Platform";
        this.smtpAuth = smtpAuth;
    }

    @Override
    public boolean isConfigured() {
        if (mailSenderProvider.getIfAvailable() == null) {
            return false;
        }
        if (mailHost.isBlank() || mailPort <= 0 || mailFrom.isBlank()) {
            return false;
        }
        if (smtpAuth && (mailUsername.isBlank() || mailPassword.isBlank())) {
            return false;
        }
        return true;
    }

    @Override
    public void assertConfigured() {
        if (!isConfigured()) {
            throw new EmailDeliveryException(
                    "Email service is not configured. Configure MAIL_HOST, MAIL_PORT, MAIL_USERNAME, MAIL_PASSWORD, MAIL_FROM, MAIL_SMTP_AUTH, and MAIL_SMTP_STARTTLS before sending verification emails.",
                    true
            );
        }
    }

    @Override
    public void sendVerificationOtpEmail(
            String recipientEmail,
            String recipientName,
            String otpCode,
            VerificationPurpose purpose,
            long expirySeconds
    ) {
        assertConfigured();
        JavaMailSender mailSender = mailSenderProvider.getObject();

        long expiryMinutes = Math.max(1L, (expirySeconds + 59L) / 60L);
        String subject = purpose == VerificationPurpose.FACULTY_VERIFICATION
                ? "Online Examination & Assessment Platform — Faculty Email Verification Code"
                : "Online Examination & Assessment Platform — Email Verification OTP";

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, StandardCharsets.UTF_8.name());
            helper.setTo(recipientEmail);
            helper.setFrom(new InternetAddress(mailFrom, mailFromName, StandardCharsets.UTF_8.name()));
            helper.setSubject(subject);
            helper.setText(buildHtmlBody(recipientName, otpCode, purpose, expiryMinutes), true);

            mailSender.send(message);
            log.info("Verification email dispatched for recipient {} (purpose={})", recipientEmail, purpose);
        } catch (MailException | MessagingException | UnsupportedEncodingException ex) {
            log.error("Failed to send verification email to {}: {}", recipientEmail, ex.getMessage());
            throw new EmailDeliveryException(
                    "Unable to deliver verification email right now. Please verify the email address or check SMTP server settings.",
                    ex
            );
        }
    }

    private String buildHtmlBody(
            String recipientName,
            String otpCode,
            VerificationPurpose purpose,
            long expiryMinutes
    ) {
        String safeName = HtmlUtils.htmlEscape(recipientName != null && !recipientName.isBlank() ? recipientName.trim() : "User");
        String safeOtp = HtmlUtils.htmlEscape(otpCode);
        String roleContext = purpose == VerificationPurpose.FACULTY_VERIFICATION
                ? "Your Faculty / Teacher account has been created by an administrator. Verify your email address to activate portal access."
                : "Complete your registration by entering the 6-digit verification code below on the verification screen.";

        return """
                <!DOCTYPE html>
                <html lang="en">
                <body style="margin:0;padding:24px;background-color:#f8fafc;font-family:Arial,Helvetica,sans-serif;color:#0f172a;">
                  <div style="max-width:560px;margin:0 auto;background:#ffffff;border:1px solid #e2e8f0;border-radius:12px;overflow:hidden;">
                    <div style="background:#4f46e5;color:#ffffff;padding:20px 24px;">
                      <h1 style="margin:0;font-size:18px;font-weight:700;">Online Examination &amp; Assessment Platform</h1>
                    </div>
                    <div style="padding:24px;">
                      <p style="margin:0 0 12px;font-size:15px;">Hello <strong>%s</strong>,</p>
                      <p style="margin:0 0 18px;font-size:14px;line-height:1.55;color:#334155;">%s</p>
                      <div style="margin:20px 0;padding:18px;background:#eef2ff;border:1px dashed #6366f1;border-radius:10px;text-align:center;">
                        <div style="font-size:12px;text-transform:uppercase;letter-spacing:1px;color:#4338ca;margin-bottom:6px;">Verification OTP</div>
                        <div style="font-size:32px;font-weight:800;letter-spacing:8px;color:#1e1b4b;font-family:'Courier New',monospace;">%s</div>
                      </div>
                      <p style="margin:0 0 10px;font-size:13px;color:#334155;">
                        This verification code expires in <strong>%d minute(s)</strong> and can only be used once.
                      </p>
                      <p style="margin:0;font-size:12px;color:#64748b;">
                        Never share this OTP with anyone. If you did not request this verification, you can safely ignore this message.
                      </p>
                    </div>
                  </div>
                </body>
                </html>
                """.formatted(safeName, HtmlUtils.htmlEscape(roleContext), safeOtp, expiryMinutes);
    }
}
