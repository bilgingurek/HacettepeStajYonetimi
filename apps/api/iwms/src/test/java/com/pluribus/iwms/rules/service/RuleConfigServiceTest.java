package com.pluribus.iwms.rules.service;

import com.pluribus.iwms.internship.domain.enums.InternshipDocumentType;
import com.pluribus.iwms.rules.domain.RuleConfig;
import com.pluribus.iwms.rules.domain.RuleViolation;
import com.pluribus.iwms.rules.dto.RuleConfigDTO;
import com.pluribus.iwms.rules.dto.RuleResultDTO;
import com.pluribus.iwms.rules.dto.UpdateRuleConfigRequest;
import com.pluribus.iwms.rules.engine.*;
import com.pluribus.iwms.rules.repository.RuleConfigRepository;
import com.pluribus.iwms.rules.repository.RuleViolationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RuleConfigServiceTest {

    @Mock private RuleConfigRepository ruleConfigRepository;
    @Mock private RuleViolationRepository ruleViolationRepository;

    @InjectMocks private RuleConfigService service;

    // -----------------------------------------------------------------------
    // Helpers
    // -----------------------------------------------------------------------

    private RuleConfig configEntity(Long id, String ruleCode, String key, String value, boolean enabled) {
        RuleConfig c = new RuleConfig();
        c.setId(id);
        c.setRuleCode(ruleCode);
        c.setParameterKey(key);
        c.setParameterValue(value);
        c.setValueType("INT");
        c.setEnabled(enabled);
        c.setScopeType("GLOBAL");
        c.setAcademicPeriodId(null);
        c.setUpdatedAt(Instant.now());
        c.setUpdatedBy(null);
        return c;
    }

    private RuleViolation violationEntity(Long internshipId, String ruleCode, String status, String severity) {
        RuleViolation v = new RuleViolation();
        v.setInternshipId(internshipId);
        v.setRuleCode(ruleCode);
        v.setRuleName("Rule " + ruleCode);
        v.setPhase("APPLICATION");
        v.setStatus(status);
        v.setSeverity(severity);
        v.setMessage("Violation for " + ruleCode);
        v.setDetectedAt(Instant.now());
        return v;
    }

    // -----------------------------------------------------------------------
    // getAllConfigs
    // -----------------------------------------------------------------------

    @Test
    void getAllConfigs_returns_all_configs_sorted() {
        var c1 = configEntity(1L, "ENGLISH_REPORT", "BLOCKING", "false", true);
        var c2 = configEntity(2L, "MINIMUM_DURATION", "MIN_WORKING_DAYS", "20", true);

        when(ruleConfigRepository.findAllByOrderByRuleCodeAscParameterKeyAsc())
                .thenReturn(List.of(c1, c2));

        List<RuleConfigDTO> result = service.getAllConfigs();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).ruleCode()).isEqualTo("ENGLISH_REPORT");
        assertThat(result.get(0).parameterKey()).isEqualTo("BLOCKING");
        assertThat(result.get(0).enabled()).isTrue();
        assertThat(result.get(1).ruleCode()).isEqualTo("MINIMUM_DURATION");
    }

    @Test
    void getAllConfigs_returns_empty_list_when_no_configs() {
        when(ruleConfigRepository.findAllByOrderByRuleCodeAscParameterKeyAsc())
                .thenReturn(List.of());

        assertThat(service.getAllConfigs()).isEmpty();
    }

    // -----------------------------------------------------------------------
    // updateConfig — happy path
    // -----------------------------------------------------------------------

    @Test
    void updateConfig_updates_value_and_enabled_and_updatedBy() {
        var entity = configEntity(1L, "MINIMUM_DURATION", "MIN_WORKING_DAYS", "20", true);
        when(ruleConfigRepository.findById(1L)).thenReturn(Optional.of(entity));
        when(ruleConfigRepository.save(entity)).thenReturn(entity);

        var req = new UpdateRuleConfigRequest("30", false);
        RuleConfigDTO dto = service.updateConfig(1L, req, "coordinator@test.com");

        assertThat(dto.parameterValue()).isEqualTo("30");
        assertThat(dto.enabled()).isFalse();
        assertThat(dto.updatedBy()).isEqualTo("coordinator@test.com");
        verify(ruleConfigRepository).save(entity);
    }

    @Test
    void updateConfig_keeps_other_fields_unchanged() {
        var entity = configEntity(5L, "ENGLISH_REPORT", "BLOCKING", "false", false);
        when(ruleConfigRepository.findById(5L)).thenReturn(Optional.of(entity));
        when(ruleConfigRepository.save(entity)).thenReturn(entity);

        service.updateConfig(5L, new UpdateRuleConfigRequest("true", true), "admin@test.com");

        assertThat(entity.getRuleCode()).isEqualTo("ENGLISH_REPORT");
        assertThat(entity.getScopeType()).isEqualTo("GLOBAL");
        assertThat(entity.getValueType()).isEqualTo("INT");
    }

    @Test
    void updateConfig_throws_NoSuchElementException_when_id_not_found() {
        when(ruleConfigRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                service.updateConfig(99L, new UpdateRuleConfigRequest("25", true), "admin@test.com")
        ).isInstanceOf(NoSuchElementException.class)
         .hasMessageContaining("ruleConfigNotFound");

        verify(ruleConfigRepository, never()).save(any());
    }

    // -----------------------------------------------------------------------
    // getViolationsForInternship
    // -----------------------------------------------------------------------

    @Test
    void getViolationsForInternship_returns_mapped_dtos_in_order() {
        var v1 = violationEntity(1L, "MINIMUM_DURATION", "FAILED", "BLOCKING");
        var v2 = violationEntity(1L, "ENGLISH_REPORT", "FAILED", "WARNING");

        when(ruleViolationRepository.findByInternshipIdOrderByDetectedAtDesc(1L))
                .thenReturn(List.of(v1, v2));

        List<RuleResultDTO> result = service.getViolationsForInternship(1L);

        assertThat(result).hasSize(2);
        assertThat(result.get(0).ruleCode()).isEqualTo("MINIMUM_DURATION");
        assertThat(result.get(0).status()).isEqualTo("FAILED");
        assertThat(result.get(0).severity()).isEqualTo("BLOCKING");
        assertThat(result.get(1).ruleCode()).isEqualTo("ENGLISH_REPORT");
        assertThat(result.get(1).severity()).isEqualTo("WARNING");
    }

    @Test
    void getViolationsForInternship_returns_empty_when_no_violations() {
        when(ruleViolationRepository.findByInternshipIdOrderByDetectedAtDesc(42L))
                .thenReturn(List.of());

        assertThat(service.getViolationsForInternship(42L)).isEmpty();
    }

    // -----------------------------------------------------------------------
    // toSummaryDTO — static mapper
    // -----------------------------------------------------------------------

    @Test
    void toSummaryDTO_maps_phase_and_results_correctly() {
        List<RuleResult> results = List.of(
                RuleResult.passed("MIN", "Minimum Duration", RulePhase.APPLICATION),
                RuleResult.failed("ENG", "English Report", RulePhase.APPLICATION, RuleSeverity.WARNING, "Not a PDF")
        );
        var summary = new RuleEvaluationSummary(RulePhase.APPLICATION, results);

        var dto = RuleConfigService.toSummaryDTO(summary);

        assertThat(dto.phase()).isEqualTo("APPLICATION");
        assertThat(dto.results()).hasSize(2);
        assertThat(dto.results().get(0).ruleCode()).isEqualTo("MIN");
        assertThat(dto.results().get(0).status()).isEqualTo("PASSED");
        assertThat(dto.results().get(1).severity()).isEqualTo("WARNING");
        assertThat(dto.hasBlockingFailure()).isFalse();
        assertThat(dto.hasWarnings()).isTrue();
    }

    @Test
    void toSummaryDTO_hasBlockingFailure_is_true_when_blocking_fails() {
        List<RuleResult> results = List.of(
                RuleResult.failed("MIN", "Minimum Duration", RulePhase.APPLICATION, RuleSeverity.BLOCKING, "Too short")
        );
        var summary = new RuleEvaluationSummary(RulePhase.APPLICATION, results);

        var dto = RuleConfigService.toSummaryDTO(summary);

        assertThat(dto.hasBlockingFailure()).isTrue();
        assertThat(dto.hasWarnings()).isFalse();
    }

    // -----------------------------------------------------------------------
    // toDTO — static mapper
    // -----------------------------------------------------------------------

    @Test
    void toDTO_maps_all_fields_correctly() {
        Instant now = Instant.now();
        var entity = configEntity(7L, "NO_FIRST_YEAR", "ENABLED", "true", true);
        entity.setUpdatedAt(now);
        entity.setUpdatedBy("system");

        RuleConfigDTO dto = RuleConfigService.toDTO(entity);

        assertThat(dto.id()).isEqualTo(7L);
        assertThat(dto.ruleCode()).isEqualTo("NO_FIRST_YEAR");
        assertThat(dto.parameterKey()).isEqualTo("ENABLED");
        assertThat(dto.parameterValue()).isEqualTo("true");
        assertThat(dto.valueType()).isEqualTo("INT");
        assertThat(dto.enabled()).isTrue();
        assertThat(dto.scopeType()).isEqualTo("GLOBAL");
        assertThat(dto.academicPeriodId()).isNull();
        assertThat(dto.updatedAt()).isEqualTo(now);
        assertThat(dto.updatedBy()).isEqualTo("system");
    }
}
