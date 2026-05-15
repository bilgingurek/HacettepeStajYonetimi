package com.pluribus.iwms.survey.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SurveyStatisticsResponse {
    private Long surveyId;
    private String surveyTitle;
    private Long academicPeriodId;
    private long totalSubmissions;
    private List<QuestionStatisticsResponse> questions;
}
