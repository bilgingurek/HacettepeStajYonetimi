package com.pluribus.iwms.auth.integration.repository;

import com.pluribus.iwms.auth.domain.AccountStatus;
import com.pluribus.iwms.auth.domain.PasswordResetToken;
import com.pluribus.iwms.auth.domain.User;
import com.pluribus.iwms.auth.repository.PasswordResetTokenRepository;
import com.pluribus.iwms.auth.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@DisplayName("PasswordResetTokenRepository Integration Tests")
class PasswordResetTokenRepositoryIntegrationTest {

    @Autowired
    private PasswordResetTokenRepository tokenRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TestEntityManager em;

    private User testUser;

    @BeforeEach
    void setUp() {
        tokenRepository.deleteAll();
        userRepository.deleteAll();

        testUser = userRepository.save(User.builder()
                .email("test@example.com")
                .firstName("Test")
                .lastName("User")
                .accountStatus(AccountStatus.PENDING)
                .enabled(true)
                .build());
    }

    // ==================== findByTokenHash ====================

    @Test
    @DisplayName("findByTokenHash - geçerli hash ile token bulunmalı")
    void findByTokenHash_shouldReturnToken_whenHashExists() {
        PasswordResetToken token = tokenRepository.save(PasswordResetToken.builder()
                .user(testUser)
                .tokenHash("abc123hash")
                .expiresAt(Instant.now().plusSeconds(3600))
                .used(false)
                .build());

        Optional<PasswordResetToken> result = tokenRepository.findByTokenHash("abc123hash");

        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo(token.getId());
        assertThat(result.get().getUser().getEmail()).isEqualTo("test@example.com");
    }

    @Test
    @DisplayName("findByTokenHash - bilinmeyen hash ile boş Optional dönmeli")
    void findByTokenHash_shouldReturnEmpty_whenHashNotFound() {
        Optional<PasswordResetToken> result = tokenRepository.findByTokenHash("nonexistentHash");
        assertThat(result).isEmpty();
    }

    // ==================== invalidateAllByUserId ====================

    @Test
    @DisplayName("invalidateAllByUserId - kullanıcının aktif tokenları used=true yapılmalı")
    void invalidateAllByUserId_shouldMarkAllActiveTokensAsUsed() {
        PasswordResetToken token1 = tokenRepository.save(PasswordResetToken.builder()
                .user(testUser)
                .tokenHash("hash1")
                .expiresAt(Instant.now().plusSeconds(3600))
                .used(false)
                .build());

        PasswordResetToken token2 = tokenRepository.save(PasswordResetToken.builder()
                .user(testUser)
                .tokenHash("hash2")
                .expiresAt(Instant.now().plusSeconds(3600))
                .used(false)
                .build());

        tokenRepository.invalidateAllByUserId(testUser.getId());
        em.flush();
        em.clear();

        PasswordResetToken updated1 = tokenRepository.findById(token1.getId()).orElseThrow();
        PasswordResetToken updated2 = tokenRepository.findById(token2.getId()).orElseThrow();

        assertThat(updated1.isUsed()).isTrue();
        assertThat(updated2.isUsed()).isTrue();
    }

    @Test
    @DisplayName("invalidateAllByUserId - zaten kullanılmış tokenlar etkilenmemeli")
    void invalidateAllByUserId_shouldNotAffectAlreadyUsedTokens() {
        PasswordResetToken alreadyUsed = tokenRepository.save(PasswordResetToken.builder()
                .user(testUser)
                .tokenHash("usedHash")
                .expiresAt(Instant.now().plusSeconds(3600))
                .used(true) // zaten kullanılmış
                .build());

        // İkinci çağrı sadece used=false olanları etkiler
        tokenRepository.invalidateAllByUserId(testUser.getId());
        tokenRepository.flush();

        PasswordResetToken checked = tokenRepository.findById(alreadyUsed.getId()).orElseThrow();
        assertThat(checked.isUsed()).isTrue(); // değişmemiş olmalı
    }

    @Test
    @DisplayName("invalidateAllByUserId - farklı kullanıcının tokenları etkilenmemeli")
    void invalidateAllByUserId_shouldNotAffectOtherUsersTokens() {
        User otherUser = userRepository.save(User.builder()
                .email("other@example.com")
                .firstName("Other")
                .lastName("User")
                .accountStatus(AccountStatus.PENDING)
                .enabled(true)
                .build());

        PasswordResetToken otherToken = tokenRepository.save(PasswordResetToken.builder()
                .user(otherUser)
                .tokenHash("otherHash")
                .expiresAt(Instant.now().plusSeconds(3600))
                .used(false)
                .build());

        // testUser'ın tokenlarını invalidate et
        tokenRepository.invalidateAllByUserId(testUser.getId());
        tokenRepository.flush();

        PasswordResetToken checked = tokenRepository.findById(otherToken.getId()).orElseThrow();
        assertThat(checked.isUsed()).isFalse(); // otherUser etkilenmemiş olmalı
    }

    // ==================== isValid / isExpired domain logic ====================

    @Test
    @DisplayName("isValid - süresi dolmamış ve kullanılmamış token geçerli olmalı")
    void isValid_shouldReturnTrue_whenNotUsedAndNotExpired() {
        PasswordResetToken token = tokenRepository.save(PasswordResetToken.builder()
                .user(testUser)
                .tokenHash("validHash")
                .expiresAt(Instant.now().plusSeconds(3600))
                .used(false)
                .build());

        assertThat(token.isValid()).isTrue();
        assertThat(token.isExpired()).isFalse();
    }

    @Test
    @DisplayName("isValid - süresi dolmuş token geçersiz olmalı")
    void isValid_shouldReturnFalse_whenExpired() {
        PasswordResetToken token = tokenRepository.save(PasswordResetToken.builder()
                .user(testUser)
                .tokenHash("expiredHash")
                .expiresAt(Instant.now().minusSeconds(1))
                .used(false)
                .build());

        assertThat(token.isExpired()).isTrue();
        assertThat(token.isValid()).isFalse();
    }

    @Test
    @DisplayName("isValid - kullanılmış token geçersiz olmalı")
    void isValid_shouldReturnFalse_whenUsed() {
        PasswordResetToken token = tokenRepository.save(PasswordResetToken.builder()
                .user(testUser)
                .tokenHash("usedValidHash")
                .expiresAt(Instant.now().plusSeconds(3600))
                .used(true)
                .build());

        assertThat(token.isValid()).isFalse();
    }

    // ==================== createdAt @PrePersist ====================

    @Test
    @DisplayName("createdAt - kayıt sırasında otomatik set edilmeli")
    void save_shouldSetCreatedAt_automatically() {
        PasswordResetToken token = tokenRepository.save(PasswordResetToken.builder()
                .user(testUser)
                .tokenHash("auditHash")
                .expiresAt(Instant.now().plusSeconds(3600))
                .used(false)
                .build());

        assertThat(token.getCreatedAt()).isNotNull();
        assertThat(token.getCreatedAt()).isBefore(Instant.now().plusSeconds(5));
    }
}
