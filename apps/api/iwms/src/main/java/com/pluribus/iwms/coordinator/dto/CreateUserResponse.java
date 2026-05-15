package com.pluribus.iwms.coordinator.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Response body returned after a successful generic user creation.
 * Returned by {@code POST /api/coordinator/users/create}.
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateUserResponse {

    private Long userId;
    private String email;
    private String firstName;
    private String lastName;
    private String role;
    private String message;
}
