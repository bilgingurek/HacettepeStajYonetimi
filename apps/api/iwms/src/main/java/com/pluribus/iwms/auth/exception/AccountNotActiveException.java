package com.pluribus.iwms.auth.exception;

public class AccountNotActiveException extends RuntimeException {

    public AccountNotActiveException() {
        super("Your account is not activated yet. Please use the login page to request an activation link.");
    }
}
