package com.pluribus.iwms.survey.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Getter
@NoArgsConstructor
public class CreateSurveyRequest {

    @NotNull
    private Long academicPeriodId;

    @NotBlank
    private String title;

    private String description;

    private LocalDate responseEditDeadline;
}
