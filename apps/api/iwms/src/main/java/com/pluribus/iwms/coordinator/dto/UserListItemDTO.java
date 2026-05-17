package com.pluribus.iwms.coordinator.dto;

import java.time.Instant;
import java.util.List;

public record UserListItemDTO(
        Long id,
        String firstName,
        String lastName,
        String email,
        List<String> roles,
        String accountStatus,
        boolean enabled,
        Instant createdAt,
        String studentNumber,
        String department
) {}
