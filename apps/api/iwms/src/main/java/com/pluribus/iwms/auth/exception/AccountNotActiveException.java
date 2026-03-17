package com.pluribus.iwms.auth.exception;

public class AccountNotActiveException extends RuntimeException {

    public AccountNotActiveException() {
        super("Account is not active. Please set your password first");
    }
}
