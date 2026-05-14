package com.pluribus.iwms.survey.exception;

public class SurveyNotFoundException extends RuntimeException {
    public SurveyNotFoundException(Long id) {
        super("Survey not found: " + id);
    }
    public SurveyNotFoundException(String message) {
        super(message);
    }
}
