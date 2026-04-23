package com.pluribus.iwms.rules;

import com.pluribus.iwms.internship.domain.Internship;
import com.pluribus.iwms.rules.domain.RuleConfig;
import com.pluribus.iwms.rules.engine.*;
import com.pluribus.iwms.rules.impl.DuplicateOrganizationRule;
import com.pluribus.iwms.student.domain.StudentProfile;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class DuplicateOrganizationRuleTest {

    private final DuplicateOrganizationRule rule = new DuplicateOrganizationRule();

    private RuleConfig preventDuplicateConfig(boolean value) {
        return RuleConfig.builder()
                .ruleCode("DUPLICATE_ORGANIZATION")
                .parameterKey("PREVENT_DUPLICATE_COMPANY")
                .parameterValue(String.valueOf(value))
                .enabled(true)
                .build();
    }

    private RuleContext buildContext(Long currentCompanyId, List<Internship> existing, boolean preventDuplicate) {
        Internship internship = Internship.builder().companyId(currentCompanyId).workingDays(30).build();
        StudentProfile profile = StudentProfile.builder().classYear(3).build();

        Map<String, RuleConfig> configs = preventDuplicate
                ? Map.of("DUPLICATE_ORGANIZATION:PREVENT_DUPLICATE_COMPANY", preventDuplicateConfig(true))
                : Map.of();

        return RuleContext.builder()
                .internship(internship)
                .studentProfile(profile)
                .existingInternships(existing)
                .uploadedDocuments(List.of())
                .ruleConfigs(configs)
                .build();
    }

    @Test
    void passes_when_no_duplicate_company() {
        Internship previous = Internship.builder().companyId(99L).build();
        RuleResult result = rule.evaluate(buildContext(42L, List.of(previous), true));
        assertThat(result.status()).isEqualTo(RuleResultStatus.PASSED);
    }

    @Test
    void fails_when_duplicate_company_found_and_rule_enabled() {
        Internship previous = Internship.builder().companyId(42L).build();
        RuleResult result = rule.evaluate(buildContext(42L, List.of(previous), true));
        assertThat(result.status()).isEqualTo(RuleResultStatus.FAILED);
        assertThat(result.severity()).isEqualTo(RuleSeverity.BLOCKING);
    }

    @Test
    void skipped_when_rule_disabled() {
        Internship previous = Internship.builder().companyId(42L).build();
        // preventDuplicate = false → supports() returns false → SKIPPED
        RuleResult result = rule.evaluate(buildContext(42L, List.of(previous), false));
        assertThat(result.status()).isEqualTo(RuleResultStatus.SKIPPED);
    }
}
