package com.pluribus.iwms.survey.mapper;

import com.pluribus.iwms.survey.domain.Survey;
import com.pluribus.iwms.survey.domain.SurveyAnswer;
import com.pluribus.iwms.survey.domain.SurveyQuestion;
import com.pluribus.iwms.survey.domain.SurveyQuestionOption;
import com.pluribus.iwms.survey.domain.SurveySubmission;
import com.pluribus.iwms.survey.dto.*;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
public class SurveyMapper {

    public SurveyDetailResponse toDetailResponse(Survey survey) {
        return SurveyDetailResponse.builder()
                .id(survey.getId())
                .academicPeriodId(survey.getAcademicPeriodId())
                .title(survey.getTitle())
                .description(survey.getDescription())
                .active(survey.isActive())
                .responseEditDeadline(survey.getResponseEditDeadline())
                .questions(survey.getQuestions().stream()
                        .filter(q -> !q.isArchived())
                        .map(this::toQuestionResponse)
                        .toList())
                .createdAt(survey.getCreatedAt())
                .updatedAt(survey.getUpdatedAt())
                .build();
    }

    public SurveyDetailResponse toDetailResponseWithArchived(Survey survey) {
        return SurveyDetailResponse.builder()
                .id(survey.getId())
                .academicPeriodId(survey.getAcademicPeriodId())
                .title(survey.getTitle())
                .description(survey.getDescription())
                .active(survey.isActive())
                .responseEditDeadline(survey.getResponseEditDeadline())
                .questions(survey.getQuestions().stream()
                        .map(this::toQuestionResponse)
                        .toList())
                .createdAt(survey.getCreatedAt())
                .updatedAt(survey.getUpdatedAt())
                .build();
    }

    public SurveySummaryResponse toSummaryResponse(Survey survey, long submissionCount) {
        return SurveySummaryResponse.builder()
                .id(survey.getId())
                .academicPeriodId(survey.getAcademicPeriodId())
                .title(survey.getTitle())
                .active(survey.isActive())
                .responseEditDeadline(survey.getResponseEditDeadline())
                .submissionCount(submissionCount)
                .createdAt(survey.getCreatedAt())
                .build();
    }

    public StudentSurveyDetailResponse toStudentDetailResponse(
            Survey survey,
            SurveySubmission submission,
            boolean editable) {
        return StudentSurveyDetailResponse.builder()
                .id(survey.getId())
                .academicPeriodId(survey.getAcademicPeriodId())
                .title(survey.getTitle())
                .description(survey.getDescription())
                .active(survey.isActive())
                .responseEditDeadline(survey.getResponseEditDeadline())
                .alreadySubmitted(submission != null)
                .editable(editable)
                .submittedAt(submission != null ? submission.getSubmittedAt() : null)
                .submissionUpdatedAt(submission != null ? submission.getUpdatedAt() : null)
                .questions(survey.getQuestions().stream()
                        .filter(q -> !q.isArchived())
                        .map(this::toQuestionResponse)
                        .toList())
                .answers(submission != null
                        ? submission.getAnswers().stream().map(this::toAnswerResponse).toList()
                        : Collections.emptyList())
                .createdAt(survey.getCreatedAt())
                .updatedAt(survey.getUpdatedAt())
                .build();
    }

    public SurveyQuestionResponse toQuestionResponse(SurveyQuestion question) {
        return SurveyQuestionResponse.builder()
                .id(question.getId())
                .questionText(question.getQuestionText())
                .questionType(question.getQuestionType())
                .orderIndex(question.getOrderIndex())
                .archived(question.isArchived())
                .options(question.getOptions().stream()
                        .map(this::toOptionResponse)
                        .toList())
                .build();
    }

    public SurveyOptionResponse toOptionResponse(SurveyQuestionOption option) {
        return SurveyOptionResponse.builder()
                .id(option.getId())
                .optionText(option.getOptionText())
                .orderIndex(option.getOrderIndex())
                .build();
    }

    public SurveyAnswerResponse toAnswerResponse(SurveyAnswer answer) {
        return SurveyAnswerResponse.builder()
                .questionId(answer.getQuestionId())
                .ratingValue(answer.getRatingValue())
                .optionId(answer.getOptionId())
                .textValue(answer.getTextValue())
                .build();
    }

    public List<SurveyOptionResponse> toOptionResponseList(List<SurveyQuestionOption> options) {
        return options.stream().map(this::toOptionResponse).toList();
    }
}
