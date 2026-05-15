package com.pluribus.iwms.rules.service;

import com.pluribus.iwms.rules.domain.RuleConfig;
import com.pluribus.iwms.rules.dto.RuleConfigDTO;
import com.pluribus.iwms.rules.dto.RuleEvaluationSummaryDTO;
import com.pluribus.iwms.rules.dto.RuleResultDTO;
import com.pluribus.iwms.rules.dto.UpdateRuleConfigRequest;
import com.pluribus.iwms.rules.engine.RuleEvaluationSummary;
import com.pluribus.iwms.rules.repository.RuleConfigRepository;
import com.pluribus.iwms.rules.repository.RuleViolationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class RuleConfigService {

    private final RuleConfigRepository ruleConfigRepository;
    private final RuleViolationRepository ruleViolationRepository;

    @Transactional(readOnly = true)
    public List<RuleConfigDTO> getAllConfigs() {
        return ruleConfigRepository.findAllByOrderByRuleCodeAscParameterKeyAsc()
                .stream()
                .map(c -> toDTO(c))
                .toList();
    }

    @Transactional
    public RuleConfigDTO updateConfig(Long id, UpdateRuleConfigRequest req, String updatedBy) {
        RuleConfig config = ruleConfigRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("ruleConfigNotFound"));

        config.setParameterValue(req.parameterValue());
        config.setEnabled(req.enabled());
        config.setUpdatedBy(updatedBy);

        return toDTO(ruleConfigRepository.save(config));
    }

    @Transactional(readOnly = true)
    public List<RuleResultDTO> getViolationsForInternship(Long internshipId) {
        return ruleViolationRepository.findByInternshipIdOrderByDetectedAtDesc(internshipId)
                .stream()
                .map(v -> new RuleResultDTO(
                        v.getRuleCode(),
                        v.getRuleName(),
                        v.getPhase(),
                        v.getStatus(),
                        v.getSeverity(),
                        v.getMessage()
                ))
                .toList();
    }

    /** Maps domain entity → DTO. */
    public static RuleConfigDTO toDTO(RuleConfig c) {
        return new RuleConfigDTO(
                c.getId(), c.getRuleCode(), c.getParameterKey(), c.getParameterValue(),
                c.getValueType(), c.isEnabled(), c.getScopeType(),
                c.getInternshipPeriod(), c.getUpdatedAt(), c.getUpdatedBy()
        );
    }

    /** Maps engine summary → API DTO. */
    public static RuleEvaluationSummaryDTO toSummaryDTO(RuleEvaluationSummary summary) {
        List<RuleResultDTO> resultDTOs = summary.results().stream()
                .map(r -> new RuleResultDTO(
                        r.ruleCode(), r.ruleName(),
                        r.phase().name(), r.status().name(),
                        r.severity().name(), r.message()
                ))
                .toList();
        return new RuleEvaluationSummaryDTO(
                summary.phase().name(), resultDTOs,
                summary.hasBlockingFailure(), summary.hasWarnings()
        );
    }
}
