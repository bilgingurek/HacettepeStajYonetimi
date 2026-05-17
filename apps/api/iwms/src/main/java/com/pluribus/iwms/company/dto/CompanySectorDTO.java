package com.pluribus.iwms.company.dto;

public record CompanySectorDTO(
        Long id,
        String code,
        String name,
        boolean active
) {
}
