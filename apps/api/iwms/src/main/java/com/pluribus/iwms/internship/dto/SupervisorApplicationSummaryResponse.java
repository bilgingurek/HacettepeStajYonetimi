package com.pluribus.iwms.internship.dto;

import com.pluribus.iwms.internship.domain.enums.InternshipStatus;
import lombok.Builder;

import java.time.Instant;

@Builder
public record SupervisorApplicationSummaryResponse(
        Long internshipId,
        String studentName,
        String studentNumber,
        String studentEmail,
        String courseCode,
        InternshipStatus status,
        String title,
        Instant submittedAt
) {}
