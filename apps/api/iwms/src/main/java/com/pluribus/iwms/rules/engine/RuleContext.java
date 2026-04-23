package com.pluribus.iwms.rules.engine;

import com.pluribus.iwms.internship.domain.Internship;
import com.pluribus.iwms.internship.domain.InternshipDocument;
import com.pluribus.iwms.rules.domain.RuleConfig;
import com.pluribus.iwms.student.domain.StudentProfile;
import lombok.Builder;
import lombok.Getter;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Carries all data needed by any rule evaluation.
 * Built once per submission by {@link RuleContextFactory} and passed to every rule.
 */
@Getter
@Builder
public class RuleContext {

    /** The internship being submitted. */
    private final Internship internship;

    /** The student who owns the internship. */
    private final StudentProfile studentProfile;

    /**
     * All non-DRAFT internships for this student across all periods.
     * Used for duplicate-org checks and completion checks.
     */
    private final List<Internship> existingInternships;

    /** Documents already uploaded for this internship. */
    private final List<InternshipDocument> uploadedDocuments;

    /**
     * All active rule configs keyed by "{ruleCode}:{parameterKey}".
     * e.g. "MINIMUM_DURATION:MIN_WORKING_DAYS" → RuleConfig
     */
    private final Map<String, RuleConfig> ruleConfigs;

    /**
     * Convenience: look up a config value by rule code + parameter key.
     * Returns {@link Optional#empty()} if the key is not configured or the rule is disabled.
     */
    public Optional<RuleConfig> getConfig(String ruleCode, String parameterKey) {
        return Optional.ofNullable(ruleConfigs.get(ruleCode + ":" + parameterKey));
    }

    public String getConfigValue(String ruleCode, String parameterKey, String defaultValue) {
        return getConfig(ruleCode, parameterKey)
                .map(RuleConfig::getParameterValue)
                .orElse(defaultValue);
    }

    public int getConfigInt(String ruleCode, String parameterKey, int defaultValue) {
        return getConfig(ruleCode, parameterKey)
                .map(c -> {
                    try { return Integer.parseInt(c.getParameterValue()); }
                    catch (NumberFormatException e) { return defaultValue; }
                })
                .orElse(defaultValue);
    }

    public boolean getConfigBool(String ruleCode, String parameterKey, boolean defaultValue) {
        return getConfig(ruleCode, parameterKey)
                .map(c -> Boolean.parseBoolean(c.getParameterValue()))
                .orElse(defaultValue);
    }
}
