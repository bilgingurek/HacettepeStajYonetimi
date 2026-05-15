package com.pluribus.iwms.coordinator.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pluribus.iwms.common.audit.annotation.Auditable;
import com.pluribus.iwms.coordinator.dto.CreateUserRequest;
import com.pluribus.iwms.coordinator.dto.CreateUserResponse;
import com.pluribus.iwms.coordinator.service.UserImportService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/coordinator/users")
@RequiredArgsConstructor
public class UserCreationController {

    private final UserImportService userImportService;

    /**
     * Create a single non-student user account (COORDINATOR, SUPERVISOR, TEACHING_ASSISTANT).
     * Requesting ADMIN or STUDENT roles returns 400.
     * COORDINATOR and ADMIN callers only.
     */
    @Auditable(actionType = "CREATE", targetEntity = "USER")
    @PostMapping("/create")
    @PreAuthorize("hasAnyRole('COORDINATOR', 'ADMIN')")
    public ResponseEntity<CreateUserResponse> createUser(
            @Valid @RequestBody CreateUserRequest request) {

        CreateUserResponse response = userImportService.createUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
