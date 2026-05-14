package com.pluribus.iwms.survey.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SurveyStatusResponse {
    private boolean surveyExists;
    private boolean alreadySubmitted;
    private boolean editable;
    private Long surveyId;
    private String surveyTitle;
    private LocalDate responseEditDeadline;
    private Instant submittedAt;
    private Instant submissionUpdatedAt;
}
