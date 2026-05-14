package com.pluribus.iwms.survey.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@NoArgsConstructor
public class SubmitSurveyRequest {

    @NotNull
    private List<AnswerItem> answers;

    @Getter
    @NoArgsConstructor
    public static class AnswerItem {
        @NotNull
        private Long questionId;
        private Integer ratingValue;
        private Long optionId;
        private String textValue;
    }
}
