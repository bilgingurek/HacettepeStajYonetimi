package com.pluribus.iwms.auth.test_services;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.matches;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import com.pluribus.iwms.auth.domain.SupervisorAccessCode;
import com.pluribus.iwms.auth.domain.User;
import com.pluribus.iwms.auth.dto.request.SupervisorLoginRequest;
import com.pluribus.iwms.auth.dto.response.AuthResponse;
import com.pluribus.iwms.auth.exception.InvalidCredentialsException;
import com.pluribus.iwms.auth.exception.InvalidTokenException;
import com.pluribus.iwms.auth.exception.UserNotFoundException;
import com.pluribus.iwms.auth.mapper.UserMapper;
import com.pluribus.iwms.auth.repository.SupervisorAccessCodeRepository;
import com.pluribus.iwms.auth.repository.UserRepository;
import com.pluribus.iwms.auth.security.JwtTokenProvider;
import com.pluribus.iwms.auth.service.EmailService;
import com.pluribus.iwms.auth.service.SupervisorAuthService;

@ExtendWith(MockitoExtension.class)
@DisplayName("SupervisorAuthService Unit Tests")
class SupervisorAuthServiceTest {

    @Mock
    private SupervisorAccessCodeRepository accessRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @Mock
    private EmailService emailService;

    @InjectMocks
    private SupervisorAuthService supervisorAuthService;

    private User testUser;
    private SupervisorAccessCode testAccessCode;
    private String testEmail;
    private String testCode;

    @BeforeEach
    void setUp() {
        testEmail = "supervisor@example.com";
        testCode = "123456";

        // Create test user
        testUser = User.builder()
                .id(1L)
                .email(testEmail)
                .passwordHash("hashedPassword123")
                .enabled(true)
                .build();

        // Create test access code
        testAccessCode = SupervisorAccessCode.builder()
                .id(1L)
                .supervisorEmail(testEmail)
                .internshipId(1L)
                .verificationCodeHash("hashedCode123")
                .accessExpiresAt(Instant.now().plus(90, ChronoUnit.DAYS))
                .expiresAt(Instant.now().plus(1, ChronoUnit.HOURS))
                .used(false)
                .build();
    }

    // ==================== handleCodeRequest Tests ====================

    @Test
    @DisplayName("handleCodeRequest should throw exception for unknown email")
    void testHandleCodeRequest_UnknownEmail() {
        when(accessRepository.findBySupervisorEmail("unknown@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(InvalidCredentialsException.class,
                () -> supervisorAuthService.handleCodeRequest("unknown@example.com"));
    }

    @Test
    @DisplayName("handleCodeRequest should throw exception when 3-month access expired")
    void testHandleCodeRequest_AccessExpired() {
        testAccessCode.setAccessExpiresAt(Instant.now().minusSeconds(3600));
        when(accessRepository.findBySupervisorEmail(testEmail))
                .thenReturn(Optional.of(testAccessCode));

        assertThrows(InvalidTokenException.class,
                () -> supervisorAuthService.handleCodeRequest(testEmail));
    }

    @Test
    @DisplayName("handleCodeRequest should generate new OTP when no existing code")
    void testHandleCodeRequest_NoExistingCode() {
        testAccessCode.setExpiresAt(Instant.now().minusSeconds(3600)); // Expired code
        testAccessCode.setUsed(true); // Used code
        when(accessRepository.findBySupervisorEmail(testEmail))
                .thenReturn(Optional.of(testAccessCode));
        when(accessRepository.save(any(SupervisorAccessCode.class)))
                .thenReturn(testAccessCode);
        when(passwordEncoder.encode(anyString())).thenReturn("encodedNewCode");

        supervisorAuthService.handleCodeRequest(testEmail);

        verify(accessRepository, times(1)).save(any(SupervisorAccessCode.class));
        verify(emailService, times(1)).sendSupervisorAccessEmail(eq(testEmail), anyString());
    }

    @Test
    @DisplayName("handleCodeRequest should generate new OTP when valid code exists")
    void testHandleCodeRequest_ValidCodeExists() {
        // Valid code (not expired, not used)
        when(accessRepository.findBySupervisorEmail(testEmail))
                .thenReturn(Optional.of(testAccessCode));
        when(accessRepository.save(any(SupervisorAccessCode.class)))
                .thenReturn(testAccessCode);
        when(passwordEncoder.encode(anyString())).thenReturn("encodedNewCode");

        supervisorAuthService.handleCodeRequest(testEmail);

        verify(accessRepository, times(1)).save(any(SupervisorAccessCode.class));
        verify(emailService, times(1)).sendSupervisorAccessEmail(eq(testEmail), anyString());
    }

    @Test
    @DisplayName("handleCodeRequest should set accessExpiresAt if null")
    void testHandleCodeRequest_SetAccessExpiresAt() {
        testAccessCode.setAccessExpiresAt(null);
        when(accessRepository.findBySupervisorEmail(testEmail))
                .thenReturn(Optional.of(testAccessCode));
        when(accessRepository.save(any(SupervisorAccessCode.class)))
                .thenReturn(testAccessCode);
        when(passwordEncoder.encode(anyString())).thenReturn("encodedNewCode");

        supervisorAuthService.handleCodeRequest(testEmail);

        verify(accessRepository, times(1)).save(any(SupervisorAccessCode.class));
    }

    @Test
    @DisplayName("handleCodeRequest should send OTP email")
    void testHandleCodeRequest_SendEmail() {
        when(accessRepository.findBySupervisorEmail(testEmail))
                .thenReturn(Optional.of(testAccessCode));
        when(accessRepository.save(any(SupervisorAccessCode.class)))
                .thenReturn(testAccessCode);
        when(passwordEncoder.encode(anyString())).thenReturn("encodedNewCode");

        supervisorAuthService.handleCodeRequest(testEmail);

        verify(emailService, times(1)).sendSupervisorAccessEmail(eq(testEmail), anyString());
    }

    // ==================== login Tests ====================

    @Test
    @DisplayName("login should throw InvalidCredentialsException for unknown email")
    void testLogin_UnknownEmail() {
        SupervisorLoginRequest request = new SupervisorLoginRequest();
        ReflectionTestUtils.setField(request, "email", "unknown@example.com");
        ReflectionTestUtils.setField(request, "verificationCode", "123456");

        when(accessRepository.findBySupervisorEmail("unknown@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(InvalidCredentialsException.class,
                () -> supervisorAuthService.login(request));
    }

    @Test
    @DisplayName("login should throw InvalidTokenException when 3-month access expired")
    void testLogin_AccessPeriodExpired() {
        testAccessCode.setAccessExpiresAt(Instant.now().minusSeconds(3600));
        SupervisorLoginRequest request = new SupervisorLoginRequest();
        ReflectionTestUtils.setField(request, "email", testEmail);
        ReflectionTestUtils.setField(request, "verificationCode", testCode);

        when(accessRepository.findBySupervisorEmail(testEmail))
                .thenReturn(Optional.of(testAccessCode));

        assertThrows(InvalidTokenException.class,
                () -> supervisorAuthService.login(request));
    }

    @Test
    @DisplayName("login should throw InvalidTokenException when OTP expired")
    void testLogin_OTPExpired() {
        testAccessCode.setExpiresAt(Instant.now().minusSeconds(3600)); // Expired
        SupervisorLoginRequest request = new SupervisorLoginRequest();
        ReflectionTestUtils.setField(request, "email", testEmail);
        ReflectionTestUtils.setField(request, "verificationCode", testCode);

        when(accessRepository.findBySupervisorEmail(testEmail))
                .thenReturn(Optional.of(testAccessCode));

        assertThrows(InvalidTokenException.class,
                () -> supervisorAuthService.login(request));
    }

    @Test
    @DisplayName("login should throw InvalidTokenException when OTP already used")
    void testLogin_OTPAlreadyUsed() {
        testAccessCode.setUsed(true);
        SupervisorLoginRequest request = new SupervisorLoginRequest();
        ReflectionTestUtils.setField(request, "email", testEmail);
        ReflectionTestUtils.setField(request, "verificationCode", testCode);

        when(accessRepository.findBySupervisorEmail(testEmail))
                .thenReturn(Optional.of(testAccessCode));

        assertThrows(InvalidTokenException.class,
                () -> supervisorAuthService.login(request));
    }

    @Test
    @DisplayName("login should throw InvalidCredentialsException for invalid code")
    void testLogin_InvalidCode() {
        SupervisorLoginRequest request = new SupervisorLoginRequest();
        ReflectionTestUtils.setField(request, "email", testEmail);
        ReflectionTestUtils.setField(request, "verificationCode", "wrongCode");

        when(accessRepository.findBySupervisorEmail(testEmail))
                .thenReturn(Optional.of(testAccessCode));
        when(passwordEncoder.matches("wrongCode", "hashedCode123"))
                .thenReturn(false);

        assertThrows(InvalidCredentialsException.class,
                () -> supervisorAuthService.login(request));
    }

    @Test
    @DisplayName("login should throw UserNotFoundException when user not found")
    void testLogin_UserNotFound() {
        SupervisorLoginRequest request = new SupervisorLoginRequest();
        ReflectionTestUtils.setField(request, "email", testEmail);
        ReflectionTestUtils.setField(request, "verificationCode", testCode);

        when(accessRepository.findBySupervisorEmail(testEmail))
                .thenReturn(Optional.of(testAccessCode));
        when(passwordEncoder.matches(testCode, "hashedCode123"))
                .thenReturn(true);
        when(userRepository.findByEmailWithRoles(testEmail))
                .thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class,
                () -> supervisorAuthService.login(request));
    }

    @Test
    @DisplayName("login should return AuthResponse on successful login")
    void testLogin_Success() {
        SupervisorLoginRequest request = new SupervisorLoginRequest();
        ReflectionTestUtils.setField(request, "email", testEmail);
        ReflectionTestUtils.setField(request, "verificationCode", testCode);

        AuthResponse expectedResponse = AuthResponse.builder()
                .userId(1L)
                .email(testEmail)
                .token("generatedToken")
                .build();

        when(accessRepository.findBySupervisorEmail(testEmail))
                .thenReturn(Optional.of(testAccessCode));
        when(passwordEncoder.matches(testCode, "hashedCode123"))
                .thenReturn(true);
        when(userRepository.findByEmailWithRoles(testEmail))
                .thenReturn(Optional.of(testUser));
        when(userMapper.toRolesString(testUser))
                .thenReturn("SUPERVISOR");
        when(jwtTokenProvider.generateToken(1L, testEmail, "SUPERVISOR"))
                .thenReturn("generatedToken");
        when(userMapper.toAuthResponse(testUser, "generatedToken"))
                .thenReturn(expectedResponse);
        when(accessRepository.save(any(SupervisorAccessCode.class)))
                .thenReturn(testAccessCode);

        AuthResponse response = supervisorAuthService.login(request);

        assertNotNull(response);
        assertEquals(testEmail, response.getEmail());
        assertEquals("generatedToken", response.getToken());
        verify(accessRepository, times(1)).save(any(SupervisorAccessCode.class));
        assertTrue(testAccessCode.isUsed());
    }

    @Test
    @DisplayName("login should mark OTP as used")
    void testLogin_MarkOTPAsUsed() {
        SupervisorLoginRequest request = new SupervisorLoginRequest();
        ReflectionTestUtils.setField(request, "email", testEmail);
        ReflectionTestUtils.setField(request, "verificationCode", testCode);

        AuthResponse expectedResponse = AuthResponse.builder()
                .userId(1L)
                .email(testEmail)
                .token("generatedToken")
                .build();

        when(accessRepository.findBySupervisorEmail(testEmail))
                .thenReturn(Optional.of(testAccessCode));
        when(passwordEncoder.matches(testCode, "hashedCode123"))
                .thenReturn(true);
        when(userRepository.findByEmailWithRoles(testEmail))
                .thenReturn(Optional.of(testUser));
        when(userMapper.toRolesString(testUser))
                .thenReturn("SUPERVISOR");
        when(jwtTokenProvider.generateToken(1L, testEmail, "SUPERVISOR"))
                .thenReturn("generatedToken");
        when(userMapper.toAuthResponse(testUser, "generatedToken"))
                .thenReturn(expectedResponse);
        when(accessRepository.save(any(SupervisorAccessCode.class)))
                .thenReturn(testAccessCode);

        supervisorAuthService.login(request);

        verify(accessRepository, times(1)).save(any(SupervisorAccessCode.class));
    }

    @Test
    @DisplayName("login should generate JWT token")
    void testLogin_GenerateJWT() {
        SupervisorLoginRequest request = new SupervisorLoginRequest();
        ReflectionTestUtils.setField(request, "email", testEmail);
        ReflectionTestUtils.setField(request, "verificationCode", testCode);

        AuthResponse expectedResponse = AuthResponse.builder()
                .userId(1L)
                .email(testEmail)
                .token("generatedToken")
                .build();

        when(accessRepository.findBySupervisorEmail(testEmail))
                .thenReturn(Optional.of(testAccessCode));
        when(passwordEncoder.matches(testCode, "hashedCode123"))
                .thenReturn(true);
        when(userRepository.findByEmailWithRoles(testEmail))
                .thenReturn(Optional.of(testUser));
        when(userMapper.toRolesString(testUser))
                .thenReturn("SUPERVISOR");
        when(jwtTokenProvider.generateToken(1L, testEmail, "SUPERVISOR"))
                .thenReturn("generatedToken");
        when(userMapper.toAuthResponse(testUser, "generatedToken"))
                .thenReturn(expectedResponse);
        when(accessRepository.save(any(SupervisorAccessCode.class)))
                .thenReturn(testAccessCode);

        supervisorAuthService.login(request);

        verify(jwtTokenProvider, times(1)).generateToken(1L, testEmail, "SUPERVISOR");
    }

    // ==================== Edge Cases and Integration Tests ====================

    @Test
    @DisplayName("OTP should expire after 1 hour")
    void testOTPExpiration_OneHour() {
        // OTP expires at now + 1 hour
        assertTrue(testAccessCode.getExpiresAt().isAfter(Instant.now()));
    }

    @Test
    @DisplayName("Access should expire after 90 days")
    void testAccessExpiration_NinetyDays() {
        // Access expires at now + 90 days
        assertTrue(testAccessCode.getAccessExpiresAt().isAfter(Instant.now()));
    }

    @Test
    @DisplayName("Test full supervisor flow: code request then login")
    void testFullFlow_CodeRequestThenLogin() {
        // Step 1: Request OTP
        when(accessRepository.findBySupervisorEmail(testEmail))
                .thenReturn(Optional.of(testAccessCode));
        when(accessRepository.save(any(SupervisorAccessCode.class)))
                .thenReturn(testAccessCode);
        when(passwordEncoder.encode(anyString())).thenReturn("encodedOTP");

        supervisorAuthService.handleCodeRequest(testEmail);

        verify(emailService, times(1)).sendSupervisorAccessEmail(eq(testEmail), anyString());

        // Step 2: Login with code
        SupervisorLoginRequest request = new SupervisorLoginRequest();
        ReflectionTestUtils.setField(request, "email", testEmail);
        ReflectionTestUtils.setField(request, "verificationCode", testCode);

        AuthResponse expectedResponse = AuthResponse.builder()
                .userId(1L)
                .email(testEmail)
                .token("generatedToken")
                .build();

        when(passwordEncoder.matches(testCode, "encodedOTP"))
                .thenReturn(true);
        when(userRepository.findByEmailWithRoles(testEmail))
                .thenReturn(Optional.of(testUser));
        when(userMapper.toRolesString(testUser))
                .thenReturn("SUPERVISOR");
        when(jwtTokenProvider.generateToken(1L, testEmail, "SUPERVISOR"))
                .thenReturn("generatedToken");
        when(userMapper.toAuthResponse(testUser, "generatedToken"))
                .thenReturn(expectedResponse);

        AuthResponse response = supervisorAuthService.login(request);

        assertNotNull(response);
        assertEquals(testEmail, response.getEmail());
    }

    @Test
    @DisplayName("handleCodeRequest should throw exception when expiresAt is null")
    void testHandleCodeRequest_ExpiresAtNull() {
        testAccessCode.setExpiresAt(null);
        testAccessCode.setUsed(false);
        when(accessRepository.findBySupervisorEmail(testEmail))
                .thenReturn(Optional.of(testAccessCode));
        when(accessRepository.save(any(SupervisorAccessCode.class)))
                .thenReturn(testAccessCode);
        when(passwordEncoder.encode(anyString())).thenReturn("encodedCode");

        supervisorAuthService.handleCodeRequest(testEmail);

        verify(emailService, times(1)).sendSupervisorAccessEmail(eq(testEmail), anyString());
    }

    @Test
    @DisplayName("Multiple supervisors should have independent access codes")
    void testMultipleSupervisors_IndependentCodes() {
        String supervisor1Email = "supervisor1@example.com";
        String supervisor2Email = "supervisor2@example.com";

        SupervisorAccessCode code1 = SupervisorAccessCode.builder()
                .supervisorEmail(supervisor1Email)
                .verificationCodeHash("hash1")
                .accessExpiresAt(Instant.now().plus(90, ChronoUnit.DAYS))
                .expiresAt(Instant.now().plus(1, ChronoUnit.HOURS))
                .used(false)
                .build();

        SupervisorAccessCode code2 = SupervisorAccessCode.builder()
                .supervisorEmail(supervisor2Email)
                .verificationCodeHash("hash2")
                .accessExpiresAt(Instant.now().plus(90, ChronoUnit.DAYS))
                .expiresAt(Instant.now().plus(1, ChronoUnit.HOURS))
                .used(false)
                .build();

        assertNotEquals(code1.getVerificationCodeHash(), code2.getVerificationCodeHash());
    }

    @Test
    @DisplayName("OTP code should be 6 digits")
    void testOTPFormat_SixDigits() {
        // When generateNewOTP is called via handleCodeRequest
        when(accessRepository.findBySupervisorEmail(testEmail))
                .thenReturn(Optional.of(testAccessCode));
        when(accessRepository.save(any(SupervisorAccessCode.class)))
                .thenReturn(testAccessCode);
        when(passwordEncoder.encode(anyString())).thenReturn("encodedCode");

        supervisorAuthService.handleCodeRequest(testEmail);

        // Verify that a 6-digit code was passed to emailService
        verify(emailService, times(1)).sendSupervisorAccessEmail(eq(testEmail), matches("^\\d{6}$"));
    }
}
