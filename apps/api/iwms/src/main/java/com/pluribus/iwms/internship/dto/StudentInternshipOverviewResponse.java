package com.pluribus.iwms.internship.dto;

import com.pluribus.iwms.internship.domain.CourseCode;
import com.pluribus.iwms.internship.domain.MandatoryInternshipEligibilityStatus;
import lombok.Builder;

import java.util.Set;

@Builder
public record StudentInternshipOverviewResponse(
        MandatoryInternshipEligibilityStatus mandatoryEligibilityStatus,
        Set<CourseCode> completedCourses
) {}

