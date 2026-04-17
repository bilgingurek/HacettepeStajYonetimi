package com.pluribus.iwms.auth.test_services;

import java.time.Instant;
import java.util.Date;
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
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import com.pluribus.iwms.auth.domain.AccountStatus;
import com.pluribus.iwms.auth.domain.BlacklistedToken;
import com.pluribus.iwms.auth.domain.PasswordResetToken;
import com.pluribus.iwms.auth.domain.User;
import com.pluribus.iwms.auth.dto.request.InitiateLoginRequest;
import com.pluribus.iwms.auth.dto.request.LoginRequest;
import com.pluribus.iwms.auth.dto.request.SetPasswordRequest;
import com.pluribus.iwms.auth.dto.response.AuthResponse;
import com.pluribus.iwms.auth.dto.response.MessageResponse;
import com.pluribus.iwms.auth.exception.AccountNotActiveException;
import com.pluribus.iwms.auth.exception.AccountSuspendedException;
import com.pluribus.iwms.auth.exception.InvalidCredentialsException;
import com.pluribus.iwms.auth.exception.InvalidTokenException;
import com.pluribus.iwms.auth.exception.PendingSetupException;
import com.pluribus.iwms.auth.exception.UserNotFoundException;
import com.pluribus.iwms.auth.mapper.UserMapper;
import com.pluribus.iwms.auth.repository.BlacklistedTokenRepository;
import com.pluribus.iwms.auth.repository.PasswordResetTokenRepository;
import com.pluribus.iwms.auth.repository.UserRepository;
import com.pluribus.iwms.auth.security.JwtTokenProvider;
import com.pluribus.iwms.auth.service.AuthService;
import com.pluribus.iwms.auth.service.EmailService;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthService Unit Tests")
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordResetTokenRepository tokenRepository;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private EmailService emailService;

    @Mock
    private UserMapper userMapper;

    @Mock
    private BlacklistedTokenRepository blacklistedTokenRepository;

    @InjectMocks
    private AuthService authService;

    private User testUser;
    private InitiateLoginRequest initiateLoginRequest;
    private LoginRequest loginRequest;

    @BeforeEach
    void setUp() {
        // Set configuration values using reflection
        ReflectionTestUtils.setField(authService, "tokenExpirationMinutes", 15);
        ReflectionTestUtils.setField(authService, "devMode", false);
        ReflectionTestUtils.setField(authService, "frontendUrl", "http://localhost:5173");

        // Create test user
        testUser = User.builder()
                .id(1L)
                .email("test@example.com")
                .passwordHash("hashedPassword123")
                .accountStatus(AccountStatus.ACTIVE)
                .enabled(true)
                .build();

        // Create test requests
        initiateLoginRequest = new InitiateLoginRequest();
        ReflectionTestUtils.setField(initiateLoginRequest, "email", "test@example.com");
        
        loginRequest = new LoginRequest();
        ReflectionTestUtils.setField(loginRequest, "email", "test@example.com");
        ReflectionTestUtils.setField(loginRequest, "password", "password123");
    }

    // ==================== initiateLogin Tests ====================

    @Test
    @DisplayName("initiateLogin should return error message when email not found")
    void testInitiateLogin_UserNotFound() {
        when(userRepository.findByEmail("unknown@example.com")).thenReturn(Optional.empty());

        InitiateLoginRequest request = new InitiateLoginRequest();
        ReflectionTestUtils.setField(request, "email", "unknown@example.com");
        MessageResponse response = authService.initiateLogin(request);

        assertEquals("If this email is registered, you will receive a link shortly.", response.getMessage());
        verify(userRepository, times(1)).findByEmail("unknown@example.com");
    }

    @Test
    @DisplayName("initiateLogin should return error message when user is disabled")
    void testInitiateLogin_UserDisabled() {
        testUser.setEnabled(false);
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));

        MessageResponse response = authService.initiateLogin(initiateLoginRequest);

        assertEquals("If this email is registered, you will receive a link shortly.", response.getMessage());
        verify(tokenRepository, never()).save(any());
    }

    @Test
    @DisplayName("initiateLogin should guide active users to login")
    void testInitiateLogin_UserAlreadyActive() {
        testUser.setAccountStatus(AccountStatus.ACTIVE);
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));

        MessageResponse response = authService.initiateLogin(initiateLoginRequest);

        assertEquals("You already have an account. Please log in.", response.getMessage());
    }

    @Test
    @DisplayName("initiateLogin should send activation email for pending users")
    void testInitiateLogin_PendingUser() {
        testUser.setAccountStatus(AccountStatus.PENDING);
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));
        when(tokenRepository.save(any(PasswordResetToken.class))).thenReturn(new PasswordResetToken());

        MessageResponse response = authService.initiateLogin(initiateLoginRequest);

        assertEquals("Activation link sent. Please check your email.", response.getMessage());
        verify(tokenRepository, times(1)).invalidateAllByUserId(1L);
        verify(tokenRepository, times(1)).save(any(PasswordResetToken.class));
        verify(emailService, times(1)).sendActivationEmail(eq("test@example.com"), anyString());
    }

    // ==================== forgotPassword Tests ====================

    @Test
    @DisplayName("forgotPassword should return error for unknown email")
    void testForgotPassword_UserNotFound() {
        when(userRepository.findByEmail("unknown@example.com")).thenReturn(Optional.empty());

        InitiateLoginRequest request = new InitiateLoginRequest();
        ReflectionTestUtils.setField(request, "email", "unknown@example.com");
        MessageResponse response = authService.forgotPassword(request);

        assertEquals("If this email is registered, you will receive a link shortly.", response.getMessage());
    }

    @Test
    @DisplayName("forgotPassword should return error when user disabled")
    void testForgotPassword_UserDisabled() {
        testUser.setEnabled(false);
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));

        MessageResponse response = authService.forgotPassword(initiateLoginRequest);

        assertEquals("If this email is registered, you will receive a link shortly.", response.getMessage());
    }

    @Test
    @DisplayName("forgotPassword should throw exception for pending users")
    void testForgotPassword_PendingUser() {
        testUser.setAccountStatus(AccountStatus.PENDING);
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));

        assertThrows(AccountNotActiveException.class, () -> authService.forgotPassword(initiateLoginRequest));
    }

    @Test
    @DisplayName("forgotPassword should send reset email for active users")
    void testForgotPassword_ActiveUser() {
        testUser.setAccountStatus(AccountStatus.ACTIVE);
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));
        when(tokenRepository.save(any(PasswordResetToken.class))).thenReturn(new PasswordResetToken());

        MessageResponse response = authService.forgotPassword(initiateLoginRequest);

        assertEquals("Password reset link sent. Please check your email.", response.getMessage());
        verify(tokenRepository, times(1)).invalidateAllByUserId(1L);
        verify(emailService, times(1)).sendPasswordResetEmail(eq("test@example.com"), anyString());
    }

    // ==================== verifyToken Tests ====================

    @Test
    @DisplayName("verifyToken should return valid message for valid token")
    void testVerifyToken_ValidToken() {
        PasswordResetToken resetToken = PasswordResetToken.builder()
                .user(testUser)
                .expiresAt(Instant.now().plusSeconds(3600))
                .used(false)
                .build();

        when(tokenRepository.findByTokenHash(anyString())).thenReturn(Optional.of(resetToken));

        MessageResponse response = authService.verifyToken("validToken");

        assertEquals("Token is valid", response.getMessage());
    }

    @Test
    @DisplayName("verifyToken should throw InvalidTokenException for invalid token")
    void testVerifyToken_InvalidToken() {
        when(tokenRepository.findByTokenHash(anyString())).thenReturn(Optional.empty());

        assertThrows(InvalidTokenException.class, () -> authService.verifyToken("invalidToken"));
    }

    @Test
    @DisplayName("verifyToken should throw InvalidTokenException for expired token")
    void testVerifyToken_ExpiredToken() {
        PasswordResetToken resetToken = PasswordResetToken.builder()
                .user(testUser)
                .expiresAt(Instant.now().minusSeconds(3600))
                .used(false)
                .build();

        when(tokenRepository.findByTokenHash(anyString())).thenReturn(Optional.of(resetToken));

        assertThrows(InvalidTokenException.class, () -> authService.verifyToken("expiredToken"));
    }

    // ==================== setPassword Tests ====================

    @Test
    @DisplayName("setPassword should throw exception when passwords don't match")
    void testSetPassword_PasswordsMismatch() {
        SetPasswordRequest request = new SetPasswordRequest();
        ReflectionTestUtils.setField(request, "token", "token");
        ReflectionTestUtils.setField(request, "password", "password123");
        ReflectionTestUtils.setField(request, "passwordConfirm", "differentPassword");

        assertThrows(IllegalArgumentException.class, () -> authService.setPassword(request));
    }

    @Test
    @DisplayName("setPassword should throw InvalidTokenException for invalid token")
    void testSetPassword_InvalidToken() {
        SetPasswordRequest request = new SetPasswordRequest();
        ReflectionTestUtils.setField(request, "token", "invalidToken");
        ReflectionTestUtils.setField(request, "password", "password123");
        ReflectionTestUtils.setField(request, "passwordConfirm", "password123");

        when(tokenRepository.findByTokenHash(anyString())).thenReturn(Optional.empty());

        assertThrows(InvalidTokenException.class, () -> authService.setPassword(request));
    }

    @Test
    @DisplayName("setPassword should throw InvalidTokenException for expired token")
    void testSetPassword_ExpiredToken() {
        PasswordResetToken resetToken = PasswordResetToken.builder()
                .user(testUser)
                .expiresAt(Instant.now().minusSeconds(3600))
                .used(false)
                .build();

        SetPasswordRequest request = new SetPasswordRequest();
        ReflectionTestUtils.setField(request, "token", "token");
        ReflectionTestUtils.setField(request, "password", "password123");
        ReflectionTestUtils.setField(request, "passwordConfirm", "password123");

        when(tokenRepository.findByTokenHash(anyString())).thenReturn(Optional.of(resetToken));

        assertThrows(InvalidTokenException.class, () -> authService.setPassword(request));
    }

    @Test
    @DisplayName("setPassword should update password and activate account")
    void testSetPassword_Success() {
        PasswordResetToken resetToken = PasswordResetToken.builder()
                .user(testUser)
                .expiresAt(Instant.now().plusSeconds(3600))
                .used(false)
                .build();

        SetPasswordRequest request = new SetPasswordRequest();
        ReflectionTestUtils.setField(request, "token", "validToken");
        ReflectionTestUtils.setField(request, "password", "newPassword123");
        ReflectionTestUtils.setField(request, "passwordConfirm", "newPassword123");

        when(tokenRepository.findByTokenHash(anyString())).thenReturn(Optional.of(resetToken));
        when(passwordEncoder.encode("newPassword123")).thenReturn("hashedNewPassword");
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        when(tokenRepository.save(any(PasswordResetToken.class))).thenReturn(resetToken);

        MessageResponse response = authService.setPassword(request);

        assertEquals("Password set successfully. You can now log in.", response.getMessage());
        assertTrue(resetToken.isUsed());
        assertEquals(AccountStatus.ACTIVE, testUser.getAccountStatus());
        verify(userRepository, times(1)).save(any(User.class));
        verify(tokenRepository, times(1)).save(any(PasswordResetToken.class));
    }

    // ==================== login Tests ====================

    @Test
    @DisplayName("login should throw InvalidCredentialsException for unknown email")
    void testLogin_UnknownEmail() {
        LoginRequest unknownRequest = new LoginRequest();
        ReflectionTestUtils.setField(unknownRequest, "email", "unknown@example.com");
        ReflectionTestUtils.setField(unknownRequest, "password", "password123");

        when(userRepository.findByEmailWithRoles("unknown@example.com")).thenReturn(Optional.empty());

        assertThrows(InvalidCredentialsException.class, () -> authService.login(unknownRequest));
    }

    @Test
    @DisplayName("login should throw AccountSuspendedException for suspended users")
    void testLogin_SuspendedUser() {
        testUser.setAccountStatus(AccountStatus.SUSPENDED);
        when(userRepository.findByEmailWithRoles("test@example.com")).thenReturn(Optional.of(testUser));

        assertThrows(AccountSuspendedException.class, () -> authService.login(loginRequest));
    }

    @Test
    @DisplayName("login should throw AccountNotActiveException for pending users")
    void testLogin_PendingUser() {
        testUser.setAccountStatus(AccountStatus.PENDING);
        when(userRepository.findByEmailWithRoles("test@example.com")).thenReturn(Optional.of(testUser));

        assertThrows(AccountNotActiveException.class, () -> authService.login(loginRequest));
    }

    @Test
    @DisplayName("login should throw PendingSetupException when password not set")
    void testLogin_PasswordNotSet() {
        testUser.setAccountStatus(AccountStatus.ACTIVE);
        testUser.setPasswordHash(null);
        when(userRepository.findByEmailWithRoles("test@example.com")).thenReturn(Optional.of(testUser));

        assertThrows(PendingSetupException.class, () -> authService.login(loginRequest));
    }

    @Test
    @DisplayName("login should throw InvalidCredentialsException for wrong password")
    void testLogin_WrongPassword() {
        when(userRepository.findByEmailWithRoles("test@example.com")).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("password123", "hashedPassword123")).thenReturn(false);

        assertThrows(InvalidCredentialsException.class, () -> authService.login(loginRequest));
    }

    @Test
    @DisplayName("login should return AuthResponse on successful login")
    void testLogin_Success() {
        AuthResponse expectedResponse = AuthResponse.builder()
                .userId(1L)
                .email("test@example.com")
                .token("generatedToken")
                .build();

        when(userRepository.findByEmailWithRoles("test@example.com")).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("password123", "hashedPassword123")).thenReturn(true);
        when(userMapper.toRolesString(testUser)).thenReturn("USER");
        when(jwtTokenProvider.generateToken(1L, "test@example.com", "USER")).thenReturn("generatedToken");
        when(userMapper.toAuthResponse(testUser, "generatedToken")).thenReturn(expectedResponse);

        AuthResponse response = authService.login(loginRequest);

        assertNotNull(response);
        assertEquals("test@example.com", response.getEmail());
        assertEquals("generatedToken", response.getToken());
        verify(userRepository, times(1)).findByEmailWithRoles("test@example.com");
    }

    // ==================== me Tests ====================

    @Test
    @DisplayName("me should throw UserNotFoundException for unknown email")
    void testMe_UserNotFound() {
        when(userRepository.findByEmailWithRoles("unknown@example.com")).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> authService.me("unknown@example.com"));
    }

    @Test
    @DisplayName("me should return AuthResponse with new token")
    void testMe_Success() {
        AuthResponse expectedResponse = AuthResponse.builder()
                .userId(1L)
                .email("test@example.com")
                .token("newToken")
                .build();

        when(userRepository.findByEmailWithRoles("test@example.com")).thenReturn(Optional.of(testUser));
        when(userMapper.toRolesString(testUser)).thenReturn("USER");
        when(jwtTokenProvider.generateToken(1L, "test@example.com", "USER")).thenReturn("newToken");
        when(userMapper.toAuthResponse(testUser, "newToken")).thenReturn(expectedResponse);

        AuthResponse response = authService.me("test@example.com");

        assertNotNull(response);
        assertEquals("test@example.com", response.getEmail());
        assertEquals("newToken", response.getToken());
    }

    // ==================== logout Tests ====================

    @Test
    @DisplayName("logout should blacklist token")
    void testLogout_Success() {
        String token = "jwtToken";
        Date expiryDate = new Date(System.currentTimeMillis() + 3600000);

        when(jwtTokenProvider.extractExpiration(token)).thenReturn(expiryDate);
        when(blacklistedTokenRepository.save(any(BlacklistedToken.class))).thenReturn(new BlacklistedToken());

        MessageResponse response = authService.logout(token);

        assertEquals("Logged out successfully", response.getMessage());
        verify(blacklistedTokenRepository, times(1)).save(any(BlacklistedToken.class));
    }

    // ==================== Edge Cases and Integration Tests ====================

    @Test
    @DisplayName("generateSecureToken should produce different tokens")
    void testGenerateSecureToken_Uniqueness() throws Exception {
        // Use reflection to access private method
        java.lang.reflect.Method method = AuthService.class.getDeclaredMethod("generateSecureToken");
        method.setAccessible(true);

        String token1 = (String) method.invoke(authService);
        String token2 = (String) method.invoke(authService);

        assertNotEquals(token1, token2);
        assertTrue(token1.length() > 0);
        assertTrue(token2.length() > 0);
    }

    @Test
    @DisplayName("hashToken should produce consistent hash for same token")
    void testHashToken_Consistency() throws Exception {
        java.lang.reflect.Method method = AuthService.class.getDeclaredMethod("hashToken", String.class);
        method.setAccessible(true);

        String rawToken = "testToken";
        String hash1 = (String) method.invoke(authService, rawToken);
        String hash2 = (String) method.invoke(authService, rawToken);

        assertEquals(hash1, hash2);
    }

    @Test
    @DisplayName("Full login flow with pending account")
    void testFullFlow_PendingToActiveLogin() {
        // Step 1: Initiate login for pending user
        testUser.setAccountStatus(AccountStatus.PENDING);
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));
        when(tokenRepository.save(any(PasswordResetToken.class))).thenReturn(new PasswordResetToken());

        MessageResponse initResponse = authService.initiateLogin(initiateLoginRequest);
        assertEquals("Activation link sent. Please check your email.", initResponse.getMessage());

        // Step 2: Set password (simulating token verification internally)
        PasswordResetToken resetToken = PasswordResetToken.builder()
                .user(testUser)
                .expiresAt(Instant.now().plusSeconds(3600))
                .used(false)
                .build();

        SetPasswordRequest passwordRequest = new SetPasswordRequest();
        ReflectionTestUtils.setField(passwordRequest, "token", "validToken");
        ReflectionTestUtils.setField(passwordRequest, "password", "newPassword123");
        ReflectionTestUtils.setField(passwordRequest, "passwordConfirm", "newPassword123");

        when(tokenRepository.findByTokenHash(anyString())).thenReturn(Optional.of(resetToken));
        when(passwordEncoder.encode("newPassword123")).thenReturn("hashedNewPassword");
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        testUser.setAccountStatus(AccountStatus.ACTIVE);
        testUser.setPasswordHash("hashedNewPassword");

        MessageResponse setPasswordResponse = authService.setPassword(passwordRequest);
        assertEquals("Password set successfully. You can now log in.", setPasswordResponse.getMessage());

        // Step 3: Login (user now active)
        AuthResponse loginResponse = AuthResponse.builder()
                .userId(1L)
                .email("test@example.com")
                .token("generatedToken")
                .build();

        when(userRepository.findByEmailWithRoles("test@example.com")).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("newPassword123", "hashedNewPassword")).thenReturn(true);
        when(userMapper.toRolesString(any(User.class))).thenReturn("USER");
        when(jwtTokenProvider.generateToken(any(Long.class), anyString(), anyString())).thenReturn("generatedToken");
        when(userMapper.toAuthResponse(any(User.class), anyString())).thenReturn(loginResponse);

        LoginRequest activeUserLogin = new LoginRequest();
        ReflectionTestUtils.setField(activeUserLogin, "email", "test@example.com");
        ReflectionTestUtils.setField(activeUserLogin, "password", "newPassword123");

        AuthResponse finalResponse = authService.login(activeUserLogin);

        assertNotNull(finalResponse);
        assertEquals("test@example.com", finalResponse.getEmail());
        assertEquals("generatedToken", finalResponse.getToken());
    }
}
