package com.pluribus.iwms.coordinator.exception;

public class InternshipPeriodNotFoundException extends RuntimeException {

    public InternshipPeriodNotFoundException(Long id) {
        super("Internship period not found with id: " + id);
    }
}
