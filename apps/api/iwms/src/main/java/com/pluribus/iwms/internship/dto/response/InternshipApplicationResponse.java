package com.pluribus.iwms.internship.dto.response;

import java.time.Instant;
import java.time.LocalDate;

import com.pluribus.iwms.coordinator.domain.InternshipPeriod;
import com.pluribus.iwms.internship.domain.Internship;
import com.pluribus.iwms.internship.domain.enums.InternshipStatus;

public record InternshipApplicationResponse(
        Long id,
        String internshipType,
        String courseCode,
        String title,
        LocalDate startDate,
        LocalDate endDate,
        Integer workingDays,
        InternshipStatus currentStatus,
        Long periodId,
        String periodLabel,
        LocalDate submissionDeadline,
        Instant createdAt,
        Instant updatedAt
) {
    public static InternshipApplicationResponse from(Internship internship, InternshipPeriod periodOrNull) {
        Long periodId = null;
        String periodLabel = null;
        LocalDate submissionDeadline = null;

        if (periodOrNull != null) {
            periodId = periodOrNull.getId();
            periodLabel = periodOrNull.getAcademicYear() + " " + periodOrNull.getSemester().name();
            submissionDeadline = periodOrNull.getSubmissionDeadline();
        }

        return new InternshipApplicationResponse(
                internship.getId(),
                internship.getInternshipType().name(),
                internship.getCourseCode() != null ? internship.getCourseCode().name() : null,
                internship.getTitle(),
                internship.getStartDate(),
                internship.getEndDate(),
                internship.getWorkingDays(),
                internship.getCurrentStatus(),
                periodId,
                periodLabel,
                submissionDeadline,
                internship.getCreatedAt(),
                internship.getUpdatedAt()
        );
    }
}
