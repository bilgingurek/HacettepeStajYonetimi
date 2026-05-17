package com.pluribus.iwms.coordinator.dto;

import java.util.List;

public record UserListResponse(
        List<UserListItemDTO> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {}
