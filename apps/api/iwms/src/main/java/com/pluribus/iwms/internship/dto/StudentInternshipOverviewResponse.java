package com.pluribus.iwms.internship.dto;

import com.pluribus.iwms.internship.domain.enums.CourseCode;
import com.pluribus.iwms.internship.domain.enums.MandatoryInternshipEligibilityStatus;
import lombok.Builder;

import java.util.Set;

@Builder
public record StudentInternshipOverviewResponse(
        MandatoryInternshipEligibilityStatus mandatoryEligibilityStatus,
        Set<CourseCode> completedCourses
) {}

