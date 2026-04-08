package com.pluribus.iwms.coordinator.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class StudentImportRow {

    private int rowNumber;
    private String studentNumber;
    private String firstName;
    private String lastName;
    private String email;
    private String department;
    private String classYear;
    private String programType;
    private String mandatoryInternshipEligibilityStatus;
}
