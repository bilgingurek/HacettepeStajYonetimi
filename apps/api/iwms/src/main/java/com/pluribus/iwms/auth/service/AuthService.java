package com.pluribus.iwms.auth.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final UserMapper userMapper;
    private final BlacklistedTokenRepository blacklistedTokenRepository;

    @Value("${app.token-expiration-minutes}")
    private int tokenExpirationMinutes;


    @Value("${app.dev-mode:true}")
    private boolean devMode;

    @Value("${app.frontend-url}")
    private String frontendUrl;

    // Step 1 — user enters email
    @Transactional
    public MessageResponse initiateLogin(InitiateLoginRequest request) {
        var optionalUser = userRepository.findByEmail(request.getEmail());
        log.info("Initiating login for email={}", request.getEmail());
        if (optionalUser.isEmpty()) {
            // Anti-enumeration — never reveal whether email exists
            return new MessageResponse("If this email is registered, you will receive a link shortly.");
        }

        User user = optionalUser.get();
        log.info("User found for email={}, accountStatus={}", user.getEmail(), user.getAccountStatus());
        if (!user.isEnabled()) {
            // SUSPENDED — don't reveal status
            return new MessageResponse("If this email is registered, you will receive a link shortly.");
        }
        log.info("User is enabled for email={}", user.getEmail());
        if (user.getAccountStatus() == AccountStatus.ACTIVE) {
            // Already activated — guide them to login
            return new MessageResponse("You already have an account. Please log in.");
        }

        // PENDING — send activation email
        tokenRepository.invalidateAllByUserId(user.getId());

        String rawToken = generateSecureToken();
        String tokenHash = hashToken(rawToken);

        PasswordResetToken token = PasswordResetToken.builder()
                .user(user)
                .tokenHash(tokenHash)
                .expiresAt(Instant.now().plusSeconds(tokenExpirationMinutes * 60L))
                .build();

        tokenRepository.save(token);

        if (devMode) {
            log.info("=================================================");
            log.info("DEV MODE — activation link for {}", user.getEmail());
            log.info("Token: {}", rawToken);
            log.info("Link : {}/set-password?token={}", frontendUrl, rawToken);
            log.info("=================================================");
        } else {
            emailService.sendActivationEmail(user.getEmail(), rawToken);
            log.info("Activation email sent to {}", user.getEmail());
        }

        return new MessageResponse("Activation link sent. Please check your email.");

    }

    // Forgot password — ACTIVE user requests a password reset
    @Transactional
    public MessageResponse forgotPassword(InitiateLoginRequest request) {
        log.info("Auth forgot-password requested for email={}", request.getEmail());
        var optionalUser = userRepository.findByEmail(request.getEmail());

        if (optionalUser.isEmpty()) {
            log.warn("Forgot-password requested for unknown email={}", request.getEmail());
            return new MessageResponse("If this email is registered, you will receive a link shortly.");
        }

        User user = optionalUser.get();

        if (!user.isEnabled()) {
            return new MessageResponse("If this email is registered, you will receive a link shortly.");
        }

        if (user.getAccountStatus() == AccountStatus.PENDING) {
            // Not activated yet — do not treat as normal forgot-password flow
            log.warn("Forgot-password attempted for pending account email={}", request.getEmail());
            throw new AccountNotActiveException();
        }

        // ACTIVE — send password reset email
        tokenRepository.invalidateAllByUserId(user.getId());

        String rawToken = generateSecureToken();
        String tokenHash = hashToken(rawToken);

        PasswordResetToken token = PasswordResetToken.builder()
                .user(user)
                .tokenHash(tokenHash)
                .expiresAt(Instant.now().plusSeconds(tokenExpirationMinutes * 60L))
                .build();

        tokenRepository.save(token);

        if (devMode) {
            log.info("=================================================");
            log.info("DEV MODE — password reset link for {}", user.getEmail());
            log.info("Token: {}", rawToken);
            log.info("Link : {}/set-password?token={}", "http://localhost:5173", rawToken);
            log.info("=================================================");
        } else {
            emailService.sendPasswordResetEmail(user.getEmail(), rawToken);
            log.info("Password reset email sent to {}", user.getEmail());
        }

        return new MessageResponse("Password reset link sent. Please check your email.");
    }

    // verify token - frontend verifies token before showing set-password form
    @Transactional(readOnly = true)
    public MessageResponse verifyToken(String rawToken) {
        log.info("Auth token verification requested");
        String tokenHash = hashToken(rawToken);

        PasswordResetToken token = tokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(InvalidTokenException::new);

        if (!token.isValid()) {
            throw new InvalidTokenException();
        }

        return new MessageResponse("Token is valid");
    }

    // set password — user sets their password - works for both activation and reset
    @Transactional
    public MessageResponse setPassword(SetPasswordRequest request) {
        log.info("Auth set password requested for token");
        if (!request.getPassword().equals(request.getPasswordConfirm())) {
            log.warn("Set-password failed because passwords do not match");
            throw new IllegalArgumentException("Passwords do not match");
        }

        String tokenHash = hashToken(request.getToken());

        PasswordResetToken resetToken = tokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(InvalidTokenException::new);

        if (!resetToken.isValid()) {
            throw new InvalidTokenException();
        }

        User user = resetToken.getUser();
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setAccountStatus(AccountStatus.ACTIVE);
        userRepository.save(user);

        resetToken.setUsed(true);
        tokenRepository.save(resetToken);

        log.info("Password set and account activated for {}", user.getEmail());

        return new MessageResponse("Password set successfully. You can now log in.");
    }

    // normal login
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        log.info("Auth login attempt for email={}", request.getEmail());
        System.out.println("Password hash in DB: " );

        User user = userRepository.findByEmailWithRoles(request.getEmail())
                .orElseThrow(InvalidCredentialsException::new);
        System.out.println("Password hash in DB: " + user.getPasswordHash());

        if (user.getAccountStatus() == AccountStatus.SUSPENDED) {
            throw new AccountSuspendedException();
        }
        System.out.println("Password hash in DB: " + user.getPasswordHash());

        if (user.getAccountStatus() == AccountStatus.PENDING) {
            throw new AccountNotActiveException();
        }
        System.out.println("Password hash in DB: " + user.getPasswordHash());

        if (!user.hasSetPassword()) {
            throw new PendingSetupException();
        }
        System.out.println("Password hash in DB: " + user.getPasswordHash());

        if (!user.isActive()) {
            throw new AccountNotActiveException();
        }
        System.out.println("Password hash in DB: " + user.getPasswordHash());
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }

        String rolesString = userMapper.toRolesString(user);
        String token = jwtTokenProvider.generateToken(user.getId(), user.getEmail(), rolesString);

        log.info("Successful login for {}", user.getEmail());

        return userMapper.toAuthResponse(user, token);
    }

    // Me — rehydrate auth state from token
    @Transactional(readOnly = true)
    public AuthResponse me(String email) {
        log.info("Auth me request for email={}", email);
        User user = userRepository.findByEmailWithRoles(email)
                .orElseThrow(() -> new UserNotFoundException(email));

        String rolesString = userMapper.toRolesString(user);
        String token = jwtTokenProvider.generateToken(user.getId(), user.getEmail(), rolesString);

        return userMapper.toAuthResponse(user, token);
    }

    private String generateSecureToken() {
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String hashToken(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }

    @Transactional
    public MessageResponse logout(String token) {
        log.info("Auth logout requested");
        // Token'ın içindeki son kullanma tarihini al
        Instant expiry = jwtTokenProvider.extractExpiration(token).toInstant();
        
        BlacklistedToken blacklistedToken = BlacklistedToken.builder()
                .token(token)
                .expiryDate(expiry)
                .build();
                
        blacklistedTokenRepository.save(blacklistedToken);
        
        log.info("Token blacklisted successfully");
        return new MessageResponse("Logged out successfully");
    }
}