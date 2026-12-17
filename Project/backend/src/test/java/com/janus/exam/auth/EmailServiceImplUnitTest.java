package com.janus.exam.auth;

import com.janus.exam.auth.entity.VerificationPurpose;
import com.janus.exam.auth.service.EmailServiceImpl;
import com.janus.exam.common.exception.EmailDeliveryException;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import java.util.Properties;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSender;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EmailServiceImplUnitTest {

    @Test
    @SuppressWarnings("unchecked")
    void throwsClearConfigurationErrorWhenSmtpSettingsAreMissing() {
        ObjectProvider<JavaMailSender> emptyProvider = mock(ObjectProvider.class);
        when(emptyProvider.getIfAvailable()).thenReturn(null);

        EmailServiceImpl service = new EmailServiceImpl(
                emptyProvider,
                "",
                587,
                "",
                "",
                "",
                "Online Examination & Assessment Platform",
                true
        );

        assertThat(service.isConfigured()).isFalse();
        assertThatThrownBy(() -> service.sendVerificationOtpEmail(
                "student@exam.local", "Student Name", "123456", VerificationPurpose.STUDENT_REGISTRATION, 300
        ))
                .isInstanceOf(EmailDeliveryException.class)
                .hasMessageContaining("MAIL_HOST")
                .extracting(ex -> ((EmailDeliveryException) ex).isConfigurationMissing())
                .isEqualTo(true);
    }

    @Test
    @SuppressWarnings("unchecked")
    void sendsHtmlVerificationEmailAndWrapsMailDeliveryFailures() {
        JavaMailSender mailSender = mock(JavaMailSender.class);
        when(mailSender.createMimeMessage()).thenAnswer(inv -> new MimeMessage(Session.getInstance(new Properties())));
        ObjectProvider<JavaMailSender> provider = mock(ObjectProvider.class);
        when(provider.getIfAvailable()).thenReturn(mailSender);
        when(provider.getObject()).thenReturn(mailSender);

        EmailServiceImpl service = new EmailServiceImpl(
                provider,
                "smtp.example.local",
                587,
                "mailer@example.local",
                "secret-app-password",
                "noreply@example.local",
                "Online Examination & Assessment Platform",
                true
        );

        assertThat(service.isConfigured()).isTrue();
        service.sendVerificationOtpEmail(
                "faculty@exam.local", "Dr. Alan", "654321", VerificationPurpose.FACULTY_VERIFICATION, 300
        );
        verify(mailSender).send(any(MimeMessage.class));

        doThrow(new MailSendException("SMTP timeout")).when(mailSender).send(any(MimeMessage.class));
        assertThatThrownBy(() -> service.sendVerificationOtpEmail(
                "faculty@exam.local", "Dr. Alan", "654321", VerificationPurpose.FACULTY_VERIFICATION, 300
        ))
                .isInstanceOf(EmailDeliveryException.class)
                .hasMessageContaining("Unable to deliver verification email")
                .extracting(ex -> ((EmailDeliveryException) ex).isConfigurationMissing())
                .isEqualTo(false);
    }
}
