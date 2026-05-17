package com.pluribus.iwms.coordinator.controller;

import com.pluribus.iwms.auth.domain.AccountStatus;
import com.pluribus.iwms.auth.domain.RoleName;
import com.pluribus.iwms.coordinator.dto.UserListResponse;
import com.pluribus.iwms.coordinator.dto.UserStatsDTO;
import com.pluribus.iwms.coordinator.service.UserListingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/coordinator/users")
@RequiredArgsConstructor
public class UserListingController {

    private final UserListingService userListingService;

    @GetMapping
    @PreAuthorize("hasAnyRole('COORDINATOR', 'ADMIN')")
    public ResponseEntity<UserListResponse> listUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String status) {

        RoleName roleName = parseEnum(RoleName.class, role);
        AccountStatus accountStatus = parseEnum(AccountStatus.class, status);

        UserListResponse response = userListingService.listUsers(page, size, search, roleName, accountStatus);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/stats")
    @PreAuthorize("hasAnyRole('COORDINATOR', 'ADMIN')")
    public ResponseEntity<UserStatsDTO> getStats() {
        return ResponseEntity.ok(userListingService.getStats());
    }

    private <E extends Enum<E>> E parseEnum(Class<E> type, String value) {
        if (value == null || value.isBlank()) return null;
        try {
            return Enum.valueOf(type, value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
