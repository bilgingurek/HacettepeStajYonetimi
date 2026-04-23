package com.pluribus.iwms.rules;

import com.pluribus.iwms.internship.domain.Internship;
import com.pluribus.iwms.rules.engine.*;
import com.pluribus.iwms.rules.impl.MinimumDurationRule;
import com.pluribus.iwms.rules.impl.NoFirstYearInternshipRule;
import com.pluribus.iwms.student.domain.StudentProfile;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class RuleEngineServiceTest {

    private RuleEngineService engineService;

    @BeforeEach
    void setUp() {
        // Wire up two rules with no config (defaults)
        engineService = new RuleEngineService(List.of(
                new MinimumDurationRule(),
                new NoFirstYearInternshipRule()
        ));
    }

    private RuleContext buildContext(int workingDays, int classYear) {
        Internship internship = Internship.builder().workingDays(workingDays).build();
        StudentProfile profile = StudentProfile.builder().classYear(classYear).build();
        return RuleContext.builder()
                .internship(internship)
                .studentProfile(profile)
                .existingInternships(List.of())
                .uploadedDocuments(List.of())
                .ruleConfigs(Map.of())
                .build();
    }

    @Test
    void summary_no_failure_when_all_rules_pass() {
        RuleEvaluationSummary summary = engineService.evaluate(buildContext(25, 3), RulePhase.APPLICATION);
        assertThat(summary.hasBlockingFailure()).isFalse();
        assertThat(summary.results()).hasSize(2);
        assertThat(summary.results()).allMatch(r -> r.status() == RuleResultStatus.PASSED
                || r.status() == RuleResultStatus.SKIPPED);
    }

    @Test
    void summary_hasBlockingFailure_when_blocking_rule_fails() {
        // workingDays = 5 → MinimumDurationRule fails (BLOCKING)
        RuleEvaluationSummary summary = engineService.evaluate(buildContext(5, 3), RulePhase.APPLICATION);
        assertThat(summary.hasBlockingFailure()).isTrue();
    }

    @Test
    void summary_hasBlockingFailure_when_first_year_student() {
        // classYear = 1 → NoFirstYearInternshipRule fails (BLOCKING)
        RuleEvaluationSummary summary = engineService.evaluate(buildContext(30, 1), RulePhase.APPLICATION);
        assertThat(summary.hasBlockingFailure()).isTrue();
    }

    @Test
    void summary_only_evaluates_requested_phase() {
        // Both rules are APPLICATION phase. No DOCUMENT_SUBMISSION rules in this engine.
        RuleEvaluationSummary summary = engineService.evaluate(buildContext(30, 3), RulePhase.DOCUMENT_SUBMISSION);
        assertThat(summary.results()).isEmpty();
    }
}
