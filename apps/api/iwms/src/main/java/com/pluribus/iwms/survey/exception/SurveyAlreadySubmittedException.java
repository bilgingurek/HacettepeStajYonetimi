package com.pluribus.iwms.survey.exception;

public class SurveyAlreadySubmittedException extends RuntimeException {
    public SurveyAlreadySubmittedException() {
        super("Survey already submitted for this internship");
    }
}
