package com.pluribus.iwms.statistics.service;

import com.pluribus.iwms.internship.domain.enums.InternshipStatus;
import com.pluribus.iwms.internship.repository.InternshipRepository;
import com.pluribus.iwms.rules.repository.RuleViolationRepository;
import com.pluribus.iwms.statistics.dto.InternshipStatisticsResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("StatisticsService Unit Tests")
class StatisticsServiceTest {

    @Mock private InternshipRepository internshipRepository;
    @Mock private RuleViolationRepository ruleViolationRepository;

    @InjectMocks
    private StatisticsService statisticsService;

    @Test
    void getStatistics_withoutDateFilter_calculatesDashboardMetricsAndFiltersDepartments() {
        when(internshipRepository.countByStatus(1L)).thenReturn(rows(
                row(InternshipStatus.COMPLETED, 1L),
                row(InternshipStatus.APPROVED, 2L),
                row(InternshipStatus.REJECTED, 1L),
                row(InternshipStatus.UNDER_REVIEW, 1L),
                row(InternshipStatus.DRAFT, 1L)
        ));
        when(internshipRepository.countByCourseCode(1L)).thenReturn(rows(
                row("BBM325", 4L),
                row("BBM425", 2L)
        ));
        when(internshipRepository.countByDepartment(1L)).thenReturn(rows(
                row("Computer Engineering", 3L),
                row("Artificial Intelligence Engineering", 2L),
                row("History", 1L)
        ));
        when(internshipRepository.findIds(1L)).thenReturn(List.of(10L, 11L, 12L, 13L, 14L, 15L));
        when(ruleViolationRepository.countFailedByInternshipIds(List.of(10L, 11L, 12L, 13L, 14L, 15L))).thenReturn(4L);
        when(ruleViolationRepository.countInternshipsWithFailedViolations(List.of(10L, 11L, 12L, 13L, 14L, 15L))).thenReturn(3L);
        when(ruleViolationRepository.countLateSubmissions(List.of(10L, 11L, 12L, 13L, 14L, 15L))).thenReturn(2L);
        when(ruleViolationRepository.countByRuleCodeForInternshipIds(List.of(10L, 11L, 12L, 13L, 14L, 15L))).thenReturn(rows(
                row("DEADLINE_SUBMISSION_WINDOW", 2L),
                row("MINIMUM_DURATION", 1L),
                row("DUPLICATE_ORGANIZATION", 1L)
        ));

        InternshipStatisticsResponse response = statisticsService.getStatistics(1L, null, null);

        assertThat(response.total()).isEqualTo(6);
        assertThat(response.approvedCount()).isEqualTo(2);
        assertThat(response.rejectedCount()).isEqualTo(1);
        assertThat(response.completedCount()).isEqualTo(1);
        assertThat(response.underReviewCount()).isEqualTo(1);
        assertThat(response.draftCount()).isEqualTo(1);
        assertThat(response.approvalRate()).isEqualTo(75.0);
        assertThat(response.totalRuleViolations()).isEqualTo(4);
        assertThat(response.internshipsWithViolations()).isEqualTo(3);
        assertThat(response.complianceScore()).isEqualTo(40.0);
        assertThat(response.lateSubmissionCount()).isEqualTo(2);
        assertThat(response.lateSubmissionRate()).isEqualTo(40);
        assertThat(response.departmentBreakdown())
                .extracting("department")
                .containsExactly("Computer Engineering", "Artificial Intelligence Engineering");
        assertThat(response.ruleBreakdown())
                .extracting("ruleCode")
                .containsExactly("DEADLINE_SUBMISSION_WINDOW", "MINIMUM_DURATION", "DUPLICATE_ORGANIZATION");
    }

    @Test
    void getStatistics_withDateFilter_usesDateAwareRepositoryQueries() {
        LocalDate start = LocalDate.of(2025, 6, 1);
        LocalDate end = LocalDate.of(2025, 8, 31);

        when(internshipRepository.countByStatusWithDates(1L, start, end)).thenReturn(rows(
                row(InternshipStatus.COMPLETED, 1L),
                row(InternshipStatus.UNDER_REVIEW, 1L)
        ));
        when(internshipRepository.countByCourseCodeWithDates(1L, start, end)).thenReturn(rows(row("BBM325", 2L)));
        when(internshipRepository.countByDepartmentWithDates(1L, start, end)).thenReturn(rows(
                row("Computer Engineering", 1L),
                row("Artificial Intelligence Engineering", 1L)
        ));
        when(internshipRepository.findIdsWithDates(1L, start, end)).thenReturn(List.of(10L, 13L));
        when(ruleViolationRepository.countFailedByInternshipIds(List.of(10L, 13L))).thenReturn(1L);
        when(ruleViolationRepository.countInternshipsWithFailedViolations(List.of(10L, 13L))).thenReturn(1L);
        when(ruleViolationRepository.countLateSubmissions(List.of(10L, 13L))).thenReturn(1L);
        when(ruleViolationRepository.countByRuleCodeForInternshipIds(List.of(10L, 13L))).thenReturn(rows(
                row("DEADLINE_SUBMISSION_WINDOW", 1L)
        ));

        InternshipStatisticsResponse response = statisticsService.getStatistics(1L, start, end);

        assertThat(response.total()).isEqualTo(2);
        assertThat(response.courseCodeBreakdown()).hasSize(1);
        assertThat(response.complianceScore()).isEqualTo(50.0);
        assertThat(response.lateSubmissionRate()).isEqualTo(50);

        verify(internshipRepository, never()).countByStatus(1L);
        verify(internshipRepository, never()).findIds(1L);
    }

    @Test
    void getStatistics_withNoInternships_skipsRuleViolationQueriesAndReturnsSafeDefaults() {
        when(internshipRepository.countByStatus(null)).thenReturn(List.of());
        when(internshipRepository.countByCourseCode(null)).thenReturn(List.of());
        when(internshipRepository.countByDepartment(null)).thenReturn(List.of());
        when(internshipRepository.findIds(null)).thenReturn(List.of());

        InternshipStatisticsResponse response = statisticsService.getStatistics(null, null, null);

        assertThat(response.total()).isZero();
        assertThat(response.approvalRate()).isZero();
        assertThat(response.complianceScore()).isEqualTo(100.0);
        assertThat(response.lateSubmissionRate()).isZero();
        assertThat(response.ruleBreakdown()).isEmpty();
        assertThat(response.departmentBreakdown()).isEmpty();

        verify(ruleViolationRepository, never()).countFailedByInternshipIds(List.of());
        verify(ruleViolationRepository, never()).countByRuleCodeForInternshipIds(List.of());
    }

    private static Object[] row(Object key, Long count) {
        return new Object[] { key, count };
    }

    private static List<Object[]> rows(Object[]... rows) {
        return List.of(rows);
    }
}
