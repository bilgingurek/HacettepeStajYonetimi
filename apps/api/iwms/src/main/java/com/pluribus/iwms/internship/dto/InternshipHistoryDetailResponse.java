package com.pluribus.iwms.internship.dto;

import com.pluribus.iwms.internship.domain.enums.CourseCode;
import com.pluribus.iwms.internship.domain.enums.InternshipStatus;
import com.pluribus.iwms.internship.domain.enums.ReviewDecision;
import lombok.Builder;

import java.time.Instant;
import java.time.LocalDate;

@Builder
public record InternshipHistoryDetailResponse(
        Long internshipId,
        Long academicPeriodId,
        CourseCode courseCode,
        String title,
        LocalDate startDate,
        LocalDate endDate,
        Integer workingDays,
        InternshipStatus status,
        String companyName,
        String supervisorName,
        String supervisorEmail,
        boolean reportUploaded,
        String reportFileName,
        boolean resultUploaded,
        String resultFileName,
        Instant submittedAt,
        ReviewDecision reviewDecision,
        String reviewMessage,
        String reviewerEmail,
        Instant reviewedAt
) {}
