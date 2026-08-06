package com.carpooling.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailNotificationService {

    private static final Logger log = LoggerFactory.getLogger(EmailNotificationService.class);

    private final JavaMailSender mailSender;
    private final String fromAddress;

    public EmailNotificationService(JavaMailSender mailSender,
            @Value("${app.mail.from:no-reply@smartride.local}") String fromAddress) {
        this.mailSender = mailSender;
        this.fromAddress = fromAddress;
    }

    public void sendRegistrationEmail(String email, String userName) {
        sendEmail(email, "SmartRide registration successful",
                "Hi " + safeName(userName)
                        + ",\n\nYour SmartRide account has been created successfully.\n\nThanks,\nSmartRide Team");
    }

    public void sendLoginEmail(String email, String userName) {
        sendEmail(email, "SmartRide login alert",
                "Hi " + safeName(userName)
                        + ",\n\nYour SmartRide account was just accessed successfully.\n\nIf this was not you, please reset your password immediately.\n\nThanks,\nSmartRide Team");
    }

    private void sendEmail(String to, String subject, String body) {
        if (to == null || to.isBlank()) {
            return;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromAddress);
            message.setTo(to.trim());
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
        } catch (Exception ex) {
            // Keep auth flow unchanged when mail delivery is unavailable.
            log.warn("Email notification could not be delivered to {}: {}", to, ex.getMessage());
        }
    }

    private String safeName(String name) {
        return (name == null || name.isBlank()) ? "user" : name.trim();
    }
}
