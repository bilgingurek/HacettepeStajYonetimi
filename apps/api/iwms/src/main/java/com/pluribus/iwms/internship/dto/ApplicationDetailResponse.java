package com.pluribus.iwms.internship.dto;

import com.pluribus.iwms.internship.domain.enums.CourseCode;
import com.pluribus.iwms.internship.domain.enums.InternshipStatus;
import com.pluribus.iwms.internship.domain.enums.ReviewDecision;
import lombok.Builder;

import java.time.Instant;
import java.time.LocalDate;

@Builder
public record ApplicationDetailResponse(
        Long internshipId,
        String studentName,
        String studentNumber,
        String studentEmail,
        Long studentUserId,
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
        Instant submittedAt,
        String reviewerEmail,
        ReviewDecision reviewDecision,
        String reviewMessage,
        Instant reviewedAt
) {}
