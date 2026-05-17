package com.pluribus.iwms.company.dto;

import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class UpdateCompanyRequest {

    @Size(min = 1, max = 150, message = "name must be between 1 and 150 characters")
    private String name;

    @Size(max = 100, message = "sector must be at most 100 characters")
    private String sector;

    private String description;

    @Size(max = 255, message = "website must be at most 255 characters")
    private String website;

    private String address;
}
