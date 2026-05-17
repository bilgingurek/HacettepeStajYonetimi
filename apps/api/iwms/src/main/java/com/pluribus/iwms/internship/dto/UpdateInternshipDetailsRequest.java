package com.pluribus.iwms.internship.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record UpdateInternshipDetailsRequest(
        @NotBlank String title,
        @NotNull LocalDate startDate,
        @NotNull LocalDate endDate,
        @NotNull @Min(20) Integer workingDays,
        @NotBlank @Email String supervisorEmail,
        @NotBlank String supervisorName,
        @NotBlank String companyName
) {}

