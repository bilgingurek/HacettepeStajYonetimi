package com.pluribus.iwms.internship.dto;

import com.pluribus.iwms.internship.domain.enums.CourseCode;
import com.pluribus.iwms.internship.domain.enums.InternshipStatus;
import com.pluribus.iwms.rules.dto.RuleEvaluationSummaryDTO;
import lombok.Builder;

import java.time.LocalDate;

@Builder
public record InternshipDetailsResponse(
        Long internshipId,
        CourseCode courseCode,
        InternshipStatus status,
        String title,
        LocalDate startDate,
        LocalDate endDate,
        Integer workingDays,
        String supervisorEmail,
        String supervisorName,
        String companyName,
        boolean reportUploaded,
        String reportFileName,
        boolean resultUploaded,
        String resultFileName,
        boolean deadlinePassed,
        RuleEvaluationSummaryDTO ruleEvaluationSummary
) {}

