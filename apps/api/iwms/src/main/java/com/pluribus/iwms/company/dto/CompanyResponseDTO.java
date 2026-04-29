package com.pluribus.iwms.company.dto;

public record CompanyResponseDTO(
        Long id,
        String name,
        String sector,
        String description,
        String website,
        String address,
        String status,
        long internshipCount
) {}
