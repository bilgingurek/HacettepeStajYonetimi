package com.pluribus.iwms.survey.repository;

import com.pluribus.iwms.survey.domain.SurveyAnswer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface SurveyAnswerRepository extends JpaRepository<SurveyAnswer, Long> {
    List<SurveyAnswer> findBySubmissionId(Long submissionId);

    @Modifying(flushAutomatically = true)
    @Query("""
            DELETE FROM SurveyAnswer a
            WHERE a.submission.id = :submissionId
            AND a.questionId IN :questionIds
            """)
    void deleteBySubmissionIdAndQuestionIdIn(
            @Param("submissionId") Long submissionId,
            @Param("questionIds") Collection<Long> questionIds);

    @Query("""
            SELECT a FROM SurveyAnswer a
            WHERE a.questionId = :questionId
            AND a.submission.survey.id = :surveyId
            """)
    List<SurveyAnswer> findByQuestionIdAndSurveyId(
            @Param("questionId") Long questionId,
            @Param("surveyId") Long surveyId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
            DELETE FROM SurveyAnswer a
            WHERE a.questionId = :questionId
            AND a.submission.survey.id = :surveyId
            """)
    void deleteByQuestionIdAndSurveyId(
            @Param("questionId") Long questionId,
            @Param("surveyId") Long surveyId);

    @Query("""
            SELECT a FROM SurveyAnswer a
            WHERE a.questionId = :questionId
            AND a.submission.survey.academicPeriodId = :periodId
            """)
    List<SurveyAnswer> findByQuestionIdAndAcademicPeriodId(
            @Param("questionId") Long questionId,
            @Param("periodId") Long periodId);
}
