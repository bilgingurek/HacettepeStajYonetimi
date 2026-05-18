package com.pluribus.iwms.auth.service;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pluribus.iwms.auth.domain.SupervisorAccessCode;
import com.pluribus.iwms.auth.domain.User;
import com.pluribus.iwms.auth.domain.Role;
import com.pluribus.iwms.auth.domain.RoleName;
import com.pluribus.iwms.auth.domain.UserRole;
import com.pluribus.iwms.auth.domain.AccountStatus;
import com.pluribus.iwms.auth.dto.request.SupervisorLoginRequest;
import com.pluribus.iwms.auth.dto.response.AuthResponse;
import com.pluribus.iwms.auth.exception.InvalidCredentialsException;
import com.pluribus.iwms.auth.exception.InvalidTokenException;
import com.pluribus.iwms.auth.exception.UserNotFoundException;
import com.pluribus.iwms.auth.mapper.UserMapper;
import com.pluribus.iwms.auth.repository.SupervisorAccessCodeRepository;
import com.pluribus.iwms.auth.repository.UserRepository;
import com.pluribus.iwms.auth.security.JwtTokenProvider;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class SupervisorAuthService {

    private final SupervisorAccessCodeRepository accessRepository;
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final EmailService emailService;

    /**
     * AŞAMA 1: Supervisor mailini girer. 
     * Genel erişim süresi (3 ay) ve OTP (1 saat) kontrol edilir.
     */
    @Transactional
    public void handleCodeRequest(String email) {
        log.info("Supervisor code request received for email={}", email);
        // 1. Koordinatör onaylı bir kayıt var mı?
        SupervisorAccessCode accessCode = accessRepository.findBySupervisorEmail(email)
                .orElseThrow(() -> new InvalidCredentialsException("No approved access found for this email."));

        // 2. 3 Ay Kontrolü (Genel Erişim Yetkisi)
        if (accessCode.getAccessExpiresAt() != null && accessCode.getAccessExpiresAt().isBefore(Instant.now())) {
            throw new InvalidTokenException("Your 3-month access period has ended. Please contact the coordinator.");
        }

        // Eğer ilk kez giriş yapılıyorsa accessExpiresAt'i şimdi set et (isteğe bağlı)
        if (accessCode.getAccessExpiresAt() == null) {
            accessCode.setAccessExpiresAt(Instant.now().plus(90, ChronoUnit.DAYS));
        }

        // 3. Akıllı Kod Kontrolü
        // Kullanılmamış ve süresi dolmamış bir kod varsa, yeni kod üretme (veya mevcutu tekrar at)
        if (!accessCode.isUsed() && accessCode.getExpiresAt() != null && accessCode.getExpiresAt().isAfter(Instant.now())) {
            // İstersen burada emailService.sendExistingOTP(email) gibi bir şey yapabilirsin.
            // Şimdilik sistemin "Zaten kodun var" demesi yerine akışın devamı için yeni kod üretelim 
            // ya da direkt return edelim. Genelde UX açısından yeni kod göndermek daha sağlıklıdır:
            generateNewOTP(accessCode, email);
        } else {
            // Kod süresi dolmuş veya kullanılmış, kesin yeni kod üretmeliyiz
            generateNewOTP(accessCode, email);
        }
    }

    private void generateNewOTP(SupervisorAccessCode accessCode, String email) {
        log.info("Generating new supervisor OTP for email={}", email);
        // 6 haneli yeni kod
        String rawCode = String.format("%06d", new SecureRandom().nextInt(999999));
        
        accessCode.setVerificationCodeHash(passwordEncoder.encode(rawCode));
        accessCode.setExpiresAt(Instant.now().plus(1, ChronoUnit.HOURS)); // 1 saat geçerli
        accessCode.setUsed(false);
        
        accessRepository.save(accessCode);

        // Terminale debug için yazdır (Mail gitmiyorsa buradan bakarsın)
        System.out.println("DEBUG - Supervisor OTP for " + email + " is: " + rawCode);

        // Mail gönder
        emailService.sendSupervisorAccessEmail(email, rawCode);
        log.info("Supervisor OTP sent for email={}", email);
    }

    /**
     * AŞAMA 2: Supervisor kodu girer ve login olur.
     */
    @Transactional
    public AuthResponse login(SupervisorLoginRequest request) {
        log.info("Supervisor login attempt for email={}", request.getEmail());
        String email = request.getEmail();
        String code = request.getVerificationCode();

        SupervisorAccessCode access = accessRepository.findBySupervisorEmail(email)
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or code."));

        // 3 Aylık genel süre dolmuş mu? (Login anında tekrar kontrol)
        if (access.getAccessExpiresAt() != null && access.getAccessExpiresAt().isBefore(Instant.now())) {
            log.warn("Supervisor access expired for email={}", email);
            throw new InvalidTokenException("Your access period has ended.");
        }

        // OTP geçerli mi? (1 saatlik süre ve kullanılmışlık kontrolü)
        if (access.isUsed() || access.getExpiresAt() == null || access.getExpiresAt().isBefore(Instant.now())) {
            throw new InvalidTokenException("Code has expired or already been used.");
        }

        // Kod doğru mu?
        if (!passwordEncoder.matches(code, access.getVerificationCodeHash())) {
            log.warn("Supervisor invalid OTP attempt for email={}", email);
            throw new InvalidCredentialsException("Invalid code.");
        }

        // Construct in-memory/mock User, Role, and UserRole to bypass database query
        User user = User.builder()
                .id(-access.getId()) // Use negative ID based on access code ID to avoid collisions
                .email(email)
                .firstName("Supervisor")
                .lastName("")
                .accountStatus(AccountStatus.ACTIVE)
                .enabled(true)
                .build();

        Role supervisorRole = Role.builder()
                .id(-1L)
                .name(RoleName.SUPERVISOR)
                .build();

        UserRole userRole = UserRole.builder()
                .user(user)
                .role(supervisorRole)
                .build();

        user.setUserRoles(java.util.Set.of(userRole));

        // Kodu "kullanıldı" olarak işaretle
        access.setUsed(true);
        accessRepository.save(access);

        // JWT üret
        String rolesString = userMapper.toRolesString(user);
        String token = jwtTokenProvider.generateToken(user.getId(), user.getEmail(), rolesString);

        log.info("Supervisor login success for email={}", email);
        return userMapper.toAuthResponse(user, token);
    }
}