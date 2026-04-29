package com.pluribus.iwms.coordinator.dto.request;

import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;

public record UpdateDeadlineRequest(

        @NotNull(message = "Submission start date must not be null")
        LocalDate submissionStartDate,

        @NotNull(message = "Submission deadline must not be null")
        LocalDate submissionDeadline,

        String description
) {}
