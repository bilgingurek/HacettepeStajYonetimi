package com.pluribus.iwms.survey.dto;

import com.pluribus.iwms.survey.domain.enums.QuestionType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SurveyQuestionResponse {
    private Long id;
    private String questionText;
    private QuestionType questionType;
    private int orderIndex;
    private boolean archived;
    private List<SurveyOptionResponse> options;
}
