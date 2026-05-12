package com.pluribus.iwms.coordinator.repository;

import com.pluribus.iwms.coordinator.domain.CoordinatorProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CoordinatorProfileRepository extends JpaRepository<CoordinatorProfile, Long> {

    Optional<CoordinatorProfile> findByUserId(Long userId);
}
