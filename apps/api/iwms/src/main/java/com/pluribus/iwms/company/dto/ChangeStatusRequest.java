package com.pluribus.iwms.company.dto;

import com.pluribus.iwms.company.domain.enums.CompanyStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class ChangeStatusRequest {

    @NotNull(message = "newStatus is required")
    private CompanyStatus newStatus;
}
