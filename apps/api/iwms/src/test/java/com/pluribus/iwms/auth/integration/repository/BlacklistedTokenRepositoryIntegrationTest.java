package com.pluribus.iwms.auth.integration.repository;

import com.pluribus.iwms.auth.domain.BlacklistedToken;
import com.pluribus.iwms.auth.repository.BlacklistedTokenRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DataJpaTest
@ActiveProfiles("test")
@DisplayName("BlacklistedTokenRepository Integration Tests")
class BlacklistedTokenRepositoryIntegrationTest {

    @Autowired
    private BlacklistedTokenRepository blacklistedTokenRepository;

    @BeforeEach
    void setUp() {
        blacklistedTokenRepository.deleteAll();
    }

    // ==================== existsByToken ====================

    @Test
    @DisplayName("existsByToken - blacklist'teki token için true dönmeli")
    void existsByToken_shouldReturnTrue_whenTokenIsBlacklisted() {
        String jwtToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.sample.blacklisted";

        blacklistedTokenRepository.save(BlacklistedToken.builder()
                .token(jwtToken)
                .expiryDate(Instant.now().plusSeconds(3600))
                .build());

        assertThat(blacklistedTokenRepository.existsByToken(jwtToken)).isTrue();
    }

    @Test
    @DisplayName("existsByToken - blacklist'te olmayan token için false dönmeli")
    void existsByToken_shouldReturnFalse_whenTokenIsNotBlacklisted() {
        String notBlacklisted = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.valid.token";

        assertThat(blacklistedTokenRepository.existsByToken(notBlacklisted)).isFalse();
    }

    @Test
    @DisplayName("existsByToken - boş string token için false dönmeli")
    void existsByToken_shouldReturnFalse_forEmptyToken() {
        assertThat(blacklistedTokenRepository.existsByToken("")).isFalse();
    }

    // ==================== save ====================

    @Test
    @DisplayName("save - token başarıyla kaydedilmeli ve ID atanmalı")
    void save_shouldPersistBlacklistedToken() {
        BlacklistedToken token = BlacklistedToken.builder()
                .token("some.jwt.token")
                .expiryDate(Instant.now().plusSeconds(7200))
                .build();

        BlacklistedToken saved = blacklistedTokenRepository.save(token);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getToken()).isEqualTo("some.jwt.token");
        assertThat(saved.getExpiryDate()).isNotNull();
    }

    @Test
    @DisplayName("save - unique constraint ihlali exception fırlatmalı")
    void save_shouldThrowException_whenTokenIsDuplicate() {
        String duplicateToken = "duplicate.jwt.token";

        blacklistedTokenRepository.save(BlacklistedToken.builder()
                .token(duplicateToken)
                .expiryDate(Instant.now().plusSeconds(3600))
                .build());
        blacklistedTokenRepository.flush();

        assertThrows(Exception.class, () -> {
            blacklistedTokenRepository.save(BlacklistedToken.builder()
                    .token(duplicateToken)
                    .expiryDate(Instant.now().plusSeconds(7200))
                    .build());
            blacklistedTokenRepository.flush();
        });
    }

    // ==================== findAll / count ====================

    @Test
    @DisplayName("count - birden fazla kayıt doğru sayılmalı")
    void count_shouldReturnCorrectNumberOfBlacklistedTokens() {
        blacklistedTokenRepository.save(BlacklistedToken.builder()
                .token("token.one")
                .expiryDate(Instant.now().plusSeconds(3600))
                .build());
        blacklistedTokenRepository.save(BlacklistedToken.builder()
                .token("token.two")
                .expiryDate(Instant.now().plusSeconds(3600))
                .build());

        assertThat(blacklistedTokenRepository.count()).isEqualTo(2);
    }

    @Test
    @DisplayName("deleteAll - tüm tokenlar silinmeli")
    void deleteAll_shouldRemoveAllTokens() {
        blacklistedTokenRepository.save(BlacklistedToken.builder()
                .token("to.delete")
                .expiryDate(Instant.now().plusSeconds(3600))
                .build());

        blacklistedTokenRepository.deleteAll();

        assertThat(blacklistedTokenRepository.count()).isZero();
        assertThat(blacklistedTokenRepository.existsByToken("to.delete")).isFalse();
    }

    // ==================== 512 karakter sınırı ====================

    @Test
    @DisplayName("save - 512 karaktere kadar token kabul edilmeli")
    void save_shouldAcceptTokenUpTo512Characters() {
        String longToken = "a".repeat(512);

        BlacklistedToken saved = blacklistedTokenRepository.save(BlacklistedToken.builder()
                .token(longToken)
                .expiryDate(Instant.now().plusSeconds(3600))
                .build());

        assertThat(blacklistedTokenRepository.existsByToken(longToken)).isTrue();
        assertThat(saved.getId()).isNotNull();
    }
}
