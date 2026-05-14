package com.pluribus.iwms.survey.repository;

import com.pluribus.iwms.survey.domain.SurveyQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SurveyQuestionRepository extends JpaRepository<SurveyQuestion, Long> {
    List<SurveyQuestion> findBySurveyIdAndArchivedFalseOrderByOrderIndexAsc(Long surveyId);

    @Query("SELECT COALESCE(MAX(q.orderIndex), -1) FROM SurveyQuestion q WHERE q.survey.id = :surveyId AND q.archived = false")
    int findMaxOrderIndexBySurveyId(@Param("surveyId") Long surveyId);

    Optional<SurveyQuestion> findByIdAndSurveyId(Long id, Long surveyId);
}
