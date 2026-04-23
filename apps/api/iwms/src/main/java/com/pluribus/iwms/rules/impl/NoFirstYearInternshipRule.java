package com.pluribus.iwms.rules.impl;

import com.pluribus.iwms.rules.engine.*;
import org.springframework.stereotype.Component;

/**
 * Blocks first-year students from submitting an internship application.
 * If classYear is null it is treated as year 1 (ineligible).
 */
@Component
public class NoFirstYearInternshipRule extends AbstractRule {

    private static final String CODE = "NO_FIRST_YEAR_INTERNSHIP";
    private static final String NAME = "No First-Year Internship";

    @Override public String getCode() { return CODE; }
    @Override public String getName() { return NAME; }
    @Override public RulePhase getPhase() { return RulePhase.APPLICATION; }

    @Override
    protected RuleResult check(RuleContext ctx) {
        Integer classYear = ctx.getStudentProfile().getClassYear();

        if (classYear == null || classYear <= 1) {
            return RuleResult.failed(CODE, NAME, getPhase(), RuleSeverity.BLOCKING,
                    "Students in their first year (or with unknown class year) are not eligible to submit an internship application.");
        }
        return RuleResult.passed(CODE, NAME, getPhase());
    }
}
