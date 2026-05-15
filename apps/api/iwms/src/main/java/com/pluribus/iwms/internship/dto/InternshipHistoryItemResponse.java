package com.pluribus.iwms.internship.dto;

import com.pluribus.iwms.internship.domain.enums.CourseCode;
import com.pluribus.iwms.internship.domain.enums.InternshipStatus;
import com.pluribus.iwms.internship.domain.enums.ReviewDecision;
import lombok.Builder;

import java.time.Instant;
import java.time.LocalDate;

@Builder
public record InternshipHistoryItemResponse(
        Long internshipId,
        Long academicPeriodId,
        CourseCode courseCode,
        String title,
        LocalDate startDate,
        LocalDate endDate,
        Integer workingDays,
        InternshipStatus status,
        ReviewDecision reviewDecision,
        String reviewMessage,
        String reviewerEmail,
        Instant reviewedAt,
        Instant submittedAt
) {}
