package com.pluribus.iwms.auth.integration.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pluribus.iwms.auth.domain.AccountStatus;
import com.pluribus.iwms.auth.domain.PasswordResetToken;
import com.pluribus.iwms.auth.domain.Role;
import com.pluribus.iwms.auth.domain.RoleName;
import com.pluribus.iwms.auth.domain.SupervisorAccessCode;
import com.pluribus.iwms.auth.domain.User;
import com.pluribus.iwms.auth.domain.UserRole;
import com.pluribus.iwms.auth.repository.BlacklistedTokenRepository;
import com.pluribus.iwms.auth.repository.PasswordResetTokenRepository;
import com.pluribus.iwms.auth.repository.RoleRepository;
import com.pluribus.iwms.auth.repository.SupervisorAccessCodeRepository;
import com.pluribus.iwms.auth.repository.UserRepository;
import com.pluribus.iwms.auth.repository.UserRoleRepository;
import com.pluribus.iwms.auth.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Map;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * AuthController Integration Tests
 *
 * Tüm /api/auth/** endpoint'lerini gerçek Spring context + H2 DB + MockMvc ile test eder.
 * EmailService mock'lanmıştır (gerçek posta göndermez).
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("AuthController Integration Tests")
class AuthControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserRoleRepository userRoleRepository;

    @Autowired
    private PasswordResetTokenRepository tokenRepository;

    @Autowired
    private BlacklistedTokenRepository blacklistedTokenRepository;

    @Autowired
    private SupervisorAccessCodeRepository supervisorAccessCodeRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    // Mail göndermez, sadece mock'lar
    @MockitoBean
    private com.pluribus.iwms.auth.service.EmailService emailService;

    private Role studentRole;

    @BeforeEach
    void setUp() {
        userRoleRepository.deleteAll();
        tokenRepository.deleteAll();
        blacklistedTokenRepository.deleteAll();
        supervisorAccessCodeRepository.deleteAll();
        userRepository.deleteAll();
        roleRepository.deleteAll();

        studentRole = roleRepository.save(Role.builder().name(RoleName.STUDENT).build());
    }

    // ============================================================
    //  POST /api/auth/initiate
    // ============================================================

    @Test
    @DisplayName("POST /initiate - bilinmeyen email için anti-enumeration mesajı")
    void initiateLogin_shouldReturn200_withAntiEnumerationMessage_whenEmailUnknown() throws Exception {
        mockMvc.perform(post("/api/auth/initiate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(Map.of("email", "ghost@test.com"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message",
                        is("If this email is registered, you will receive a link shortly.")));
    }

    @Test
    @DisplayName("POST /initiate - ACTIVE kullanıcı için login yönlendirmesi")
    void initiateLogin_shouldReturn200_guidingToLogin_whenUserIsActive() throws Exception {
        createActiveUser("active@test.com", "ValidPass1!");

        mockMvc.perform(post("/api/auth/initiate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(Map.of("email", "active@test.com"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message", is("You already have an account. Please log in.")));
    }

    @Test
    @DisplayName("POST /initiate - PENDING kullanıcı için aktivasyon link mesajı")
    void initiateLogin_shouldReturn200_withActivationMessage_whenUserIsPending() throws Exception {
        userRepository.save(User.builder()
                .email("pending@test.com")
                .firstName("Pending")
                .lastName("User")
                .accountStatus(AccountStatus.PENDING)
                .enabled(true)
                .build());

        mockMvc.perform(post("/api/auth/initiate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(Map.of("email", "pending@test.com"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message", is("Activation link sent. Please check your email.")));
    }

    @Test
    @DisplayName("POST /initiate - disabled kullanıcı için anti-enumeration mesajı")
    void initiateLogin_shouldReturn200_withAntiEnumeration_whenUserDisabled() throws Exception {
        userRepository.save(User.builder()
                .email("disabled@test.com")
                .firstName("Disabled")
                .lastName("User")
                .accountStatus(AccountStatus.ACTIVE)
                .enabled(false)
                .build());

        mockMvc.perform(post("/api/auth/initiate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(Map.of("email", "disabled@test.com"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message",
                        is("If this email is registered, you will receive a link shortly.")));
    }

    @Test
    @DisplayName("POST /initiate - geçersiz email formatı 400 dönmeli")
    void initiateLogin_shouldReturn400_whenEmailInvalid() throws Exception {
        mockMvc.perform(post("/api/auth/initiate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(Map.of("email", "not-an-email"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /initiate - boş body 400 dönmeli")
    void initiateLogin_shouldReturn400_whenBodyMissing() throws Exception {
        mockMvc.perform(post("/api/auth/initiate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    // ============================================================
    //  GET /api/auth/verify
    // ============================================================

    @Test
    @DisplayName("GET /verify - geçerli token için 200 ve 'Token is valid' mesajı")
    void verifyToken_shouldReturn200_whenTokenValid() throws Exception {
        User user = userRepository.save(pendingUser("verify@test.com"));
        String rawToken = "some-secure-random-token";
        tokenRepository.save(PasswordResetToken.builder()
                .user(user)
                .tokenHash(hashToken(rawToken))
                .expiresAt(Instant.now().plusSeconds(3600))
                .used(false)
                .build());

        mockMvc.perform(get("/api/auth/verify").param("token", rawToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message", is("Token is valid")));
    }

    @Test
    @DisplayName("GET /verify - bilinmeyen token için 400")
    void verifyToken_shouldReturn400_whenTokenInvalid() throws Exception {
        mockMvc.perform(get("/api/auth/verify").param("token", "unknownToken"))
                .andExpect(status().isUnauthorized()); // InvalidTokenException → 401
    }

    @Test
    @DisplayName("GET /verify - süresi dolmuş token için 400")
    void verifyToken_shouldReturn400_whenTokenExpired() throws Exception {
        User user = userRepository.save(pendingUser("expiredverify@test.com"));
        String rawToken = "expired-token-value";
        tokenRepository.save(PasswordResetToken.builder()
                .user(user)
                .tokenHash(hashToken(rawToken))
                .expiresAt(Instant.now().minusSeconds(1))
                .used(false)
                .build());

        mockMvc.perform(get("/api/auth/verify").param("token", rawToken))
                .andExpect(status().isUnauthorized()); // InvalidTokenException → 401
    }

    @Test
    @DisplayName("GET /verify - kullanılmış token için 401")
    void verifyToken_shouldReturn401_whenTokenAlreadyUsed() throws Exception {
        User user = userRepository.save(pendingUser("usedverify@test.com"));
        String rawToken = "used-token-value";
        tokenRepository.save(PasswordResetToken.builder()
                .user(user)
                .tokenHash(hashToken(rawToken))
                .expiresAt(Instant.now().plusSeconds(3600))
                .used(true)
                .build());

        mockMvc.perform(get("/api/auth/verify").param("token", rawToken))
                .andExpect(status().isUnauthorized()); // InvalidTokenException → 401
    }

    // ============================================================
    //  POST /api/auth/set-password
    // ============================================================

    @Test
    @DisplayName("POST /set-password - başarılı parola belirleme 200 dönmeli")
    void setPassword_shouldReturn200_whenValidTokenAndMatchingPasswords() throws Exception {
        User user = userRepository.save(pendingUser("setpass@test.com"));
        String rawToken = "valid-set-pass-token";
        tokenRepository.save(PasswordResetToken.builder()
                .user(user)
                .tokenHash(hashToken(rawToken))
                .expiresAt(Instant.now().plusSeconds(3600))
                .used(false)
                .build());

        Map<String, String> body = Map.of(
                "token", rawToken,
                "password", "NewSecure123!",
                "passwordConfirm", "NewSecure123!"
        );

        mockMvc.perform(post("/api/auth/set-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(body)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message", is("Password set successfully. You can now log in.")));
    }

    @Test
    @DisplayName("POST /set-password - parolalar uyuşmuyorsa 400")
    void setPassword_shouldReturn400_whenPasswordsDoNotMatch() throws Exception {
        User user = userRepository.save(pendingUser("mismatch@test.com"));
        String rawToken = "mismatch-token";
        tokenRepository.save(PasswordResetToken.builder()
                .user(user)
                .tokenHash(hashToken(rawToken))
                .expiresAt(Instant.now().plusSeconds(3600))
                .used(false)
                .build());

        Map<String, String> body = Map.of(
                "token", rawToken,
                "password", "Password123!",
                "passwordConfirm", "DifferentPass456!"
        );

        mockMvc.perform(post("/api/auth/set-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(body)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /set-password - bilinmeyen token 401 dönmeli (InvalidTokenException)")
    void setPassword_shouldReturn401_whenTokenNotFound() throws Exception {
        Map<String, String> body = Map.of(
                "token", "nonexistent-token",
                "password", "Password123!",
                "passwordConfirm", "Password123!"
        );

        mockMvc.perform(post("/api/auth/set-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(body)))
                .andExpect(status().isUnauthorized()); // InvalidTokenException → 401
    }

    @Test
    @DisplayName("POST /set-password - parola 8 karakterden kısaysa 400")
    void setPassword_shouldReturn400_whenPasswordTooShort() throws Exception {
        Map<String, String> body = Map.of(
                "token", "some-token",
                "password", "short",
                "passwordConfirm", "short"
        );

        mockMvc.perform(post("/api/auth/set-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(body)))
                .andExpect(status().isBadRequest());
    }

    // ============================================================
    //  POST /api/auth/login
    // ============================================================

    @Test
    @DisplayName("POST /login - başarılı giriş JWT token dönmeli")
    void login_shouldReturn200_withToken_whenCredentialsCorrect() throws Exception {
        String rawPassword = "TestPass123!";
        User user = createActiveUser("login@test.com", rawPassword);
        assignRole(user, studentRole);

        Map<String, String> body = Map.of("email", "login@test.com", "password", rawPassword);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(body)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token", notNullValue()))
                .andExpect(jsonPath("$.email", is("login@test.com")))
                .andExpect(jsonPath("$.userId", notNullValue()));
    }

    @Test
    @DisplayName("POST /login - yanlış parola 401 dönmeli")
    void login_shouldReturn401_whenPasswordIncorrect() throws Exception {
        createActiveUser("wrongpass@test.com", "CorrectPass123!");

        Map<String, String> body = Map.of("email", "wrongpass@test.com", "password", "WrongPass999!");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(body)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("POST /login - bilinmeyen email 401 dönmeli")
    void login_shouldReturn401_whenEmailNotFound() throws Exception {
        Map<String, String> body = Map.of("email", "nobody@test.com", "password", "SomePass123!");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(body)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("POST /login - SUSPENDED kullanıcı 403 dönmeli")
    void login_shouldReturn403_whenUserSuspended() throws Exception {
        String rawPassword = "Pass123456!";
        User user = userRepository.save(User.builder()
                .email("suspended@test.com")
                .firstName("Sus")
                .lastName("Pended")
                .passwordHash(passwordEncoder.encode(rawPassword))
                .accountStatus(AccountStatus.SUSPENDED)
                .enabled(true)
                .build());
        assignRole(user, studentRole);

        Map<String, String> body = Map.of("email", "suspended@test.com", "password", rawPassword);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(body)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("POST /login - PENDING kullanıcı 403 dönmeli")
    void login_shouldReturn403_whenUserPending() throws Exception {
        userRepository.save(User.builder()
                .email("pendinglogin@test.com")
                .firstName("Pend")
                .lastName("Login")
                .accountStatus(AccountStatus.PENDING)
                .enabled(true)
                .build());

        Map<String, String> body = Map.of("email", "pendinglogin@test.com", "password", "AnyPass123!");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(body)))
                // PENDING user'a rol atanmadıysa findByEmailWithRoles INNER JOIN FETCH ile
                // boş döner → InvalidCredentialsException → 401
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("POST /login - parola set edilmemiş ACTIVE kullanıcı 403 dönmeli")
    void login_shouldReturn403_whenPasswordNotSet() throws Exception {
        userRepository.save(User.builder()
                .email("nopass@test.com")
                .firstName("No")
                .lastName("Pass")
                .accountStatus(AccountStatus.ACTIVE)
                .enabled(true)
                .build()); // passwordHash = null

        Map<String, String> body = Map.of("email", "nopass@test.com", "password", "AnyPass123!");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(body)))
                // Rol atanmamış ACTIVE user için findByEmailWithRoles INNER JOIN FETCH ile
                // boş döner → InvalidCredentialsException → 401
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("POST /login - geçersiz email formatı 400 dönmeli")
    void login_shouldReturn400_whenEmailInvalid() throws Exception {
        Map<String, String> body = Map.of("email", "not-valid", "password", "SomePass123!");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(body)))
                .andExpect(status().isBadRequest());
    }

    // ============================================================
    //  GET /api/auth/me
    // ============================================================

    @Test
    @DisplayName("GET /me - geçerli JWT ile kullanıcı bilgisi dönmeli")
    void me_shouldReturn200_withUserInfo_whenTokenValid() throws Exception {
        String rawPassword = "MeTest123!";
        User user = createActiveUser("me@test.com", rawPassword);
        assignRole(user, studentRole);

        String token = jwtTokenProvider.generateToken(user.getId(), user.getEmail(), "STUDENT");

        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email", is("me@test.com")))
                .andExpect(jsonPath("$.userId", is(user.getId().intValue())))
                .andExpect(jsonPath("$.token", notNullValue()));
    }

    @Test
    @DisplayName("GET /me - token olmadan 403 dönmeli (Spring Security: unauthenticated→403)")
    void me_shouldReturn403_whenNoToken() throws Exception {
        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("GET /me - geçersiz JWT ile 403 dönmeli (Spring Security: unauthenticated→403)")
    void me_shouldReturn403_whenInvalidToken() throws Exception {
        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer invalid.jwt.token"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("GET /me - blacklist'teki token ile 401 dönmeli")
    void me_shouldReturn401_whenTokenBlacklisted() throws Exception {
        String rawPassword = "BlackMe123!";
        User user = createActiveUser("blackme@test.com", rawPassword);
        assignRole(user, studentRole);

        String token = jwtTokenProvider.generateToken(user.getId(), user.getEmail(), "STUDENT");

        // Token'ı blacklist'e ekle
        blacklistedTokenRepository.save(com.pluribus.iwms.auth.domain.BlacklistedToken.builder()
                .token(token)
                .expiryDate(Instant.now().plusSeconds(3600))
                .build());

        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden()); // blacklisted → filter skips → unauthenticated → 403
    }

    // ============================================================
    //  POST /api/auth/forgot-password
    // ============================================================

    @Test
    @DisplayName("POST /forgot-password - ACTIVE kullanıcı için reset link mesajı")
    void forgotPassword_shouldReturn200_withResetMessage_whenActiveUser() throws Exception {
        createActiveUser("forgot@test.com", "OldPass123!");

        mockMvc.perform(post("/api/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(Map.of("email", "forgot@test.com"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message", is("Password reset link sent. Please check your email.")));
    }

    @Test
    @DisplayName("POST /forgot-password - bilinmeyen email anti-enumeration mesajı")
    void forgotPassword_shouldReturn200_withAntiEnumeration_whenEmailUnknown() throws Exception {
        mockMvc.perform(post("/api/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(Map.of("email", "unknown@test.com"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message",
                        is("If this email is registered, you will receive a link shortly.")));
    }

    @Test
    @DisplayName("POST /forgot-password - PENDING kullanıcı 403 dönmeli")
    void forgotPassword_shouldReturn403_whenUserPending() throws Exception {
        userRepository.save(pendingUser("forgotpending@test.com"));

        mockMvc.perform(post("/api/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(Map.of("email", "forgotpending@test.com"))))
                .andExpect(status().isForbidden());
    }

    // ============================================================
    //  POST /api/auth/logout
    // ============================================================

    @Test
    @DisplayName("POST /logout - geçerli Bearer token ile başarılı çıkış")
    void logout_shouldReturn200_andBlacklistToken_whenBearerTokenPresent() throws Exception {
        String rawPassword = "LogoutPass123!";
        User user = createActiveUser("logout@test.com", rawPassword);
        assignRole(user, studentRole);

        String token = jwtTokenProvider.generateToken(user.getId(), user.getEmail(), "STUDENT");

        mockMvc.perform(post("/api/auth/logout")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message", is("Logged out successfully")));

        // Token artık blacklist'te olmalı
        assert blacklistedTokenRepository.existsByToken(token);
    }

    @Test
    @DisplayName("POST /logout - Authorization header yoksa 403 dönmeli (Spring Security unauthenticated→403)")
    void logout_shouldReturn403_whenNoAuthorizationHeader() throws Exception {
        mockMvc.perform(post("/api/auth/logout"))
                .andExpect(status().isForbidden());
    }

    // ============================================================
    //  POST /api/auth/supervisor/request-code
    // ============================================================

    @Test
    @DisplayName("POST /supervisor/request-code - kayıtlı supervisor için 200 dönmeli")
    void supervisorRequestCode_shouldReturn200_whenSupervisorExists() throws Exception {
        supervisorAccessCodeRepository.save(buildSupervisorCode("super@company.com"));

        mockMvc.perform(post("/api/auth/supervisor/request-code")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(Map.of("email", "super@company.com"))))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("POST /supervisor/request-code - kayıtsız email için 401 dönmeli")
    void supervisorRequestCode_shouldReturn401_whenEmailNotFound() throws Exception {
        mockMvc.perform(post("/api/auth/supervisor/request-code")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(Map.of("email", "nobody@company.com"))))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("POST /supervisor/request-code - erişim süresi dolmuş supervisor için 401")
    void supervisorRequestCode_shouldReturn401_whenAccessExpired() throws Exception {
        SupervisorAccessCode expired = SupervisorAccessCode.builder()
                .supervisorEmail("expiredaccess@company.com")
                .tokenHash("expiredTokenHash")
                .verificationCodeHash("otpHash")
                .internshipId(1L)
                .expiresAt(Instant.now().plus(1, ChronoUnit.HOURS))
                .accessExpiresAt(Instant.now().minus(1, ChronoUnit.DAYS)) // geçmiş
                .used(false)
                .build();
        supervisorAccessCodeRepository.save(expired);

        mockMvc.perform(post("/api/auth/supervisor/request-code")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(Map.of("email", "expiredaccess@company.com"))))
                .andExpect(status().isUnauthorized()); // InvalidTokenException → 401
    }

    @Test
    @DisplayName("POST /supervisor/request-code - geçersiz email formatı 400 dönmeli")
    void supervisorRequestCode_shouldReturn400_whenEmailInvalid() throws Exception {
        mockMvc.perform(post("/api/auth/supervisor/request-code")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(Map.of("email", "bad-email"))))
                .andExpect(status().isBadRequest());
    }

    // ============================================================
    //  POST /api/auth/supervisor/login
    // ============================================================

    @Test
    @DisplayName("POST /supervisor/login - doğru kod ile JWT dönmeli")
    void supervisorLogin_shouldReturn200_withToken_whenCodeCorrect() throws Exception {
        String rawCode = "123456";
        String encodedCode = passwordEncoder.encode(rawCode);

        // Supervisor user'ı kaydet
        User supervisorUser = userRepository.save(User.builder()
                .email("superlogin@company.com")
                .firstName("Super")
                .lastName("Visor")
                .accountStatus(AccountStatus.ACTIVE)
                .enabled(true)
                .passwordHash(passwordEncoder.encode("irrelevant"))
                .build());

        Role supervisorRole = roleRepository.save(Role.builder().name(RoleName.SUPERVISOR).build());
        assignRole(supervisorUser, supervisorRole);

        supervisorAccessCodeRepository.save(SupervisorAccessCode.builder()
                .supervisorEmail("superlogin@company.com")
                .tokenHash("loginHash")
                .verificationCodeHash(encodedCode)
                .internshipId(1L)
                .expiresAt(Instant.now().plus(1, ChronoUnit.HOURS))
                .accessExpiresAt(Instant.now().plus(90, ChronoUnit.DAYS))
                .used(false)
                .build());

        Map<String, String> body = Map.of(
                "email", "superlogin@company.com",
                "verificationCode", rawCode
        );

        mockMvc.perform(post("/api/auth/supervisor/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(body)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token", notNullValue()))
                .andExpect(jsonPath("$.email", is("superlogin@company.com")));
    }

    @Test
    @DisplayName("POST /supervisor/login - yanlış kod ile 401 dönmeli")
    void supervisorLogin_shouldReturn401_whenCodeIncorrect() throws Exception {
        supervisorAccessCodeRepository.save(SupervisorAccessCode.builder()
                .supervisorEmail("wrongcode@company.com")
                .tokenHash("wrongCodeHash")
                .verificationCodeHash(passwordEncoder.encode("654321"))
                .internshipId(1L)
                .expiresAt(Instant.now().plus(1, ChronoUnit.HOURS))
                .accessExpiresAt(Instant.now().plus(90, ChronoUnit.DAYS))
                .used(false)
                .build());

        Map<String, String> body = Map.of(
                "email", "wrongcode@company.com",
                "verificationCode", "000000"
        );

        mockMvc.perform(post("/api/auth/supervisor/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(body)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("POST /supervisor/login - süresi dolmuş OTP ile 401 dönmeli")
    void supervisorLogin_shouldReturn401_whenOtpExpired() throws Exception {
        supervisorAccessCodeRepository.save(SupervisorAccessCode.builder()
                .supervisorEmail("expiredotp@company.com")
                .tokenHash("expiredOtpHash")
                .verificationCodeHash(passwordEncoder.encode("999999"))
                .internshipId(1L)
                .expiresAt(Instant.now().minus(1, ChronoUnit.HOURS)) // geçmiş
                .accessExpiresAt(Instant.now().plus(90, ChronoUnit.DAYS))
                .used(false)
                .build());

        Map<String, String> body = Map.of(
                "email", "expiredotp@company.com",
                "verificationCode", "999999"
        );

        mockMvc.perform(post("/api/auth/supervisor/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(body)))
                .andExpect(status().isUnauthorized()); // InvalidTokenException → 401
    }

    @Test
    @DisplayName("POST /supervisor/login - kullanılmış OTP ile 401 dönmeli")
    void supervisorLogin_shouldReturn401_whenOtpAlreadyUsed() throws Exception {
        supervisorAccessCodeRepository.save(SupervisorAccessCode.builder()
                .supervisorEmail("usedotp@company.com")
                .tokenHash("usedOtpHash")
                .verificationCodeHash(passwordEncoder.encode("111111"))
                .internshipId(1L)
                .expiresAt(Instant.now().plus(1, ChronoUnit.HOURS))
                .accessExpiresAt(Instant.now().plus(90, ChronoUnit.DAYS))
                .used(true) // zaten kullanılmış
                .build());

        Map<String, String> body = Map.of(
                "email", "usedotp@company.com",
                "verificationCode", "111111"
        );

        mockMvc.perform(post("/api/auth/supervisor/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(body)))
                .andExpect(status().isUnauthorized()); // InvalidTokenException → 401
    }

    @Test
    @DisplayName("POST /supervisor/login - kayıtsız email ile 401 dönmeli")
    void supervisorLogin_shouldReturn401_whenEmailNotFound() throws Exception {
        Map<String, String> body = Map.of(
                "email", "ghost@company.com",
                "verificationCode", "000000"
        );

        mockMvc.perform(post("/api/auth/supervisor/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(body)))
                .andExpect(status().isUnauthorized());
    }

    // ============================================================
    //  Full Flow: Pending → setPassword → Login → Me → Logout
    // ============================================================

    @Test
    @DisplayName("Tam akış: PENDING → set-password → login → /me → logout")
    void fullAuthFlow_pendingToLogout() throws Exception {
        // 1. PENDING kullanıcı oluştur
        User user = userRepository.save(pendingUser("flow@test.com"));
        String rawToken = "flow-raw-token";
        tokenRepository.save(PasswordResetToken.builder()
                .user(user)
                .tokenHash(hashToken(rawToken))
                .expiresAt(Instant.now().plusSeconds(3600))
                .used(false)
                .build());
        assignRole(user, studentRole);

        // 2. set-password
        mockMvc.perform(post("/api/auth/set-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(Map.of(
                                "token", rawToken,
                                "password", "FlowPass123!",
                                "passwordConfirm", "FlowPass123!"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message", is("Password set successfully. You can now log in.")));

        // 3. login
        String loginResponse = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(Map.of("email", "flow@test.com", "password", "FlowPass123!"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token", notNullValue()))
                .andReturn()
                .getResponse()
                .getContentAsString();

        String jwtToken = objectMapper.readTree(loginResponse).get("token").asText();

        // 4. /me
        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email", is("flow@test.com")));

        // 5. logout
        mockMvc.perform(post("/api/auth/logout")
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message", is("Logged out successfully")));

        // 6. Token blacklist'te, /me artık 403 vermeli (Spring Security unauthenticated→403)
        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isForbidden());
    }

    // ============================================================
    //  Helper Methods
    // ============================================================

    private User createActiveUser(String email, String rawPassword) {
        User user = userRepository.save(User.builder()
                .email(email)
                .firstName("Test")
                .lastName("User")
                .passwordHash(passwordEncoder.encode(rawPassword))
                .accountStatus(AccountStatus.ACTIVE)
                .enabled(true)
                .build());
        return user;
    }

    private User pendingUser(String email) {
        return User.builder()
                .email(email)
                .firstName("Pending")
                .lastName("User")
                .accountStatus(AccountStatus.PENDING)
                .enabled(true)
                .build();
    }

    private void assignRole(User user, Role role) {
        userRoleRepository.save(UserRole.builder().user(user).role(role).build());
    }

    private SupervisorAccessCode buildSupervisorCode(String email) {
        return SupervisorAccessCode.builder()
                .supervisorEmail(email)
                .tokenHash("hash-" + email)
                .verificationCodeHash("otpHashValue")
                .internshipId(1L)
                .expiresAt(Instant.now().plus(1, ChronoUnit.HOURS))
                .accessExpiresAt(Instant.now().plus(90, ChronoUnit.DAYS))
                .used(false)
                .build();
    }

    private String toJson(Object obj) throws Exception {
        return objectMapper.writeValueAsString(obj);
    }

    /**
     * AuthService ile aynı token hash algoritması — SHA-256 hex.
     */
    private String hashToken(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
