package com.pluribus.iwms.user.repository;

import com.pluribus.iwms.user.domain.TeachingAssistantProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TeachingAssistantProfileRepository extends JpaRepository<TeachingAssistantProfile, Long> {

    Optional<TeachingAssistantProfile> findByUserId(Long userId);
}
