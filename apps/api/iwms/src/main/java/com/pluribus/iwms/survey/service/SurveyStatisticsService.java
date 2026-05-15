package com.pluribus.iwms.survey.service;

import com.pluribus.iwms.survey.domain.SurveyAnswer;
import com.pluribus.iwms.survey.domain.SurveyQuestion;
import com.pluribus.iwms.survey.domain.enums.QuestionType;
import com.pluribus.iwms.survey.dto.QuestionStatisticsResponse;
import com.pluribus.iwms.survey.dto.SurveyStatisticsResponse;
import com.pluribus.iwms.survey.exception.SurveyNotFoundException;
import com.pluribus.iwms.survey.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SurveyStatisticsService {

    private final SurveyRepository surveyRepository;
    private final SurveyQuestionRepository questionRepository;
    private final SurveyQuestionOptionRepository optionRepository;
    private final SurveySubmissionRepository submissionRepository;
    private final SurveyAnswerRepository answerRepository;

    @Transactional(readOnly = true)
    public SurveyStatisticsResponse getStatistics(Long surveyId, Long academicPeriodId) {
        var survey = surveyRepository.findById(surveyId)
                .orElseThrow(() -> new SurveyNotFoundException(surveyId));

        if (academicPeriodId != null && !survey.getAcademicPeriodId().equals(academicPeriodId)) {
            throw new IllegalArgumentException("surveyNotInPeriod");
        }

        long totalSubmissions = submissionRepository.countBySurveyId(surveyId);

        List<SurveyQuestion> questions = questionRepository
                .findBySurveyIdAndArchivedFalseOrderByOrderIndexAsc(surveyId);

        List<QuestionStatisticsResponse> questionStats = questions.stream()
                .map(q -> buildQuestionStats(q, surveyId))
                .toList();

        return SurveyStatisticsResponse.builder()
                .surveyId(survey.getId())
                .surveyTitle(survey.getTitle())
                .academicPeriodId(survey.getAcademicPeriodId())
                .totalSubmissions(totalSubmissions)
                .questions(questionStats)
                .build();
    }

    private QuestionStatisticsResponse buildQuestionStats(SurveyQuestion question, Long surveyId) {
        List<SurveyAnswer> answers = answerRepository
                .findByQuestionIdAndSurveyId(question.getId(), surveyId);

        QuestionStatisticsResponse.QuestionStatisticsResponseBuilder builder =
                QuestionStatisticsResponse.builder()
                        .questionId(question.getId())
                        .questionText(question.getQuestionText())
                        .questionType(question.getQuestionType())
                        .archived(question.isArchived())
                        .answerCount(answers.size());

        if (question.getQuestionType() == QuestionType.RATING) {
            buildRatingStats(builder, answers);
        } else if (question.getQuestionType() == QuestionType.MULTIPLE_CHOICE) {
            buildChoiceStats(builder, answers, question.getId());
        } else {
            buildTextStats(builder, answers);
        }

        return builder.build();
    }

    private void buildRatingStats(
            QuestionStatisticsResponse.QuestionStatisticsResponseBuilder builder,
            List<SurveyAnswer> answers) {

        List<Integer> ratings = answers.stream()
                .map(SurveyAnswer::getRatingValue)
                .filter(Objects::nonNull)
                .toList();

        double avg = ratings.stream().mapToInt(Integer::intValue).average().orElse(0.0);

        Map<Integer, Long> distribution = new TreeMap<>();
        for (int i = 1; i <= 5; i++) {
            int star = i;
            distribution.put(star, ratings.stream().filter(r -> r == star).count());
        }

        builder.averageRating(Math.round(avg * 100.0) / 100.0)
                .ratingDistribution(distribution);
    }

    private void buildChoiceStats(
            QuestionStatisticsResponse.QuestionStatisticsResponseBuilder builder,
            List<SurveyAnswer> answers,
            Long questionId) {

        Map<Long, String> optionTexts = optionRepository
                .findByQuestionIdOrderByOrderIndexAsc(questionId).stream()
                .collect(Collectors.toMap(o -> o.getId(), o -> o.getOptionText()));

        Map<String, Long> distribution = new LinkedHashMap<>();
        optionTexts.values().forEach(text -> distribution.put(text, 0L));

        for (SurveyAnswer answer : answers) {
            if (answer.getOptionId() != null) {
                String text = optionTexts.getOrDefault(answer.getOptionId(), "Unknown");
                distribution.merge(text, 1L, Long::sum);
            }
        }

        builder.optionDistribution(distribution);
    }

    private void buildTextStats(
            QuestionStatisticsResponse.QuestionStatisticsResponseBuilder builder,
            List<SurveyAnswer> answers) {

        List<String> texts = answers.stream()
                .map(SurveyAnswer::getTextValue)
                .filter(t -> t != null && !t.isBlank())
                .toList();

        builder.textAnswers(texts);
    }
}
