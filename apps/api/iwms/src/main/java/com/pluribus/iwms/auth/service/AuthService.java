package com.pluribus.iwms.auth.service;

import com.pluribus.iwms.auth.domain.AccountStatus;
import com.pluribus.iwms.auth.domain.PasswordResetToken;
import com.pluribus.iwms.auth.domain.User;
import com.pluribus.iwms.auth.dto.request.InitiateLoginRequest;
import com.pluribus.iwms.auth.dto.request.LoginRequest;
import com.pluribus.iwms.auth.dto.request.SetPasswordRequest;
import com.pluribus.iwms.auth.dto.response.AuthResponse;
import com.pluribus.iwms.auth.dto.response.MessageResponse;
import com.pluribus.iwms.auth.exception.AccountNotActiveException;
import com.pluribus.iwms.auth.exception.InvalidCredentialsException;
import com.pluribus.iwms.auth.exception.PendingSetupException;
import com.pluribus.iwms.auth.exception.InvalidTokenException;
import com.pluribus.iwms.auth.exception.UserNotFoundException;
import com.pluribus.iwms.auth.mapper.UserMapper;
import com.pluribus.iwms.auth.repository.PasswordResetTokenRepository;
import com.pluribus.iwms.auth.repository.UserRepository;
import com.pluribus.iwms.auth.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;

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

    @Value("${app.token-expiration-minutes}")
    private int tokenExpirationMinutes;

    // Step 1 — user enters email
    @Transactional
    public MessageResponse initiateLogin(InitiateLoginRequest request) {
        userRepository.findByEmail(request.getEmail()).ifPresent(user -> {
            if (!user.isEnabled()) return;

            tokenRepository.invalidateAllByUserId(user.getId());

            String rawToken = generateSecureToken();
            String tokenHash = hashToken(rawToken);

            PasswordResetToken token = PasswordResetToken.builder()
                    .user(user)
                    .tokenHash(tokenHash)
                    .expiresAt(Instant.now().plusSeconds(tokenExpirationMinutes * 60L))
                    .build();

            tokenRepository.save(token);
            emailService.sendActivationEmail(user.getEmail(), rawToken);

            log.info("Login initiation email sent to {}", user.getEmail());
        });

        return new MessageResponse("If this email is registered, you will receive a link shortly");
    }

    // Step 2 — frontend verifies token before showing set-password form
    @Transactional(readOnly = true)
    public MessageResponse verifyToken(String rawToken) {
        String tokenHash = hashToken(rawToken);

        PasswordResetToken token = tokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(InvalidTokenException::new);

        if (!token.isValid()) {
            throw new InvalidTokenException();
        }

        return new MessageResponse("Token is valid");
    }

    // Step 3 — user sets their password
    @Transactional
    public MessageResponse setPassword(SetPasswordRequest request) {
        if (!request.getPassword().equals(request.getPasswordConfirm())) {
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

    // Step 4 — normal login
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmailWithRoles(request.getEmail())
                .orElseThrow(InvalidCredentialsException::new);

        if (!user.hasSetPassword()) {
            throw new PendingSetupException();
        }

        if (!user.isActive()) {
            throw new AccountNotActiveException();
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }

        String rolesString = userMapper.toRolesString(user);
        String token = jwtTokenProvider.generateToken(user.getId(), user.getEmail(), rolesString);

        log.info("Successful login for {}", user.getEmail());

        return userMapper.toAuthResponse(user, token);
    }

    // Step 5 — rehydrate auth state from token
    @Transactional(readOnly = true)
    public AuthResponse me(String email) {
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
}