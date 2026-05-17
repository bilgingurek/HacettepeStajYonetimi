package com.pluribus.iwms.company.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class CreateCompanyRequest {

    @NotBlank(message = "name is required")
    @Size(max = 150, message = "name must be at most 150 characters")
    private String name;

    @Size(max = 100, message = "sector must be at most 100 characters")
    private String sector;

    private String description;

    @Size(max = 255, message = "website must be at most 255 characters")
    private String website;

    private String address;
}
