package com.pluribus.iwms.coordinator.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Response body returned after a successful single-student creation.
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateStudentResponse {

    private Long userId;
    private String email;
    private String firstName;
    private String lastName;
    private String studentNumber;
    private String message;
}
