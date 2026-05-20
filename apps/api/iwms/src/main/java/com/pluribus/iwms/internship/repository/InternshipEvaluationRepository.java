package com.pluribus.iwms.internship.repository;

import com.pluribus.iwms.internship.domain.InternshipEvaluation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface InternshipEvaluationRepository extends JpaRepository<InternshipEvaluation, Long> {
    Optional<InternshipEvaluation> findTopByInternshipIdOrderBySignedAtDesc(Long internshipId);
}
