package com.pluribus.iwms.rules.repository;

import com.pluribus.iwms.rules.domain.RuleViolation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RuleViolationRepository extends JpaRepository<RuleViolation, Long> {

    List<RuleViolation> findByInternshipIdOrderByDetectedAtDesc(Long internshipId);

    void deleteByInternshipIdAndPhase(Long internshipId, String phase);
}
