package com.pluribus.iwms.coordinator.service;

import com.pluribus.iwms.coordinator.validation.StudentImportErrorMessage;
import com.pluribus.iwms.coordinator.dto.StudentImportErrorItem;
import com.pluribus.iwms.coordinator.dto.StudentImportRow;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Validates parsed rows. No DB access, no writes.
 * Returns all errors found — caller decides whether to proceed.
 */
@Service
public class StudentImportValidationService {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private static final Set<String> VALID_ELIGIBILITY_VALUES =
            Set.of("ELIGIBLE", "NOT_ELIGIBLE", "BLOCKED");

    private static final int CLASS_YEAR_MIN = 1;
    private static final int CLASS_YEAR_MAX = 10;

    public List<StudentImportErrorItem> validate(List<StudentImportRow> rows) {
        List<StudentImportErrorItem> errors = new ArrayList<>();

        errors.addAll(checkDuplicateStudentNumbers(rows));
        errors.addAll(checkDuplicateEmails(rows));

        for (StudentImportRow row : rows) {
            errors.addAll(validateRow(row));
        }

        return errors;
    }

    private List<StudentImportErrorItem> validateRow(StudentImportRow row) {
        List<StudentImportErrorItem> errors = new ArrayList<>();
        int rowNumber = row.getRowNumber();

        requireNonBlank(errors, rowNumber, "student_number", row.getStudentNumber());
        requireNonBlank(errors, rowNumber, "first_name", row.getFirstName());
        requireNonBlank(errors, rowNumber, "last_name", row.getLastName());
        requireNonBlank(errors, rowNumber, "email", row.getEmail());
        requireNonBlank(errors, rowNumber, "department", row.getDepartment());
        requireNonBlank(errors, rowNumber, "class_year", row.getClassYear());
        requireNonBlank(errors, rowNumber, "mandatory_internship_eligibility_status",
                row.getMandatoryInternshipEligibilityStatus());

        if (!isBlank(row.getEmail()) && !EMAIL_PATTERN.matcher(row.getEmail()).matches()) {
            errors.add(error(rowNumber, "email", StudentImportErrorMessage.INVALID_EMAIL_FORMAT));
        }

        if (!isBlank(row.getClassYear())) {
            try {
                int year = Integer.parseInt(row.getClassYear());
                if (year < CLASS_YEAR_MIN || year > CLASS_YEAR_MAX) {
                    errors.add(error(
                            rowNumber,
                            "class_year",
                            StudentImportErrorMessage.CLASS_YEAR_OUT_OF_RANGE,
                            CLASS_YEAR_MIN,
                            CLASS_YEAR_MAX
                    ));
                }
            } catch (NumberFormatException e) {
                errors.add(error(rowNumber, "class_year", StudentImportErrorMessage.CLASS_YEAR_NOT_WHOLE_NUMBER));
            }
        }

        String status = row.getMandatoryInternshipEligibilityStatus();
        if (!isBlank(status) && !VALID_ELIGIBILITY_VALUES.contains(status.toUpperCase())) {
            errors.add(error(rowNumber, "mandatory_internship_eligibility_status",
                    StudentImportErrorMessage.INVALID_ELIGIBILITY_STATUS));
        }

        return errors;
    }

    private List<StudentImportErrorItem> checkDuplicateStudentNumbers(List<StudentImportRow> rows) {
        List<StudentImportErrorItem> errors = new ArrayList<>();
        Map<String, Integer> seen = new LinkedHashMap<>();

        for (StudentImportRow row : rows) {
            String sn = row.getStudentNumber();
            if (isBlank(sn)) continue;

            if (seen.containsKey(sn)) {
                errors.add(error(
                        row.getRowNumber(),
                        "student_number",
                        StudentImportErrorMessage.DUPLICATE_STUDENT_NUMBER,
                        seen.get(sn)
                ));
            } else {
                seen.put(sn, row.getRowNumber());
            }
        }

        return errors;
    }

    private List<StudentImportErrorItem> checkDuplicateEmails(List<StudentImportRow> rows) {
        List<StudentImportErrorItem> errors = new ArrayList<>();
        Map<String, Integer> seen = new LinkedHashMap<>();

        for (StudentImportRow row : rows) {
            String email = row.getEmail();
            if (isBlank(email)) continue;

            String emailLower = email.toLowerCase();
            if (seen.containsKey(emailLower)) {
                errors.add(error(
                        row.getRowNumber(),
                        "email",
                        StudentImportErrorMessage.DUPLICATE_EMAIL,
                        seen.get(emailLower)
                ));
            } else {
                seen.put(emailLower, row.getRowNumber());
            }
        }

        return errors;
    }

    private void requireNonBlank(List<StudentImportErrorItem> errors, int rowNumber,
                                 String field, String value) {
        if (isBlank(value)) {
            errors.add(error(rowNumber, field, StudentImportErrorMessage.REQUIRED_FIELD, field));
        }
    }

    private StudentImportErrorItem error(int rowNumber, String field, StudentImportErrorMessage message, Object... args) {
        return new StudentImportErrorItem(rowNumber, field, message.format(args));
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}