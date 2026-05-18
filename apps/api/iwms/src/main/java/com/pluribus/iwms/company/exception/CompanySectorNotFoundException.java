package com.pluribus.iwms.company.exception;

public class CompanySectorNotFoundException extends RuntimeException {
    public CompanySectorNotFoundException(Long id) {
        super("companySectorNotFound:" + id);
    }
}
