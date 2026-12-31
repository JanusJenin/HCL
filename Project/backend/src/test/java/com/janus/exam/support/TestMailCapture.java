package com.janus.exam.support;

import jakarta.mail.BodyPart;
import jakarta.mail.Message;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.mail.MailException;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.stereotype.Component;

/**
 * Test-only JavaMailSender replacement that captures MIME verification emails in memory
 * so automated tests never touch external SMTP servers. Excluded from production builds.
 */
@Component
@Primary
@Profile("test")
public class TestMailCapture implements JavaMailSender {

    private static final Pattern OTP_PATTERN = Pattern.compile("(?s)>\\s*([0-9]{6})\\s*<");

    private final JavaMailSenderImpl delegate = new JavaMailSenderImpl();
    private final Map<String, List<CapturedEmail>> sentByRecipient = new ConcurrentHashMap<>();
    private final AtomicBoolean simulateFailure = new AtomicBoolean(false);

    @Override
    public MimeMessage createMimeMessage() {
        return delegate.createMimeMessage();
    }

    @Override
    public MimeMessage createMimeMessage(InputStream contentStream) throws MailException {
        return delegate.createMimeMessage(contentStream);
    }

    @Override
    public void send(MimeMessage mimeMessage) throws MailException {
        if (simulateFailure.get()) {
            throw new MailSendException("Simulated SMTP delivery failure");
        }
        try {
            String recipient = mimeMessage.getRecipients(Message.RecipientType.TO)[0].toString().toLowerCase();
            String subject = mimeMessage.getSubject();
            String body = extractHtmlOrText(mimeMessage.getContent());
            Matcher matcher = OTP_PATTERN.matcher(body);
            String otp = matcher.find() ? matcher.group(1) : null;
            sentByRecipient.computeIfAbsent(recipient, k -> new CopyOnWriteArrayList<>())
                    .add(new CapturedEmail(recipient, subject, body, otp));
        } catch (Exception ex) {
            throw new MailSendException("Failed to capture test MimeMessage", ex);
        }
    }

    @Override
    public void send(MimeMessage... mimeMessages) throws MailException {
        for (MimeMessage mimeMessage : mimeMessages) {
            send(mimeMessage);
        }
    }

    @Override
    public void send(SimpleMailMessage simpleMessage) throws MailException {
        if (simulateFailure.get()) {
            throw new MailSendException("Simulated SMTP delivery failure");
        }
    }

    @Override
    public void send(SimpleMailMessage... simpleMessages) throws MailException {
        for (SimpleMailMessage msg : simpleMessages) {
            send(msg);
        }
    }

    public void clear() {
        sentByRecipient.clear();
        simulateFailure.set(false);
    }

    public void setSimulateFailure(boolean fail) {
        simulateFailure.set(fail);
    }

    public String getLastOtpFor(String email) {
        List<CapturedEmail> list = sentByRecipient.get(email.trim().toLowerCase());
        if (list == null || list.isEmpty()) {
            return null;
        }
        return list.get(list.size() - 1).otp();
    }

    public List<CapturedEmail> getEmailsFor(String email) {
        return sentByRecipient.getOrDefault(email.trim().toLowerCase(), List.of());
    }

    private String extractHtmlOrText(Object content) throws Exception {
        if (content instanceof String text) {
            return text;
        }
        if (content instanceof MimeMultipart multipart) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < multipart.getCount(); i++) {
                BodyPart part = multipart.getBodyPart(i);
                sb.append(extractHtmlOrText(part.getContent()));
            }
            return sb.toString();
        }
        return content != null ? content.toString() : "";
    }

    public record CapturedEmail(String recipient, String subject, String body, String otp) {
    }
}
