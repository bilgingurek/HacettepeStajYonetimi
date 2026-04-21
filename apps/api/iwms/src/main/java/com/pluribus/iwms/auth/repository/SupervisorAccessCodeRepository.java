package com.pluribus.iwms.auth.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.pluribus.iwms.auth.domain.SupervisorAccessCode;

public interface SupervisorAccessCodeRepository extends JpaRepository<SupervisorAccessCode, Long> {
    Optional<SupervisorAccessCode> findByTokenHash(String tokenHash);
    Optional<SupervisorAccessCode> findBySupervisorEmail(String supervisorEmail);
}