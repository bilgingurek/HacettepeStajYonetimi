package com.pluribus.iwms.rules.impl;

import com.pluribus.iwms.rules.engine.*;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * Blocks submission when the document upload deadline has passed.
 * Mirrors the deadline logic already present in StudentInternshipApplicationService
 * but evaluated as a proper rule so it appears in the rule summary.
 */
@Component
public class DeadlineSubmissionWindowRule extends AbstractRule {

    private static final String CODE = "DEADLINE_SUBMISSION_WINDOW";
    private static final String NAME = "Submission Deadline Window";

    @Override public String getCode() { return CODE; }
    @Override public String getName() { return NAME; }
    @Override public RulePhase getPhase() { return RulePhase.APPLICATION; }

    @Override
    protected boolean supports(RuleContext ctx) {
        boolean enforced = ctx.getConfigBool(CODE, "DEADLINE_ENFORCED", false);
        return enforced && ctx.getInternship().getEndDate() != null;
    }

    @Override
    protected RuleResult check(RuleContext ctx) {
        int daysAfterEnd = ctx.getConfigInt(CODE, "DEADLINE_DAYS_AFTER_END", 30);
        LocalDate endDate = ctx.getInternship().getEndDate();
        LocalDate deadline = endDate.plusDays(Math.max(0, daysAfterEnd));
        LocalDate today = LocalDate.now();

        if (today.isAfter(deadline)) {
            return RuleResult.failed(CODE, NAME, getPhase(), RuleSeverity.BLOCKING,
                    "The submission deadline (" + deadline + ") has passed. Documents can no longer be submitted.");
        }
        return RuleResult.passed(CODE, NAME, getPhase());
    }
}
