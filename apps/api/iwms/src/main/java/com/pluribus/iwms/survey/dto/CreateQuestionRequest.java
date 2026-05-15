package com.pluribus.iwms.survey.dto;

import com.pluribus.iwms.survey.domain.enums.QuestionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@NoArgsConstructor
public class CreateQuestionRequest {

    @NotBlank
    private String questionText;

    @NotNull
    private QuestionType questionType;

    private List<String> options;
}
