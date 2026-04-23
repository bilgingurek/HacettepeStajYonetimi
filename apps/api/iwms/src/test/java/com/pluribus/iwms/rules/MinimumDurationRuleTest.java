package com.pluribus.iwms.rules;

import com.pluribus.iwms.internship.domain.Internship;
import com.pluribus.iwms.rules.domain.RuleConfig;
import com.pluribus.iwms.rules.engine.*;
import com.pluribus.iwms.rules.impl.MinimumDurationRule;
import com.pluribus.iwms.student.domain.StudentProfile;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class MinimumDurationRuleTest {

    private final MinimumDurationRule rule = new MinimumDurationRule();

    private RuleContext contextWithDays(int workingDays, int configMin) {
        Internship internship = Internship.builder().workingDays(workingDays).build();
        StudentProfile profile = StudentProfile.builder().classYear(2).build();

        RuleConfig config = RuleConfig.builder()
                .ruleCode("MINIMUM_DURATION")
                .parameterKey("MIN_WORKING_DAYS")
                .parameterValue(String.valueOf(configMin))
                .enabled(true)
                .build();

        return RuleContext.builder()
                .internship(internship)
                .studentProfile(profile)
                .existingInternships(List.of())
                .uploadedDocuments(List.of())
                .ruleConfigs(Map.of("MINIMUM_DURATION:MIN_WORKING_DAYS", config))
                .build();
    }

    @Test
    void passes_when_working_days_meet_minimum() {
        RuleResult result = rule.evaluate(contextWithDays(20, 20));
        assertThat(result.status()).isEqualTo(RuleResultStatus.PASSED);
    }

    @Test
    void passes_when_working_days_exceed_minimum() {
        RuleResult result = rule.evaluate(contextWithDays(45, 20));
        assertThat(result.status()).isEqualTo(RuleResultStatus.PASSED);
    }

    @Test
    void fails_when_working_days_below_minimum() {
        RuleResult result = rule.evaluate(contextWithDays(15, 20));
        assertThat(result.status()).isEqualTo(RuleResultStatus.FAILED);
        assertThat(result.severity()).isEqualTo(RuleSeverity.BLOCKING);
    }

    @Test
    void skipped_when_internship_has_null_working_days() {
        Internship internship = Internship.builder().workingDays(null).build();
        StudentProfile profile = StudentProfile.builder().classYear(2).build();
        RuleContext ctx = RuleContext.builder()
                .internship(internship)
                .studentProfile(profile)
                .existingInternships(List.of())
                .uploadedDocuments(List.of())
                .ruleConfigs(Map.of())
                .build();

        RuleResult result = rule.evaluate(ctx);
        assertThat(result.status()).isEqualTo(RuleResultStatus.SKIPPED);
    }
}
