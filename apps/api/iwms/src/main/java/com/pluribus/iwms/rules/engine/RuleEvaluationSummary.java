package com.pluribus.iwms.rules.engine;

import java.util.List;

/**
 * Aggregated summary of all rule results for a given phase.
 */
public record RuleEvaluationSummary(
        RulePhase phase,
        List<RuleResult> results
) {

    public boolean hasBlockingFailure() {
        return results.stream()
                .anyMatch(r -> r.status() == RuleResultStatus.FAILED
                        && r.severity() == RuleSeverity.BLOCKING);
    }

    public boolean hasWarnings() {
        return results.stream()
                .anyMatch(r -> r.status() == RuleResultStatus.FAILED
                        && r.severity() == RuleSeverity.WARNING);
    }

    public List<RuleResult> blockingFailures() {
        return results.stream()
                .filter(r -> r.status() == RuleResultStatus.FAILED
                        && r.severity() == RuleSeverity.BLOCKING)
                .toList();
    }

    public List<RuleResult> warnings() {
        return results.stream()
                .filter(r -> r.status() == RuleResultStatus.FAILED
                        && r.severity() == RuleSeverity.WARNING)
                .toList();
    }
}
