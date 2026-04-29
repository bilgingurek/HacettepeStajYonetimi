package com.pluribus.iwms.coordinator.dto.request;

import java.time.LocalDate;

import com.pluribus.iwms.coordinator.domain.InternshipSemester;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record CreateInternshipPeriodRequest(

        @NotBlank(message = "Academic year must not be blank")
        @Pattern(regexp = "\\d{4}-\\d{4}", message = "Academic year must match format YYYY-YYYY (e.g. 2024-2025)")
        String academicYear,

        @NotNull(message = "Semester must not be null")
        InternshipSemester semester,

        @NotNull(message = "Submission start date must not be null")
        LocalDate submissionStartDate,

        @NotNull(message = "Submission deadline must not be null")
        LocalDate submissionDeadline,

        String description
) {}
