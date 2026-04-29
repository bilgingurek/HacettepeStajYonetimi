package com.pluribus.iwms.rules.dto;

import java.util.List;

public record RuleResultDTO(
        String ruleCode,
        String ruleName,
        String phase,
        String status,
        String severity,
        String message
) {}

