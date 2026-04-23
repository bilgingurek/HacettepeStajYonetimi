package com.pluribus.iwms.rules.engine;

/**
 * Contract every rule implementation must satisfy.
 * Rules are Spring components collected into the engine by the container.
 */
public interface Rule {

    /** Unique code identifying this rule (matches rule_configs.rule_code). */
    String getCode();

    /** Human-readable rule name. */
    String getName();

    /** Which lifecycle phase this rule applies to. */
    RulePhase getPhase();

    /**
     * Evaluate this rule against the given context.
     * Never throws — return RuleResultStatus.ERROR on unexpected failures.
     */
    RuleResult evaluate(RuleContext context);
}
