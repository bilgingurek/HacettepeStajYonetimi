package com.pluribus.iwms.rules;

import com.pluribus.iwms.internship.domain.Internship;
import com.pluribus.iwms.rules.engine.*;
import com.pluribus.iwms.rules.impl.NoFirstYearInternshipRule;
import com.pluribus.iwms.student.domain.StudentProfile;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class NoFirstYearInternshipRuleTest {

    private final NoFirstYearInternshipRule rule = new NoFirstYearInternshipRule();

    private RuleContext contextWithClassYear(Integer classYear) {
        Internship internship = Internship.builder().workingDays(30).build();
        StudentProfile profile = StudentProfile.builder().classYear(classYear).build();
        return RuleContext.builder()
                .internship(internship)
                .studentProfile(profile)
                .existingInternships(List.of())
                .uploadedDocuments(List.of())
                .ruleConfigs(Map.of())
                .build();
    }

    @Test
    void passes_when_class_year_is_2() {
        assertThat(rule.evaluate(contextWithClassYear(2)).status())
                .isEqualTo(RuleResultStatus.PASSED);
    }

    @Test
    void passes_when_class_year_is_4() {
        assertThat(rule.evaluate(contextWithClassYear(4)).status())
                .isEqualTo(RuleResultStatus.PASSED);
    }

    @Test
    void fails_when_class_year_is_1() {
        RuleResult result = rule.evaluate(contextWithClassYear(1));
        assertThat(result.status()).isEqualTo(RuleResultStatus.FAILED);
        assertThat(result.severity()).isEqualTo(RuleSeverity.BLOCKING);
    }

    @Test
    void fails_when_class_year_is_null() {
        RuleResult result = rule.evaluate(contextWithClassYear(null));
        assertThat(result.status()).isEqualTo(RuleResultStatus.FAILED);
        assertThat(result.severity()).isEqualTo(RuleSeverity.BLOCKING);
    }
}
