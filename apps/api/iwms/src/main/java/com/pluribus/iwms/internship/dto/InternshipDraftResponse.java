package com.pluribus.iwms.internship.dto;

import com.pluribus.iwms.internship.domain.CourseCode;
import com.pluribus.iwms.internship.domain.InternshipStatus;
import lombok.Builder;

@Builder
public record InternshipDraftResponse(
        Long internshipId,
        CourseCode courseCode,
        InternshipStatus status
) {}

