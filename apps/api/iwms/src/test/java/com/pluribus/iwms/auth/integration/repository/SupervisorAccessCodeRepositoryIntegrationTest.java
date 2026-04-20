package com.pluribus.iwms.auth.integration.repository;

import com.pluribus.iwms.auth.domain.AccountStatus;
import com.pluribus.iwms.auth.domain.SupervisorAccessCode;
import com.pluribus.iwms.auth.domain.User;
import com.pluribus.iwms.auth.repository.SupervisorAccessCodeRepository;
import com.pluribus.iwms.auth.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@DisplayName("SupervisorAccessCodeRepository Integration Tests")
class SupervisorAccessCodeRepositoryIntegrationTest {

    @Autowired
    private SupervisorAccessCodeRepository accessCodeRepository;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        accessCodeRepository.deleteAll();
        userRepository.deleteAll();
    }

    // ==================== findByTokenHash ====================

    @Test
    @DisplayName("findByTokenHash - geçerli hash ile erişim kodu bulunmalı")
    void findByTokenHash_shouldReturnAccessCode_whenHashExists() {
        SupervisorAccessCode code = accessCodeRepository.save(buildAccessCode(
                "supervisor@company.com", "abc123hash", "hashedOtp", false));

        Optional<SupervisorAccessCode> result = accessCodeRepository.findByTokenHash("abc123hash");

        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo(code.getId());
        assertThat(result.get().getSupervisorEmail()).isEqualTo("supervisor@company.com");
    }

    @Test
    @DisplayName("findByTokenHash - bilinmeyen hash ile boş Optional dönmeli")
    void findByTokenHash_shouldReturnEmpty_whenHashNotFound() {
        Optional<SupervisorAccessCode> result = accessCodeRepository.findByTokenHash("unknownHash");
        assertThat(result).isEmpty();
    }

    // ==================== findBySupervisorEmail ====================

    @Test
    @DisplayName("findBySupervisorEmail - kayıtlı email ile erişim kodu bulunmalı")
    void findBySupervisorEmail_shouldReturnAccessCode_whenEmailExists() {
        accessCodeRepository.save(buildAccessCode(
                "john@acme.com", "hashXYZ", "otpHash", false));

        Optional<SupervisorAccessCode> result = accessCodeRepository.findBySupervisorEmail("john@acme.com");

        assertThat(result).isPresent();
        assertThat(result.get().getSupervisorEmail()).isEqualTo("john@acme.com");
    }

    @Test
    @DisplayName("findBySupervisorEmail - kayıtsız email ile boş Optional dönmeli")
    void findBySupervisorEmail_shouldReturnEmpty_whenEmailNotFound() {
        Optional<SupervisorAccessCode> result = accessCodeRepository.findBySupervisorEmail("ghost@test.com");
        assertThat(result).isEmpty();
    }

    // ==================== isValid / isExpired / isAccessExpired ====================

    @Test
    @DisplayName("isValid - süresi dolmamış, kullanılmamış, access süresi geçmemiş kod geçerli olmalı")
    void isValid_shouldReturnTrue_whenAllConditionsMet() {
        SupervisorAccessCode code = SupervisorAccessCode.builder()
                .supervisorEmail("valid@test.com")
                .tokenHash("validHash")
                .verificationCodeHash("otpHash")
                .internshipId(1L)
                .expiresAt(Instant.now().plus(1, ChronoUnit.HOURS))
                .accessExpiresAt(Instant.now().plus(90, ChronoUnit.DAYS))
                .used(false)
                .build();

        assertThat(code.isValid()).isTrue();
        assertThat(code.isExpired()).isFalse();
        assertThat(code.isAccessExpired()).isFalse();
    }

    @Test
    @DisplayName("isValid - süresi dolmuş kod geçersiz olmalı")
    void isValid_shouldReturnFalse_whenOtpExpired() {
        SupervisorAccessCode code = SupervisorAccessCode.builder()
                .supervisorEmail("expired@test.com")
                .tokenHash("expiredHash")
                .verificationCodeHash("otpHash")
                .internshipId(1L)
                .expiresAt(Instant.now().minus(1, ChronoUnit.HOURS))
                .accessExpiresAt(Instant.now().plus(90, ChronoUnit.DAYS))
                .used(false)
                .build();

        assertThat(code.isExpired()).isTrue();
        assertThat(code.isValid()).isFalse();
    }

    @Test
    @DisplayName("isValid - kullanılmış kod geçersiz olmalı")
    void isValid_shouldReturnFalse_whenUsed() {
        SupervisorAccessCode code = SupervisorAccessCode.builder()
                .supervisorEmail("used@test.com")
                .tokenHash("usedHash")
                .verificationCodeHash("otpHash")
                .internshipId(1L)
                .expiresAt(Instant.now().plus(1, ChronoUnit.HOURS))
                .accessExpiresAt(Instant.now().plus(90, ChronoUnit.DAYS))
                .used(true)
                .build();

        assertThat(code.isValid()).isFalse();
    }

    @Test
    @DisplayName("isAccessExpired - erişim süresi dolmuş kod erişim expired olmalı")
    void isAccessExpired_shouldReturnTrue_whenAccessPeriodEnded() {
        SupervisorAccessCode code = SupervisorAccessCode.builder()
                .supervisorEmail("accessExpired@test.com")
                .tokenHash("accessExpiredHash")
                .verificationCodeHash("otpHash")
                .internshipId(1L)
                .expiresAt(Instant.now().plus(1, ChronoUnit.HOURS))
                .accessExpiresAt(Instant.now().minus(1, ChronoUnit.DAYS))
                .used(false)
                .build();

        assertThat(code.isAccessExpired()).isTrue();
        assertThat(code.isValid()).isFalse();
    }

    @Test
    @DisplayName("isAccessExpired - accessExpiresAt null ise expired sayılmamalı")
    void isAccessExpired_shouldReturnFalse_whenAccessExpiresAtIsNull() {
        SupervisorAccessCode code = SupervisorAccessCode.builder()
                .supervisorEmail("nullAccess@test.com")
                .tokenHash("nullAccessHash")
                .verificationCodeHash("otpHash")
                .internshipId(1L)
                .expiresAt(Instant.now().plus(1, ChronoUnit.HOURS))
                .accessExpiresAt(null)
                .used(false)
                .build();

        assertThat(code.isAccessExpired()).isFalse();
    }

    // ==================== save / update ====================

    @Test
    @DisplayName("save - erişim kodu başarıyla kaydedilmeli")
    void save_shouldPersistAccessCode() {
        SupervisorAccessCode code = accessCodeRepository.save(
                buildAccessCode("persist@test.com", "persistHash", "otpHash", false));

        assertThat(code.getId()).isNotNull();
        assertThat(accessCodeRepository.findById(code.getId())).isPresent();
    }

    @Test
    @DisplayName("save - OTP güncelleme (used=false->true) kalıcı olmalı")
    void save_shouldUpdateUsedFlag_whenMarkedAsUsed() {
        SupervisorAccessCode code = accessCodeRepository.save(
                buildAccessCode("update@test.com", "updateHash", "otpHash", false));

        code.setUsed(true);
        accessCodeRepository.save(code);
        accessCodeRepository.flush();

        SupervisorAccessCode updated = accessCodeRepository.findById(code.getId()).orElseThrow();
        assertThat(updated.isUsed()).isTrue();
    }

    // ==================== Helper ====================

    private SupervisorAccessCode buildAccessCode(String email, String tokenHash,
                                                  String otpHash, boolean used) {
        return SupervisorAccessCode.builder()
                .supervisorEmail(email)
                .tokenHash(tokenHash)
                .verificationCodeHash(otpHash)
                .internshipId(1L)
                .expiresAt(Instant.now().plus(1, ChronoUnit.HOURS))
                .accessExpiresAt(Instant.now().plus(90, ChronoUnit.DAYS))
                .used(used)
                .build();
    }
}
