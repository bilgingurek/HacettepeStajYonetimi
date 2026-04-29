package com.pluribus.iwms.internship.dto;

import com.pluribus.iwms.internship.domain.enums.EvaluationStatus;
import com.pluribus.iwms.internship.domain.enums.InternshipStatus;
import lombok.*;

import java.time.Instant;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SupervisorEvaluationListResponse {
    private Long evaluationId;
    private Long internshipId;
    private String studentName;
    private String studentNumber;
    private String studentEmail;
    private String internshipTitle;
    private String companyName;
    private LocalDate internshipStartDate;
    private LocalDate internshipEndDate;
    private InternshipStatus internshipStatus;
    private EvaluationStatus evaluationStatus;
    private Instant submissionDate;
    private Instant lastUpdated;
    private boolean isSubmitted;
    private boolean isSigned;
}