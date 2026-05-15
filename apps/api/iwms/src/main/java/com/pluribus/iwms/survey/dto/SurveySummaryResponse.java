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
public class SurveySummaryResponse {
    private Long id;
    private Long academicPeriodId;
    private String title;
    private boolean active;
    private LocalDate responseEditDeadline;
    private long submissionCount;
    private Instant createdAt;
}
