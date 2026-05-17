package com.pluribus.iwms.coordinator.dto;

public record UserStatsDTO(
        long totalUsers,
        long activeStudents,
        long pendingSetup
) {}
