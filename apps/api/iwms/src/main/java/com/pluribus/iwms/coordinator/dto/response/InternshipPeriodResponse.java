package com.pluribus.iwms.coordinator.dto.response;

import java.time.LocalDate;
import java.time.OffsetDateTime;

import com.pluribus.iwms.coordinator.domain.InternshipPeriod;
import com.pluribus.iwms.coordinator.domain.InternshipSemester;

public record InternshipPeriodResponse(
        Long id,
        String academicYear,
        InternshipSemester semester,
        LocalDate submissionStartDate,
        LocalDate submissionDeadline,
        String description,
        Boolean isActive,
        Long createdById,
        String createdByFullName,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
    public static InternshipPeriodResponse from(InternshipPeriod period) {
        return new InternshipPeriodResponse(
                period.getId(),
                period.getAcademicYear(),
                period.getSemester(),
                period.getSubmissionStartDate(),
                period.getSubmissionDeadline(),
                period.getDescription(),
                period.getIsActive(),
                period.getCreatedBy().getId(),
                period.getCreatedBy().getFirstName() + " " + period.getCreatedBy().getLastName(),
                period.getCreatedAt(),
                period.getUpdatedAt()
        );
    }
}
