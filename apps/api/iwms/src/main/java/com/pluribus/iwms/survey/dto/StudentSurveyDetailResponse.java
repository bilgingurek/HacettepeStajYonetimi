package com.pluribus.iwms.survey.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentSurveyDetailResponse {
    private Long id;
    private Long academicPeriodId;
    private String title;
    private String description;
    private boolean active;
    private LocalDate responseEditDeadline;
    private boolean alreadySubmitted;
    private boolean editable;
    private Instant submittedAt;
    private Instant submissionUpdatedAt;
    private List<SurveyQuestionResponse> questions;
    private List<SurveyAnswerResponse> answers;
    private Instant createdAt;
    private Instant updatedAt;
}
