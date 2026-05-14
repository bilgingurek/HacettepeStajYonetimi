package com.pluribus.iwms.survey.repository;

import com.pluribus.iwms.survey.domain.SurveyQuestionOption;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SurveyQuestionOptionRepository extends JpaRepository<SurveyQuestionOption, Long> {
    List<SurveyQuestionOption> findByQuestionIdOrderByOrderIndexAsc(Long questionId);
    Optional<SurveyQuestionOption> findByIdAndQuestionId(Long id, Long questionId);
}
