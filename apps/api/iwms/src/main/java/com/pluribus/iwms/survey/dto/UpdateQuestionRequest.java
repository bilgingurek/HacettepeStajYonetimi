package com.pluribus.iwms.survey.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class UpdateQuestionRequest {

    @NotBlank
    private String questionText;
}
