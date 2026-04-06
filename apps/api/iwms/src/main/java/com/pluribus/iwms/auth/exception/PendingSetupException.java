package com.pluribus.iwms.auth.exception;

public class PendingSetupException extends RuntimeException {

    public PendingSetupException() {
        super("accountPendingSetup");
    }
}
