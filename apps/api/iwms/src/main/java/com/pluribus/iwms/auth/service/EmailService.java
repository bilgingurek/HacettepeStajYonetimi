package com.pluribus.iwms.auth.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    /*@Value("${app.base-url}")
    private String baseUrl;*/

    @Value("${app.frontend-url}")
    private String frontendUrl;

    @Value("${app.mail.from}")
    private String mailFrom;

    @Value("${app.dev-mode:false}")
    private boolean devMode;

    public void sendActivationEmail(String toEmail, String rawToken) {
        if (devMode) {
        log.info("=================================================");
        log.info("DEV MODE — activation link for {}", toEmail);
        log.info("Token: {}", rawToken);
        log.info("Link : {}/set-password?token={}", frontendUrl, rawToken);
        log.info("=================================================");
        return;
    }
        String link = frontendUrl + "/set-password?token=" + rawToken;

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(mailFrom);
        message.setTo(toEmail);
        message.setSubject("Activate your IWMS account");
        message.setText(
            "Hello,\n\n" +
            "You have been registered in the Internship Workflow Management System.\n\n" +
            "Please click the link below to set your password and activate your account.\n" +
            "This link will expire in 30 minutes.\n\n" +
            link + "\n\n" +
            "If you did not expect this email, please ignore it.\n\n" +
            "IWMS Department System"
        );

        try {
            mailSender.send(message);
            log.info("Activation email sent to {}", toEmail);
        } catch (Exception e) {
            log.error("Failed to send activation email to {}: {}", toEmail, e.getMessage());
            throw new RuntimeException("Failed to send activation email");
        }
    }

    public void sendPasswordResetEmail(String toEmail, String rawToken) {
        String link = frontendUrl + "/set-password?token=" + rawToken;

        if (devMode) {
            log.info("=================================================");
            log.info("DEV MODE — password reset link for {}", toEmail);
            log.info("Token: {}", rawToken);
            log.info("Link : {}", link);
            log.info("=================================================");
            return;
        }

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(mailFrom);
        message.setTo(toEmail);
        message.setSubject("Reset your IWMS password");
        message.setText(
            "Hello,\n\n" +
            "A password reset was requested for your IWMS account.\n\n" +
            "Click the link below to set a new password.\n" +
            "This link will expire in 30 minutes.\n\n" +
            link + "\n\n" +
            "If you did not request this, please ignore this email.\n\n" +
            "IWMS Department System"
        );

        try {
            mailSender.send(message);
            log.info("Password reset email sent to {}", toEmail);
        } catch (Exception e) {
            log.error("Failed to send password reset email to {}: {}", toEmail, e.getMessage());
            throw new RuntimeException("Failed to send password reset email");
        }
    }

    public void sendSupervisorAccessEmail(String toEmail, String rawCode) {
        String messageText =
            "Hello " + toEmail + ",\n\n" +
            "You have been granted access to evaluate an internship process.\n" +
            "Please enter the verification code when prompted.\n\n" +
            "Verification Code: " + rawCode + "\n" +
            "This code is valid for 1 hours.";

        if (devMode) {
            log.info("=================================================");
            log.info("DEV MODE — supervisor access code for {}", toEmail);
            log.info("Verification Code: {}", rawCode);
            log.info("Message: {}", messageText);
            log.info("=================================================");
            return;
        }

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(mailFrom);
        message.setTo(toEmail);
        message.setSubject("Intern Evaluation Access - IWMS");
        message.setText(messageText);

        try {
            mailSender.send(message);
            log.info("Supervisor access email sent to {}", toEmail);
        } catch (Exception e) {
            log.error("Failed to send supervisor access email to {}: {}", toEmail, e.getMessage());
            throw new RuntimeException("Failed to send supervisor access email");
        }
    }
}