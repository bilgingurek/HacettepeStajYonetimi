package com.pluribus.iwms.rules;

import com.pluribus.iwms.rules.engine.*;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class RuleEvaluationSummaryTest {

    @Test
    void hasBlockingFailure_returns_true_when_blocking_failure_present() {
        List<RuleResult> results = List.of(
                RuleResult.passed("A", "Rule A", RulePhase.APPLICATION),
                RuleResult.failed("B", "Rule B", RulePhase.APPLICATION, RuleSeverity.BLOCKING, "Blocked")
        );
        RuleEvaluationSummary summary = new RuleEvaluationSummary(RulePhase.APPLICATION, results);
        assertThat(summary.hasBlockingFailure()).isTrue();
    }

    @Test
    void hasBlockingFailure_returns_false_when_only_warnings() {
        List<RuleResult> results = List.of(
                RuleResult.failed("A", "Rule A", RulePhase.APPLICATION, RuleSeverity.WARNING, "Warn")
        );
        RuleEvaluationSummary summary = new RuleEvaluationSummary(RulePhase.APPLICATION, results);
        assertThat(summary.hasBlockingFailure()).isFalse();
    }

    @Test
    void hasWarnings_returns_true_when_warning_present() {
        List<RuleResult> results = List.of(
                RuleResult.failed("A", "Rule A", RulePhase.APPLICATION, RuleSeverity.WARNING, "Warn")
        );
        assertThat(new RuleEvaluationSummary(RulePhase.APPLICATION, results).hasWarnings()).isTrue();
    }

    @Test
    void hasWarnings_returns_false_when_all_passed() {
        List<RuleResult> results = List.of(
                RuleResult.passed("A", "Rule A", RulePhase.APPLICATION)
        );
        assertThat(new RuleEvaluationSummary(RulePhase.APPLICATION, results).hasWarnings()).isFalse();
    }

    @Test
    void blockingFailures_returns_only_blocking_failures() {
        List<RuleResult> results = List.of(
                RuleResult.failed("A", "Rule A", RulePhase.APPLICATION, RuleSeverity.BLOCKING, "Block"),
                RuleResult.failed("B", "Rule B", RulePhase.APPLICATION, RuleSeverity.WARNING, "Warn"),
                RuleResult.passed("C", "Rule C", RulePhase.APPLICATION)
        );
        RuleEvaluationSummary summary = new RuleEvaluationSummary(RulePhase.APPLICATION, results);
        assertThat(summary.blockingFailures()).hasSize(1);
        assertThat(summary.blockingFailures().get(0).ruleCode()).isEqualTo("A");
    }

    @Test
    void warnings_returns_only_warning_failures() {
        List<RuleResult> results = List.of(
                RuleResult.failed("A", "Rule A", RulePhase.APPLICATION, RuleSeverity.BLOCKING, "Block"),
                RuleResult.failed("B", "Rule B", RulePhase.APPLICATION, RuleSeverity.WARNING, "Warn")
        );
        RuleEvaluationSummary summary = new RuleEvaluationSummary(RulePhase.APPLICATION, results);
        assertThat(summary.warnings()).hasSize(1);
        assertThat(summary.warnings().get(0).ruleCode()).isEqualTo("B");
    }

    @Test
    void empty_results_means_no_failures_no_warnings() {
        RuleEvaluationSummary summary = new RuleEvaluationSummary(RulePhase.APPLICATION, List.of());
        assertThat(summary.hasBlockingFailure()).isFalse();
        assertThat(summary.hasWarnings()).isFalse();
        assertThat(summary.blockingFailures()).isEmpty();
    }
}
