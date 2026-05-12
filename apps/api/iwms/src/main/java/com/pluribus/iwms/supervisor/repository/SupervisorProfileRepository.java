package com.pluribus.iwms.supervisor.repository;

import com.pluribus.iwms.supervisor.domain.SupervisorProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SupervisorProfileRepository extends JpaRepository<SupervisorProfile, Long> {

    Optional<SupervisorProfile> findByUserId(Long userId);
}
