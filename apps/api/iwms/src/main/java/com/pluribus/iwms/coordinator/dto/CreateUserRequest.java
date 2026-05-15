package com.pluribus.iwms.coordinator.dto;

import com.pluribus.iwms.auth.domain.RoleName;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Request body for creating a single non-student user account.
 * Used by {@code POST /api/coordinator/users/create}.
 * Accepted roles: COORDINATOR, SUPERVISOR, TEACHING_ASSISTANT.
 * ADMIN and STUDENT are explicitly rejected in the service layer.
 */
@Getter
@NoArgsConstructor
public class CreateUserRequest {

    @NotBlank(message = "First name is required")
    private String firstName;

    @NotBlank(message = "Last name is required")
    private String lastName;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    private String email;

    /**
     * Optional department. Stored when the target profile table supports it.
     */
    private String department;

    /**
     * Target role. Must be one of the seeded {@link RoleName} values.
     * ADMIN and STUDENT will be rejected by the service with a clear error.
     */
    @NotNull(message = "Role is required")
    private RoleName role;
}
