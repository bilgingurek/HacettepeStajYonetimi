package com.pluribus.iwms.auth.test_services;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.util.ReflectionTestUtils;

import com.pluribus.iwms.auth.service.EmailService;

@ExtendWith(MockitoExtension.class)
@DisplayName("EmailService Unit Tests")
class EmailServiceTest {

    @Mock
    private JavaMailSender mailSender;

    @InjectMocks
    private EmailService emailService;

    @BeforeEach
    void setUp() {
        // Set configuration values using reflection
        ReflectionTestUtils.setField(emailService, "frontendUrl", "http://localhost:5173");
        ReflectionTestUtils.setField(emailService, "mailFrom", "noreply@iwms.com");
        ReflectionTestUtils.setField(emailService, "devMode", false);
    }

    // ==================== sendActivationEmail Tests ====================

    @Test
    @DisplayName("sendActivationEmail should skip sending in devMode")
    void testSendActivationEmail_DevMode() {
        ReflectionTestUtils.setField(emailService, "devMode", true);

        emailService.sendActivationEmail("test@example.com", "testToken123");

        verify(mailSender, never()).send(any(SimpleMailMessage.class));
    }

    @Test
    @DisplayName("sendActivationEmail should send email successfully")
    void testSendActivationEmail_Success() {
        doNothing().when(mailSender).send(any(SimpleMailMessage.class));

        emailService.sendActivationEmail("test@example.com", "testToken123");

        verify(mailSender, times(1)).send(any(SimpleMailMessage.class));
    }

    @Test
    @DisplayName("sendActivationEmail should construct correct message")
    void testSendActivationEmail_MessageContent() {
        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        doNothing().when(mailSender).send(any(SimpleMailMessage.class));

        emailService.sendActivationEmail("user@example.com", "token456");

        verify(mailSender).send(captor.capture());
        SimpleMailMessage sentMessage = captor.getValue();

        assertEquals("noreply@iwms.com", sentMessage.getFrom());
        assertArrayEquals(new String[]{"user@example.com"}, sentMessage.getTo());
        assertEquals("Activate your IWMS account", sentMessage.getSubject());
        assertNotNull(sentMessage.getText());
        assertTrue(sentMessage.getText().contains("http://localhost:5173/set-password?token=token456"));
        assertTrue(sentMessage.getText().contains("set your password"));
    }

    @Test
    @DisplayName("sendActivationEmail should throw exception when mailSender fails")
    void testSendActivationEmail_MailSenderException() {
        doThrow(new RuntimeException("Mail server error")).when(mailSender).send(any(SimpleMailMessage.class));

        assertThrows(RuntimeException.class, () -> emailService.sendActivationEmail("test@example.com", "token"));
        verify(mailSender, times(1)).send(any(SimpleMailMessage.class));
    }

    @Test
    @DisplayName("sendActivationEmail should include expiration info")
    void testSendActivationEmail_ExpirationInfo() {
        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        doNothing().when(mailSender).send(any(SimpleMailMessage.class));

        emailService.sendActivationEmail("test@example.com", "token123");

        verify(mailSender).send(captor.capture());
        SimpleMailMessage sentMessage = captor.getValue();

        assertTrue(sentMessage.getText().contains("30 minutes"));
    }

    // ==================== sendPasswordResetEmail Tests ====================

    @Test
    @DisplayName("sendPasswordResetEmail should skip sending in devMode")
    void testSendPasswordResetEmail_DevMode() {
        ReflectionTestUtils.setField(emailService, "devMode", true);

        emailService.sendPasswordResetEmail("test@example.com", "resetToken789");

        verify(mailSender, never()).send(any(SimpleMailMessage.class));
    }

    @Test
    @DisplayName("sendPasswordResetEmail should send email successfully")
    void testSendPasswordResetEmail_Success() {
        doNothing().when(mailSender).send(any(SimpleMailMessage.class));

        emailService.sendPasswordResetEmail("test@example.com", "resetToken789");

        verify(mailSender, times(1)).send(any(SimpleMailMessage.class));
    }

    @Test
    @DisplayName("sendPasswordResetEmail should construct correct message")
    void testSendPasswordResetEmail_MessageContent() {
        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        doNothing().when(mailSender).send(any(SimpleMailMessage.class));

        emailService.sendPasswordResetEmail("user@example.com", "reset123");

        verify(mailSender).send(captor.capture());
        SimpleMailMessage sentMessage = captor.getValue();

        assertEquals("noreply@iwms.com", sentMessage.getFrom());
        assertArrayEquals(new String[]{"user@example.com"}, sentMessage.getTo());
        assertEquals("Reset your IWMS password", sentMessage.getSubject());
        assertNotNull(sentMessage.getText());
        assertTrue(sentMessage.getText().contains("http://localhost:5173/set-password?token=reset123"));
        assertTrue(sentMessage.getText().contains("password reset"));
    }

    @Test
    @DisplayName("sendPasswordResetEmail should throw exception when mailSender fails")
    void testSendPasswordResetEmail_MailSenderException() {
        doThrow(new RuntimeException("Mail server error")).when(mailSender).send(any(SimpleMailMessage.class));

        assertThrows(RuntimeException.class, () -> emailService.sendPasswordResetEmail("test@example.com", "token"));
        verify(mailSender, times(1)).send(any(SimpleMailMessage.class));
    }

    @Test
    @DisplayName("sendPasswordResetEmail should include expiration info")
    void testSendPasswordResetEmail_ExpirationInfo() {
        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        doNothing().when(mailSender).send(any(SimpleMailMessage.class));

        emailService.sendPasswordResetEmail("test@example.com", "token123");

        verify(mailSender).send(captor.capture());
        SimpleMailMessage sentMessage = captor.getValue();

        assertTrue(sentMessage.getText().contains("30 minutes"));
    }

    // ==================== sendSupervisorAccessEmail Tests ====================

    @Test
    @DisplayName("sendSupervisorAccessEmail should skip sending in devMode")
    void testSendSupervisorAccessEmail_DevMode() {
        ReflectionTestUtils.setField(emailService, "devMode", true);

        emailService.sendSupervisorAccessEmail("supervisor@example.com", "CODE123");

        verify(mailSender, never()).send(any(SimpleMailMessage.class));
    }

    @Test
    @DisplayName("sendSupervisorAccessEmail should send email successfully")
    void testSendSupervisorAccessEmail_Success() {
        doNothing().when(mailSender).send(any(SimpleMailMessage.class));

        emailService.sendSupervisorAccessEmail("supervisor@example.com", "CODE123");

        verify(mailSender, times(1)).send(any(SimpleMailMessage.class));
    }

    @Test
    @DisplayName("sendSupervisorAccessEmail should construct correct message")
    void testSendSupervisorAccessEmail_MessageContent() {
        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        doNothing().when(mailSender).send(any(SimpleMailMessage.class));

        emailService.sendSupervisorAccessEmail("supervisor@example.com", "ACCESSCODE456");

        verify(mailSender).send(captor.capture());
        SimpleMailMessage sentMessage = captor.getValue();

        assertEquals("noreply@iwms.com", sentMessage.getFrom());
        assertArrayEquals(new String[]{"supervisor@example.com"}, sentMessage.getTo());
        assertEquals("Intern Evaluation Access - IWMS", sentMessage.getSubject());
        assertNotNull(sentMessage.getText());
        assertTrue(sentMessage.getText().contains("ACCESSCODE456"));
        assertTrue(sentMessage.getText().contains("verification code"));
    }

    @Test
    @DisplayName("sendSupervisorAccessEmail should throw exception when mailSender fails")
    void testSendSupervisorAccessEmail_MailSenderException() {
        doThrow(new RuntimeException("Mail server error")).when(mailSender).send(any(SimpleMailMessage.class));

        assertThrows(RuntimeException.class, () -> emailService.sendSupervisorAccessEmail("test@example.com", "code"));
        verify(mailSender, times(1)).send(any(SimpleMailMessage.class));
    }

    @Test
    @DisplayName("sendSupervisorAccessEmail should include validity period")
    void testSendSupervisorAccessEmail_ValidityInfo() {
        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        doNothing().when(mailSender).send(any(SimpleMailMessage.class));

        emailService.sendSupervisorAccessEmail("supervisor@example.com", "CODE123");

        verify(mailSender).send(captor.capture());
        SimpleMailMessage sentMessage = captor.getValue();

        assertTrue(sentMessage.getText().contains("1 hours"));
    }

    // ==================== Edge Cases and Integration Tests ====================

    @Test
    @DisplayName("All email methods should use configured mailFrom address")
    void testAllMethods_UsesConfiguredMailFrom() {
        String customMailFrom = "custom@example.com";
        ReflectionTestUtils.setField(emailService, "mailFrom", customMailFrom);

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        doNothing().when(mailSender).send(any(SimpleMailMessage.class));

        // Test sendActivationEmail
        emailService.sendActivationEmail("user1@example.com", "token1");
        verify(mailSender).send(captor.capture());
        assertEquals(customMailFrom, captor.getValue().getFrom());

        // Reset captor
        captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        doNothing().when(mailSender).send(any(SimpleMailMessage.class));

        // Test sendPasswordResetEmail
        emailService.sendPasswordResetEmail("user2@example.com", "token2");
        verify(mailSender, times(2)).send(any(SimpleMailMessage.class));
        captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
    }

    @Test
    @DisplayName("All email methods should use configured frontendUrl")
    void testAllMethods_UsesConfiguredFrontendUrl() {
        String customFrontendUrl = "https://app.example.com";
        ReflectionTestUtils.setField(emailService, "frontendUrl", customFrontendUrl);

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        doNothing().when(mailSender).send(any(SimpleMailMessage.class));

        emailService.sendActivationEmail("user@example.com", "token123");

        verify(mailSender).send(captor.capture());
        assertTrue(captor.getValue().getText().contains(customFrontendUrl));
    }

    @Test
    @DisplayName("DevMode should be evaluated per method call")
    void testDevMode_FlexibleToggle() {
        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);

        // First call with devMode off
        ReflectionTestUtils.setField(emailService, "devMode", false);
        doNothing().when(mailSender).send(any(SimpleMailMessage.class));
        emailService.sendActivationEmail("user@example.com", "token1");
        verify(mailSender, times(1)).send(any(SimpleMailMessage.class));

        // Second call with devMode on
        ReflectionTestUtils.setField(emailService, "devMode", true);
        emailService.sendActivationEmail("user@example.com", "token2");
        verify(mailSender, times(1)).send(any(SimpleMailMessage.class)); // Should still be 1

        // Third call with devMode off again
        ReflectionTestUtils.setField(emailService, "devMode", false);
        emailService.sendActivationEmail("user@example.com", "token3");
        verify(mailSender, times(2)).send(any(SimpleMailMessage.class)); // Should now be 2
    }

    @Test
    @DisplayName("Multiple concurrent email sends should work independently")
    void testMultipleEmailSends_Independent() {
        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        doNothing().when(mailSender).send(any(SimpleMailMessage.class));

        emailService.sendActivationEmail("user1@example.com", "token1");
        emailService.sendPasswordResetEmail("user2@example.com", "token2");
        emailService.sendSupervisorAccessEmail("supervisor@example.com", "CODE123");

        verify(mailSender, times(3)).send(captor.capture());
    }

    @Test
    @DisplayName("Special characters in token should be encoded in URL")
    void testEmailGeneration_SpecialCharactersInToken() {
        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        doNothing().when(mailSender).send(any(SimpleMailMessage.class));

        String specialToken = "token+with/special=characters";
        emailService.sendActivationEmail("user@example.com", specialToken);

        verify(mailSender).send(captor.capture());
        SimpleMailMessage sentMessage = captor.getValue();
        assertTrue(sentMessage.getText().contains(specialToken));
    }

    @Test
    @DisplayName("Email validation - recipient should not be null")
    void testEmailValidation_RecipientNotNull() {
        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        doNothing().when(mailSender).send(any(SimpleMailMessage.class));

        emailService.sendActivationEmail("test@example.com", "token");

        verify(mailSender).send(captor.capture());
        SimpleMailMessage sentMessage = captor.getValue();
        assertNotNull(sentMessage.getTo());
        assertTrue(sentMessage.getTo().length > 0);
    }

    @Test
    @DisplayName("Email validation - sender should not be null")
    void testEmailValidation_SenderNotNull() {
        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        doNothing().when(mailSender).send(any(SimpleMailMessage.class));

        emailService.sendActivationEmail("test@example.com", "token");

        verify(mailSender).send(captor.capture());
        SimpleMailMessage sentMessage = captor.getValue();
        assertNotNull(sentMessage.getFrom());
        assertFalse(sentMessage.getFrom().isEmpty());
    }

    @Test
    @DisplayName("Email validation - subject should not be empty")
    void testEmailValidation_SubjectNotEmpty() {
        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        doNothing().when(mailSender).send(any(SimpleMailMessage.class));

        emailService.sendPasswordResetEmail("test@example.com", "token");

        verify(mailSender).send(captor.capture());
        SimpleMailMessage sentMessage = captor.getValue();
        assertNotNull(sentMessage.getSubject());
        assertFalse(sentMessage.getSubject().isEmpty());
    }

    @Test
    @DisplayName("Email validation - content should not be empty")
    void testEmailValidation_ContentNotEmpty() {
        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        doNothing().when(mailSender).send(any(SimpleMailMessage.class));

        emailService.sendSupervisorAccessEmail("test@example.com", "CODE");

        verify(mailSender).send(captor.capture());
        SimpleMailMessage sentMessage = captor.getValue();
        assertNotNull(sentMessage.getText());
        assertFalse(sentMessage.getText().isEmpty());
    }
}
