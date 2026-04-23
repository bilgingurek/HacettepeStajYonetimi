package com.pluribus.iwms.rules.impl;

import com.pluribus.iwms.rules.engine.*;
import org.springframework.stereotype.Component;

/**
 * Blocks submission when working days are below the configured minimum.
 */
@Component
public class MinimumDurationRule extends AbstractRule {

    private static final String CODE = "MINIMUM_DURATION";
    private static final String NAME = "Minimum Duration";

    @Override public String getCode() { return CODE; }
    @Override public String getName() { return NAME; }
    @Override public RulePhase getPhase() { return RulePhase.APPLICATION; }

    @Override
    protected boolean supports(RuleContext ctx) {
        return ctx.getInternship().getWorkingDays() != null;
    }

    @Override
    protected RuleResult check(RuleContext ctx) {
        int minDays = ctx.getConfigInt(CODE, "MIN_WORKING_DAYS", 20);
        int actualDays = ctx.getInternship().getWorkingDays();

        if (actualDays < minDays) {
            return RuleResult.failed(CODE, NAME, getPhase(), RuleSeverity.BLOCKING,
                    "Internship duration (" + actualDays + " days) is below the required minimum of " + minDays + " working days.");
        }
        return RuleResult.passed(CODE, NAME, getPhase());
    }
}
