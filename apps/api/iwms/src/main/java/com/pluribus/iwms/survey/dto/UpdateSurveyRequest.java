package com.pluribus.iwms.survey.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Getter
@NoArgsConstructor
public class UpdateSurveyRequest {

    @NotBlank
    private String title;

    private String description;

    private Boolean active;

    private LocalDate responseEditDeadline;
}
