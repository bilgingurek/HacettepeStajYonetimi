package com.pluribus.iwms.rules.engine;

/**
 * Base class for all rules.
 *
 * <p>Subclasses implement {@link #check(RuleContext)} only.
 * This class handles the supports/skip guard and catches unexpected exceptions.
 */
public abstract class AbstractRule implements Rule {

    /**
     * Hook that lets subclasses declare when they are not applicable.
     * Returns {@code true} by default (rule always applies).
     */
    protected boolean supports(RuleContext context) {
        return true;
    }

    /**
     * Core rule logic. Called only when {@link #supports(RuleContext)} returns true.
     * Must never throw — return ERROR result if an unexpected problem occurs.
     */
    protected abstract RuleResult check(RuleContext context);

    @Override
    public final RuleResult evaluate(RuleContext context) {
        try {
            if (!supports(context)) {
                return RuleResult.skipped(getCode(), getName(), getPhase());
            }
            return check(context);
        } catch (Exception ex) {
            return new RuleResult(
                    getCode(), getName(), getPhase(),
                    RuleResultStatus.ERROR, RuleSeverity.WARNING,
                    "Rule evaluation error: " + ex.getMessage(), java.util.Map.of()
            );
        }
    }
}
