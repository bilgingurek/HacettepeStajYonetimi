package com.pluribus.iwms.internship.repository;

import com.pluribus.iwms.internship.domain.InternshipReview;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface InternshipReviewRepository extends JpaRepository<InternshipReview, Long> {
    Optional<InternshipReview> findTopByInternshipIdOrderByReviewedAtDesc(Long internshipId);
}
