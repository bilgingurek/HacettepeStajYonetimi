package com.pluribus.iwms.company.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class CreateCompanySectorRequest {

    @NotBlank(message = "sector name is required")
    @Size(max = 100, message = "sector name must be at most 100 characters")
    private String name;
}
