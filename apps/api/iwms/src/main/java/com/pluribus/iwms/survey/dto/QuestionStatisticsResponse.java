package com.pluribus.iwms.survey.dto;

import com.pluribus.iwms.survey.domain.enums.QuestionType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QuestionStatisticsResponse {
    private Long questionId;
    private String questionText;
    private QuestionType questionType;
    private boolean archived;
    private int answerCount;

    // RATING
    private Double averageRating;
    private Map<Integer, Long> ratingDistribution;

    // MULTIPLE_CHOICE
    private Map<String, Long> optionDistribution;

    // TEXT
    private List<String> textAnswers;
}
