package com.pluribus.iwms.survey.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SurveyAnswerResponse {
    private Long questionId;
    private Integer ratingValue;
    private Long optionId;
    private String textValue;
}
