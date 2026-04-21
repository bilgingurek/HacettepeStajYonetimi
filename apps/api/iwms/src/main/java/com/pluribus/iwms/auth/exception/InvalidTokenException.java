package com.pluribus.iwms.auth.exception;

public class InvalidTokenException extends RuntimeException {

    public InvalidTokenException() {
        super("Token is invalid or has expired");
    }

    public InvalidTokenException(String message) {
        super(message);
    }
}
