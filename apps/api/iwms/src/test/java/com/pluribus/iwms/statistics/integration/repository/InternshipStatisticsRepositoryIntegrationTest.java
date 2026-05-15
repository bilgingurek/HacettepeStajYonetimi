package com.pluribus.iwms.statistics.integration.repository;

import com.pluribus.iwms.internship.repository.InternshipRepository;
import com.pluribus.iwms.rules.repository.RuleViolationRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@Sql(scripts = "classpath:db/uc08_statistics_test_data.sql")
@Sql(scripts = "classpath:db/uc08_statistics_cleanup.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
@DisplayName("UC-08 Internship and RuleViolation Repository Integration Tests")
class InternshipStatisticsRepositoryIntegrationTest {

    @Autowired private InternshipRepository internshipRepository;
    @Autowired private RuleViolationRepository ruleViolationRepository;

    @Test
    void countByStatus_filtersByInternshipPeriod() {
        Map<String, Long> counts = toMap(internshipRepository.countByStatus(1L));

        assertThat(counts).containsEntry("COMPLETED", 1L);
        assertThat(counts).containsEntry("APPROVED", 2L);
        assertThat(counts).containsEntry("REJECTED", 1L);
        assertThat(counts).containsEntry("UNDER_REVIEW", 1L);
        assertThat(counts).containsEntry("DRAFT", 1L);
        assertThat(counts).doesNotContainKey("SUBMITTED");
    }

    @Test
    void countByStatusWithDates_appliesInclusiveDateWindow() {
        Map<String, Long> counts = toMap(internshipRepository.countByStatusWithDates(
                1L,
                LocalDate.of(2025, 6, 1),
                LocalDate.of(2025, 8, 31)
        ));

        assertThat(counts).containsEntry("COMPLETED", 1L);
        assertThat(counts).containsEntry("UNDER_REVIEW", 1L);
        assertThat(counts).containsEntry("APPROVED", 1L);
        assertThat(counts).doesNotContainKey("REJECTED");
        assertThat(counts).doesNotContainKey("DRAFT");
    }

    @Test
    void countByCourseCode_ignoresVoluntaryNullCourseRows() {
        Map<String, Long> counts = toMap(internshipRepository.countByCourseCode(1L));

        assertThat(counts).containsEntry("BBM325", 3L);
        assertThat(counts).containsEntry("BBM425", 2L);
        assertThat(counts).doesNotContainKey("null");
    }

    @Test
    void countByDepartment_returnsRawDepartmentDistributionForRepositories() {
        Map<String, Long> counts = toMap(internshipRepository.countByDepartment(1L));

        assertThat(counts).containsEntry("Computer Engineering", 3L);
        assertThat(counts).containsEntry("Artificial Intelligence Engineering", 2L);
        assertThat(counts).containsEntry("History", 1L);
    }

    @Test
    void findIdsWithDates_returnsOnlyInternshipsInsideDateWindow() {
        List<Long> ids = internshipRepository.findIdsWithDates(
                1L,
                LocalDate.of(2025, 6, 1),
                LocalDate.of(2025, 8, 31)
        );

        assertThat(ids).hasSize(3);
    }

    @Test
    void ruleViolationAggregates_countOnlyFailedRowsForSelectedInternships() {
        List<Long> periodOneIds = internshipRepository.findIds(1L);

        assertThat(ruleViolationRepository.countFailedByInternshipIds(periodOneIds)).isEqualTo(4);
        assertThat(ruleViolationRepository.countInternshipsWithFailedViolations(periodOneIds)).isEqualTo(3);
        assertThat(ruleViolationRepository.countLateSubmissions(periodOneIds)).isEqualTo(2);

        Map<String, Long> counts = toMap(ruleViolationRepository.countByRuleCodeForInternshipIds(periodOneIds));
        assertThat(counts).containsEntry("DEADLINE_SUBMISSION_WINDOW", 2L);
        assertThat(counts).containsEntry("MINIMUM_DURATION", 1L);
        assertThat(counts).containsEntry("DUPLICATE_ORGANIZATION", 1L);
        assertThat(counts).doesNotContainKey("REQUIRED_DOCUMENTS");
    }

    private static Map<String, Long> toMap(List<Object[]> rows) {
        return rows.stream()
                .collect(Collectors.toMap(
                        row -> row[0].toString(),
                        row -> ((Number) row[1]).longValue()
                ));
    }
}
