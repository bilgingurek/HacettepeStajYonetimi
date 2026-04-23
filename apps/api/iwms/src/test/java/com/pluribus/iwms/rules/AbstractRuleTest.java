package com.pluribus.iwms.rules;

import com.pluribus.iwms.internship.domain.Internship;
import com.pluribus.iwms.rules.engine.*;
import com.pluribus.iwms.student.domain.StudentProfile;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests AbstractRule's supports() guard and exception safety wrapping.
 */
class AbstractRuleTest {

    // A rule that supports() returns false
    static class AlwaysSkippedRule extends AbstractRule {
        @Override public String getCode()  { return "SKIP_RULE"; }
        @Override public String getName()  { return "Always Skipped"; }
        @Override public RulePhase getPhase() { return RulePhase.APPLICATION; }

        @Override protected boolean supports(RuleContext ctx) { return false; }

        @Override
        protected RuleResult check(RuleContext ctx) {
            throw new IllegalStateException("Should never be called");
        }
    }

    // A rule that throws inside check()
    static class ThrowingRule extends AbstractRule {
        @Override public String getCode()  { return "THROW_RULE"; }
        @Override public String getName()  { return "Throwing Rule"; }
        @Override public RulePhase getPhase() { return RulePhase.APPLICATION; }

        @Override
        protected RuleResult check(RuleContext ctx) {
            throw new RuntimeException("Simulated infrastructure failure");
        }
    }

    private RuleContext emptyCtx() {
        return RuleContext.builder()
                .internship(Internship.builder().build())
                .studentProfile(StudentProfile.builder().classYear(3).build())
                .existingInternships(List.of())
                .uploadedDocuments(List.of())
                .ruleConfigs(Map.of())
                .build();
    }

    @Test
    void returns_skipped_when_supports_is_false() {
        RuleResult result = new AlwaysSkippedRule().evaluate(emptyCtx());
        assertThat(result.status()).isEqualTo(RuleResultStatus.SKIPPED);
    }

    @Test
    void returns_error_result_when_check_throws() {
        RuleResult result = new ThrowingRule().evaluate(emptyCtx());
        assertThat(result.status()).isEqualTo(RuleResultStatus.ERROR);
        assertThat(result.message()).contains("Simulated infrastructure failure");
    }

    @Test
    void error_result_severity_is_warning_not_blocking() {
        // Error in rule processing should not falsely block submissions
        RuleResult result = new ThrowingRule().evaluate(emptyCtx());
        assertThat(result.severity()).isEqualTo(RuleSeverity.WARNING);
    }
}
