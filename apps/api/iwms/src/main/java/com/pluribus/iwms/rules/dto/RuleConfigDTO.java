package com.pluribus.iwms.rules.dto;

import java.time.Instant;

public record RuleConfigDTO(
        Long id,
        String ruleCode,
        String parameterKey,
        String parameterValue,
        String valueType,
        boolean enabled,
        String scopeType,
        Long internshipPeriod,
        Instant updatedAt,
        String updatedBy
) {}
