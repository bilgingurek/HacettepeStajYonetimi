package com.pluribus.iwms.auth.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.pluribus.iwms.auth.domain.BlacklistedToken;

public interface BlacklistedTokenRepository extends JpaRepository<BlacklistedToken, Long> {
    boolean existsByToken(String token);
}