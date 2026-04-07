package com.pluribus.iwms.coordinator.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Request body for creating a single student account.
 * Used by both COORDINATOR and ADMIN.
 */
@Getter
@NoArgsConstructor
public class CreateStudentRequest {

    @NotBlank(message = "First name is required")
    private String firstName;

    @NotBlank(message = "Last name is required")
    private String lastName;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    private String email;

    @NotBlank(message = "Student number is required")
    private String studentNumber;

    @NotBlank(message = "Department is required")
    private String department;

    @NotNull(message = "Class year is required")
    @Min(value = 1, message = "Class year must be between 1 and 6")
    @Max(value = 6, message = "Class year must be between 1 and 6")
    private Integer classYear;

    /**
     * Optional: NORMAL, DOUBLE_MAJOR, MINOR — stored as plain string.
     */
    private String programType;

    @NotBlank(message = "Eligibility status is required")
    @Pattern(
        regexp = "ELIGIBLE|NOT_ELIGIBLE|BLOCKED",
        message = "Eligibility status must be ELIGIBLE, NOT_ELIGIBLE or BLOCKED"
    )
    private String mandatoryInternshipEligibilityStatus;
}
