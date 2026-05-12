package com.pluribus.iwms.profile.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Accepted by PATCH /api/profile/me.
 * Only safe, user-owned fields are exposed here.
 * Protected fields (role, status, email, id) are intentionally absent.
 */
@Getter
@Setter
@NoArgsConstructor
public class UpdateProfileRequest {

    @NotBlank(message = "First name must not be blank")
    @Size(max = 100, message = "First name must be at most 100 characters")
    private String firstName;

    @NotBlank(message = "Last name must not be blank")
    @Size(max = 100, message = "Last name must be at most 100 characters")
    private String lastName;
}
