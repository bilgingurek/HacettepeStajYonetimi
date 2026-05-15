package com.pluribus.iwms.survey.repository;

import com.pluribus.iwms.survey.domain.SurveySubmission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SurveySubmissionRepository extends JpaRepository<SurveySubmission, Long> {
    boolean existsBySurveyIdAndInternshipId(Long surveyId, Long internshipId);
    Optional<SurveySubmission> findBySurveyIdAndInternshipId(Long surveyId, Long internshipId);

    @Query("""
            SELECT s FROM SurveySubmission s
            WHERE s.survey.id = :surveyId
            """)
    List<SurveySubmission> findAllBySurveyId(@Param("surveyId") Long surveyId);

    @Query("""
            SELECT s FROM SurveySubmission s
            JOIN s.survey sv
            WHERE sv.academicPeriodId = :periodId
            """)
    List<SurveySubmission> findAllByAcademicPeriodId(@Param("periodId") Long periodId);

    long countBySurveyId(Long surveyId);
}
