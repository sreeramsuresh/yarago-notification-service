package com.yarago.notification.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * Email Service for sending email notifications
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${notification.email.from:notifications@yarago.com}")
    private String fromEmail;

    @Value("${notification.email.from-name:Yarago Eye Hospital}")
    private String fromName;

    @Value("${notification.email.enabled:true}")
    private boolean enabled;

    public boolean sendEmail(String toEmail, String subject, String body) {
        if (!enabled) {
            log.warn("Email service is disabled");
            return false;
        }

        log.info("Sending email to {}", toEmail);
        log.debug("Email Subject: {}", subject);

        try {
            // Mock implementation for now
            log.info("MOCK EMAIL sent successfully");
            log.info("To: {}", toEmail);
            log.info("Subject: {}", subject);
            log.info("Body: {}", body);

            // Uncomment for actual email sending
            /*
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromName + " <" + fromEmail + ">");
            message.setTo(toEmail);
            message.setSubject(subject);
            message.setText(body);

            mailSender.send(message);
            log.info("Email sent successfully to {}", toEmail);
            */

            return true;

        } catch (Exception e) {
            log.error("Failed to send email to {}: {}", toEmail, e.getMessage(), e);
            return false;
        }
    }

    public boolean sendBulkEmail(String[] toEmails, String subject, String body) {
        log.info("Sending bulk email to {} recipients", toEmails.length);

        int successCount = 0;
        for (String email : toEmails) {
            if (sendEmail(email, subject, body)) {
                successCount++;
            }
        }

        log.info("Bulk email sent: {}/{} successful", successCount, toEmails.length);
        return successCount > 0;
    }
}
