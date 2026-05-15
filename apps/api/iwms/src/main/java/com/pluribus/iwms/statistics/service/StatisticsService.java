package com.pluribus.iwms.statistics.service;

import com.pluribus.iwms.internship.domain.enums.InternshipStatus;
import com.pluribus.iwms.internship.repository.InternshipRepository;
import com.pluribus.iwms.rules.repository.RuleViolationRepository;
import com.pluribus.iwms.statistics.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StatisticsService {

    private static final Set<String> VALID_DEPARTMENTS = Set.of(
            "Computer Engineering", "Artificial Intelligence Engineering"
    );

    private final InternshipRepository internshipRepository;
    private final RuleViolationRepository ruleViolationRepository;

    @Transactional(readOnly = true)
    public InternshipStatisticsResponse getStatistics(Long internshipPeriod, LocalDate startDate, LocalDate endDate) {

        boolean hasDates = startDate != null && endDate != null;

        List<Object[]> statusRows = hasDates
                ? internshipRepository.countByStatusWithDates(internshipPeriod, startDate, endDate)
                : internshipRepository.countByStatus(internshipPeriod);

        List<Object[]> courseRows = hasDates
                ? internshipRepository.countByCourseCodeWithDates(internshipPeriod, startDate, endDate)
                : internshipRepository.countByCourseCode(internshipPeriod);

        List<Object[]> deptRows = hasDates
                ? internshipRepository.countByDepartmentWithDates(internshipPeriod, startDate, endDate)
                : internshipRepository.countByDepartment(internshipPeriod);

        List<Long> internshipIds = hasDates
                ? internshipRepository.findIdsWithDates(internshipPeriod, startDate, endDate)
                : internshipRepository.findIds(internshipPeriod);

        List<StatusCountDTO> statusBreakdown = statusRows.stream()
                .map(row -> new StatusCountDTO(row[0].toString(), (Long) row[1]))
                .collect(Collectors.toList());

        List<CourseCodeCountDTO> courseBreakdown = courseRows.stream()
                .map(row -> new CourseCodeCountDTO(row[0].toString(), (Long) row[1]))
                .collect(Collectors.toList());

        List<DepartmentBreakdownDTO> departmentBreakdown = deptRows.stream()
                .filter(row -> VALID_DEPARTMENTS.contains(row[0].toString()))
                .map(row -> new DepartmentBreakdownDTO(row[0].toString(), (Long) row[1]))
                .collect(Collectors.toList());

        Map<String, Long> statusMap = statusBreakdown.stream()
                .collect(Collectors.toMap(StatusCountDTO::status, StatusCountDTO::count));

        long total = statusBreakdown.stream().mapToLong(StatusCountDTO::count).sum();
        long approvedCount  = statusMap.getOrDefault(InternshipStatus.APPROVED.name(),    0L);
        long rejectedCount  = statusMap.getOrDefault(InternshipStatus.REJECTED.name(),    0L);
        long completedCount = statusMap.getOrDefault(InternshipStatus.COMPLETED.name(),   0L);
        long underReviewCount = statusMap.getOrDefault(InternshipStatus.UNDER_REVIEW.name(), 0L);
        long draftCount     = statusMap.getOrDefault(InternshipStatus.DRAFT.name(),       0L);

        long decided = approvedCount + rejectedCount + completedCount;
        double approvalRate = decided > 0 ? (double) (approvedCount + completedCount) / decided * 100.0 : 0.0;

        long totalViolations = 0L;
        long internshipsWithViolations = 0L;
        double complianceScore = 100.0;
        long lateSubmissionCount = 0L;
        List<RuleBreakdownDTO> ruleBreakdown = Collections.emptyList();

        if (!internshipIds.isEmpty()) {
            totalViolations = ruleViolationRepository.countFailedByInternshipIds(internshipIds);
            internshipsWithViolations = ruleViolationRepository.countInternshipsWithFailedViolations(internshipIds);
            lateSubmissionCount = ruleViolationRepository.countLateSubmissions(internshipIds);

            long activeTotal = total - draftCount;
            complianceScore = activeTotal > 0
                    ? (double) (activeTotal - internshipsWithViolations) / activeTotal * 100.0
                    : 100.0;

            ruleBreakdown = ruleViolationRepository.countByRuleCodeForInternshipIds(internshipIds)
                    .stream()
                    .map(row -> new RuleBreakdownDTO(row[0].toString(), (Long) row[1]))
                    .collect(Collectors.toList());
        }

        long activeForRate = total - draftCount;
        int lateSubmissionRate = activeForRate > 0
                ? (int) Math.round((double) lateSubmissionCount / activeForRate * 100.0)
                : 0;

        return new InternshipStatisticsResponse(
                total,
                approvedCount,
                rejectedCount,
                completedCount,
                underReviewCount,
                draftCount,
                Math.round(approvalRate * 10.0) / 10.0,
                statusBreakdown,
                courseBreakdown,
                totalViolations,
                internshipsWithViolations,
                Math.round(complianceScore * 10.0) / 10.0,
                lateSubmissionCount,
                lateSubmissionRate,
                ruleBreakdown,
                departmentBreakdown
        );
    }
}
