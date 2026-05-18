package com.pluribus.iwms.internship.dto;

import com.pluribus.iwms.internship.domain.enums.CourseCode;
import com.pluribus.iwms.internship.domain.enums.InternshipStatus;
import lombok.Builder;

import java.time.Instant;
import java.time.LocalDate;

@Builder
public record SupervisorApplicationDetailResponse(
        Long internshipId,
        String studentName,
        String studentNumber,
        String studentEmail,
        CourseCode courseCode,
        InternshipStatus status,
        String title,
        LocalDate startDate,
        LocalDate endDate,
        Integer workingDays,
        String companyName,
        String supervisorEmail,
        String supervisorName,
        boolean reportUploaded,
        String reportFileName,
        boolean resultUploaded,
        String resultFileName,
        Instant submittedAt,
        // Existing evaluation (if any)
        Long evaluationId,
        String evaluationSupervisorEmail,
        Short evaluationTechnicalSkills,
        Short evaluationCommunication,
        Short evaluationPunctuality,
        Short evaluationOverallPerformance,
        String evaluationComments,
        Instant evaluationSignedAt
) {}
