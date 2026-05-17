package com.pluribus.iwms.company.dto;

import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class UpdateCompanySectorRequest {

    @Size(min = 1, max = 100, message = "sector name must be between 1 and 100 characters")
    private String name;

    private Boolean active;
}
