package com.pluribus.iwms.rules.engine;

import java.util.Map;

/**
 * Immutable result produced by a single rule evaluation.
 */
public record RuleResult(
        String ruleCode,
        String ruleName,
        RulePhase phase,
        RuleResultStatus status,
        RuleSeverity severity,
        String message,
        Map<String, String> details
) {

    /** Convenience factory — passed result with no details. */
    public static RuleResult passed(String code, String name, RulePhase phase) {
        return new RuleResult(code, name, phase, RuleResultStatus.PASSED, RuleSeverity.INFO, "OK", Map.of());
    }

    /** Convenience factory — failed result. */
    public static RuleResult failed(String code, String name, RulePhase phase,
                                    RuleSeverity severity, String message) {
        return new RuleResult(code, name, phase, RuleResultStatus.FAILED, severity, message, Map.of());
    }

    /** Convenience factory — skipped result. */
    public static RuleResult skipped(String code, String name, RulePhase phase) {
        return new RuleResult(code, name, phase, RuleResultStatus.SKIPPED, RuleSeverity.INFO, "SKIPPED", Map.of());
    }
}
