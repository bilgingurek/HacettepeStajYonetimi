package com.pluribus.iwms.rules.impl;

import com.pluribus.iwms.rules.engine.*;
import org.springframework.stereotype.Component;

/**
 * Prevents submitting an internship at a company already used in a previous internship,
 * when the PREVENT_DUPLICATE_COMPANY config is enabled.
 */
@Component
public class DuplicateOrganizationRule extends AbstractRule {

    private static final String CODE = "DUPLICATE_ORGANIZATION";
    private static final String NAME = "Duplicate Organization";

    @Override public String getCode() { return CODE; }
    @Override public String getName() { return NAME; }
    @Override public RulePhase getPhase() { return RulePhase.APPLICATION; }

    @Override
    protected boolean supports(RuleContext ctx) {
        boolean preventDuplicate = ctx.getConfigBool(CODE, "PREVENT_DUPLICATE_COMPANY", false);
        return preventDuplicate && ctx.getInternship().getCompanyId() != null;
    }

    @Override
    protected RuleResult check(RuleContext ctx) {
        Long companyId = ctx.getInternship().getCompanyId();

        boolean duplicate = ctx.getExistingInternships().stream()
                .anyMatch(i -> companyId.equals(i.getCompanyId()));

        if (duplicate) {
            return RuleResult.failed(CODE, NAME, getPhase(), RuleSeverity.BLOCKING,
                    "You have already completed an internship at this organization. Policy does not permit duplicate organization internships.");
        }
        return RuleResult.passed(CODE, NAME, getPhase());
    }
}
