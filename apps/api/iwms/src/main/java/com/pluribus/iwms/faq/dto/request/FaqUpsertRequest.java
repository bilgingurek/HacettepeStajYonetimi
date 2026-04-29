package com.pluribus.iwms.faq.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class FaqUpsertRequest {

    @NotBlank(message = "Question is required")
    @Size(max = 500, message = "Question cannot exceed 500 characters")
    private String question;

    @NotBlank(message = "Answer is required")
    private String answer;

    @Size(max = 500)
    private String questionTr;

    private String answerTr;

    @NotBlank(message = "Category is required")
    @Size(max = 50)
    private String category;

    @JsonProperty("isActive")
    private Boolean isActive;
}
