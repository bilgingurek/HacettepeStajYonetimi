package com.pluribus.iwms.coordinator.validation;

public enum StudentImportErrorMessage {

    REQUIRED_FIELD("'%s' is required and must not be blank"),
    INVALID_EMAIL_FORMAT("Invalid email format"),
    CLASS_YEAR_OUT_OF_RANGE("class_year must be between %d and %d"),
    CLASS_YEAR_NOT_WHOLE_NUMBER("class_year must be a whole number"),
    INVALID_ELIGIBILITY_STATUS("Must be one of: ELIGIBLE, NOT_ELIGIBLE, BLOCKED"),
    DUPLICATE_STUDENT_NUMBER("Duplicate student_number in file (first occurrence at row %d)"),
    DUPLICATE_EMAIL("Duplicate email in file (first occurrence at row %d)");

    private final String template;

    StudentImportErrorMessage(String template) {
        this.template = template;
    }

    public String format(Object... args) {
        return String.format(template, args);
    }

    public String getTemplate() {
        return template;
    }
}