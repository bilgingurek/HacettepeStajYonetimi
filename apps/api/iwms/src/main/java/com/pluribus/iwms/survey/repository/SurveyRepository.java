package com.pluribus.iwms.survey.repository;

import com.pluribus.iwms.survey.domain.Survey;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SurveyRepository extends JpaRepository<Survey, Long> {
    List<Survey> findAllByOrderByCreatedAtDesc();
    Optional<Survey> findByAcademicPeriodId(Long academicPeriodId);
    boolean existsByAcademicPeriodId(Long academicPeriodId);
}
