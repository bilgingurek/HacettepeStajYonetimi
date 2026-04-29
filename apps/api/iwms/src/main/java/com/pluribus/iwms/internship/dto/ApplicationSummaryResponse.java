package com.pluribus.iwms.internship.dto;

import com.pluribus.iwms.internship.domain.enums.InternshipStatus;
import lombok.Builder;

import java.time.Instant;

@Builder
public record ApplicationSummaryResponse(
        Long internshipId,
        String studentName,
        String studentNumber,
        String studentEmail,
        Long studentUserId,
        String courseCode,
        InternshipStatus status,
        String title,
        Instant submittedAt
) {}
