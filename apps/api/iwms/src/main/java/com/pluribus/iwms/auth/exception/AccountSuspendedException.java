package com.pluribus.iwms.auth.exception;

public class AccountSuspendedException extends RuntimeException {
    public AccountSuspendedException() {
        super("Your account has been suspended. Please contact the administrator.");
    }
}