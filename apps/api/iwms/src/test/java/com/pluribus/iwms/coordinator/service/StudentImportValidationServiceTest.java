package com.pluribus.iwms.coordinator.service;

import com.pluribus.iwms.coordinator.dto.StudentImportErrorItem;
import com.pluribus.iwms.coordinator.dto.StudentImportRow;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class StudentImportValidationServiceTest {

    private StudentImportValidationService service;

    @BeforeEach
    void setUp() {
        service = new StudentImportValidationService();
    }

    // -----------------------------------------------------------------------
    // Helpers
    // -----------------------------------------------------------------------

    private StudentImportRow.StudentImportRowBuilder validRowBuilder(int rowNumber) {
        return StudentImportRow.builder()
                .rowNumber(rowNumber)
                .studentNumber("STU001")
                .firstName("Ali")
                .lastName("Demir")
                .email("ali.demir@cs.edu")
                .department("Computer Science")
                .classYear("3")
                .programType("BACHELOR")
                .mandatoryInternshipEligibilityStatus("ELIGIBLE");
    }

    private boolean hasErrorOnField(List<StudentImportErrorItem> errors, String field) {
        return errors.stream().anyMatch(e -> e.getField().equals(field));
    }

    // -----------------------------------------------------------------------
    // Valid row
    // -----------------------------------------------------------------------

    @Test
    void valid_row_produces_no_errors() {
        List<StudentImportErrorItem> errors = service.validate(List.of(validRowBuilder(2).build()));
        assertThat(errors).isEmpty();
    }

    // -----------------------------------------------------------------------
    // Required field checks
    // -----------------------------------------------------------------------

    @Test
    void blank_student_number_fails_validation() {
        StudentImportRow row = validRowBuilder(2).studentNumber("").build();
        List<StudentImportErrorItem> errors = service.validate(List.of(row));
        assertThat(hasErrorOnField(errors, "student_number")).isTrue();
    }

    @Test
    void blank_email_fails_validation() {
        StudentImportRow row = validRowBuilder(2).email("").build();
        List<StudentImportErrorItem> errors = service.validate(List.of(row));
        assertThat(hasErrorOnField(errors, "email")).isTrue();
    }

    @Test
    void blank_class_year_fails_validation() {
        StudentImportRow row = validRowBuilder(2).classYear("").build();
        List<StudentImportErrorItem> errors = service.validate(List.of(row));
        assertThat(hasErrorOnField(errors, "class_year")).isTrue();
    }

    // -----------------------------------------------------------------------
    // Email format
    // -----------------------------------------------------------------------

    @Test
    void invalid_email_format_fails_validation() {
        StudentImportRow row = validRowBuilder(2).email("not-an-email").build();
        List<StudentImportErrorItem> errors = service.validate(List.of(row));
        assertThat(hasErrorOnField(errors, "email")).isTrue();
    }

    @Test
    void valid_email_format_passes() {
        StudentImportRow row = validRowBuilder(2).email("test.user+tag@subdomain.example.com").build();
        List<StudentImportErrorItem> errors = service.validate(List.of(row));
        assertThat(hasErrorOnField(errors, "email")).isFalse();
    }

    // -----------------------------------------------------------------------
    // class_year
    // -----------------------------------------------------------------------

    @Test
    void non_numeric_class_year_fails_validation() {
        StudentImportRow row = validRowBuilder(2).classYear("abc").build();
        List<StudentImportErrorItem> errors = service.validate(List.of(row));
        assertThat(hasErrorOnField(errors, "class_year")).isTrue();
    }

    @Test
    void class_year_zero_fails_validation() {
        StudentImportRow row = validRowBuilder(2).classYear("0").build();
        List<StudentImportErrorItem> errors = service.validate(List.of(row));
        assertThat(hasErrorOnField(errors, "class_year")).isTrue();
    }

    @Test
    void class_year_eleven_fails_validation() {
        StudentImportRow row = validRowBuilder(2).classYear("11").build();
        List<StudentImportErrorItem> errors = service.validate(List.of(row));
        assertThat(hasErrorOnField(errors, "class_year")).isTrue();
    }

    @Test
    void class_year_ten_passes_validation() {
        StudentImportRow row = validRowBuilder(2).classYear("10").build();
        List<StudentImportErrorItem> errors = service.validate(List.of(row));
        assertThat(hasErrorOnField(errors, "class_year")).isFalse();
    }

    // -----------------------------------------------------------------------
    // Eligibility status
    // -----------------------------------------------------------------------

    @Test
    void invalid_eligibility_status_fails_validation() {
        StudentImportRow row = validRowBuilder(2)
                .mandatoryInternshipEligibilityStatus("MAYBE").build();
        List<StudentImportErrorItem> errors = service.validate(List.of(row));
        assertThat(hasErrorOnField(errors, "mandatory_internship_eligibility_status")).isTrue();
    }

    @Test
    void not_eligible_status_passes() {
        StudentImportRow row = validRowBuilder(2)
                .mandatoryInternshipEligibilityStatus("NOT_ELIGIBLE").build();
        List<StudentImportErrorItem> errors = service.validate(List.of(row));
        assertThat(hasErrorOnField(errors, "mandatory_internship_eligibility_status")).isFalse();
    }

    @Test
    void blocked_status_passes() {
        StudentImportRow row = validRowBuilder(2)
                .mandatoryInternshipEligibilityStatus("BLOCKED").build();
        List<StudentImportErrorItem> errors = service.validate(List.of(row));
        assertThat(hasErrorOnField(errors, "mandatory_internship_eligibility_status")).isFalse();
    }

    // -----------------------------------------------------------------------
    // File-level duplicates
    // -----------------------------------------------------------------------

    @Test
    void duplicate_student_number_in_file_fails_validation() {
        StudentImportRow row1 = validRowBuilder(2).studentNumber("STU001").email("a@cs.edu").build();
        StudentImportRow row2 = validRowBuilder(3).studentNumber("STU001").email("b@cs.edu").build();

        List<StudentImportErrorItem> errors = service.validate(List.of(row1, row2));
        assertThat(errors).anyMatch(e -> e.getField().equals("student_number") && e.getRowNumber() == 3);
    }

    @Test
    void duplicate_email_in_file_fails_validation() {
        StudentImportRow row1 = validRowBuilder(2).studentNumber("STU001").email("same@cs.edu").build();
        StudentImportRow row2 = validRowBuilder(3).studentNumber("STU002").email("same@cs.edu").build();

        List<StudentImportErrorItem> errors = service.validate(List.of(row1, row2));
        assertThat(errors).anyMatch(e -> e.getField().equals("email") && e.getRowNumber() == 3);
    }

    @Test
    void unique_rows_produce_no_duplicate_errors() {
        StudentImportRow row1 = validRowBuilder(2).studentNumber("STU001").email("a@cs.edu").build();
        StudentImportRow row2 = validRowBuilder(3).studentNumber("STU002").email("b@cs.edu").build();

        List<StudentImportErrorItem> errors = service.validate(List.of(row1, row2));
        assertThat(errors).isEmpty();
    }
}
