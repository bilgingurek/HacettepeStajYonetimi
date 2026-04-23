package com.pluribus.iwms.rules.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UpdateRuleConfigRequest(
        @NotBlank String parameterValue,
        @NotNull Boolean enabled
) {}
