package com.pluribus.iwms.coordinator.exception;

import lombok.Getter;

/**
 * Thrown when a student creation request conflicts with an existing
 * email address or student number.
 */
@Getter
public class DuplicateStudentException extends RuntimeException {

    private final String field;

    public DuplicateStudentException(String field, String message) {
        super(message);
        this.field = field;
    }
}
