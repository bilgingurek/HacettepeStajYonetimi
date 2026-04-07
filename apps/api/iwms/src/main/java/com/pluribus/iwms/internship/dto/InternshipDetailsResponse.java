package com.pluribus.iwms.internship.dto;

import com.pluribus.iwms.internship.domain.CourseCode;
import com.pluribus.iwms.internship.domain.InternshipStatus;
import lombok.Builder;

import java.time.LocalDate;

@Builder
public record InternshipDetailsResponse(
        Long internshipId,
        CourseCode courseCode,
        InternshipStatus status,
        String title,
        LocalDate startDate,
        LocalDate endDate,
        Integer workingDays,
        boolean reportUploaded,
        String reportFileName,
        boolean resultUploaded,
        String resultFileName,
        boolean deadlinePassed
) {}

