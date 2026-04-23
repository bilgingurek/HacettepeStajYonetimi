package com.pluribus.iwms.rules;

import com.pluribus.iwms.internship.domain.Internship;
import com.pluribus.iwms.rules.domain.RuleConfig;
import com.pluribus.iwms.rules.engine.*;
import com.pluribus.iwms.rules.impl.DeadlineSubmissionWindowRule;
import com.pluribus.iwms.student.domain.StudentProfile;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class DeadlineSubmissionWindowRuleTest {

    private final DeadlineSubmissionWindowRule rule = new DeadlineSubmissionWindowRule();

    private RuleConfig config(String key, String value) {
        return RuleConfig.builder()
                .ruleCode("DEADLINE_SUBMISSION_WINDOW")
                .parameterKey(key)
                .parameterValue(value)
                .enabled(true)
                .build();
    }

    private RuleContext contextWithEndDate(LocalDate endDate, boolean enforced, int daysAfterEnd) {
        Internship internship = Internship.builder()
                .workingDays(30)
                .endDate(endDate)
                .build();
        StudentProfile profile = StudentProfile.builder().classYear(3).build();

        Map<String, RuleConfig> configs = Map.of(
                "DEADLINE_SUBMISSION_WINDOW:DEADLINE_ENFORCED", config("DEADLINE_ENFORCED", String.valueOf(enforced)),
                "DEADLINE_SUBMISSION_WINDOW:DEADLINE_DAYS_AFTER_END", config("DEADLINE_DAYS_AFTER_END", String.valueOf(daysAfterEnd))
        );

        return RuleContext.builder()
                .internship(internship)
                .studentProfile(profile)
                .existingInternships(List.of())
                .uploadedDocuments(List.of())
                .ruleConfigs(configs)
                .build();
    }

    @Test
    void passes_when_deadline_not_enforced() {
        // enforced = false → supports() returns false → SKIPPED
        RuleResult result = rule.evaluate(contextWithEndDate(LocalDate.of(2020, 1, 1), false, 30));
        assertThat(result.status()).isEqualTo(RuleResultStatus.SKIPPED);
    }

    @Test
    void passes_when_within_deadline() {
        // end date is far in the future → still within window
        RuleResult result = rule.evaluate(contextWithEndDate(LocalDate.now().plusDays(60), true, 30));
        assertThat(result.status()).isEqualTo(RuleResultStatus.PASSED);
    }

    @Test
    void fails_when_deadline_passed() {
        // End date + 30 days < today
        RuleResult result = rule.evaluate(contextWithEndDate(LocalDate.now().minusDays(60), true, 30));
        assertThat(result.status()).isEqualTo(RuleResultStatus.FAILED);
        assertThat(result.severity()).isEqualTo(RuleSeverity.BLOCKING);
    }
}
