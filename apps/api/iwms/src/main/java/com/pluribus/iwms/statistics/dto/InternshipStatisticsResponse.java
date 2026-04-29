package com.pluribus.iwms.statistics.dto;

import java.util.List;

public record InternshipStatisticsResponse(
        long total,
        long approvedCount,
        long rejectedCount,
        long completedCount,
        long underReviewCount,
        long draftCount,
        double approvalRate,
        List<StatusCountDTO> statusBreakdown,
        List<CourseCodeCountDTO> courseCodeBreakdown,
        long totalRuleViolations,
        long internshipsWithViolations,
        double complianceScore,
        long lateSubmissionCount,
        int lateSubmissionRate,
        List<RuleBreakdownDTO> ruleBreakdown,
        List<DepartmentBreakdownDTO> departmentBreakdown
) {}
