package com.pluribus.iwms.company.dto;

import java.time.LocalDate;

public record CompanyInternshipDTO(
        Long id,
        String studentName,
        String studentNumber,
        String courseCode,
        String status,
        LocalDate startDate,
        LocalDate endDate,
        Integer workingDays
) {}
