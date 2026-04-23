package com.pluribus.iwms.rules.dto;

import java.util.List;

public record RuleEvaluationSummaryDTO(
        String phase,
        List<RuleResultDTO> results,
        boolean hasBlockingFailure,
        boolean hasWarnings
) {}
