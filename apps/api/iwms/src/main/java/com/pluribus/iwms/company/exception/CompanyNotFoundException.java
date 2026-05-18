package com.pluribus.iwms.company.exception;

public class CompanyNotFoundException extends RuntimeException {
    public CompanyNotFoundException(Long id) {
        super("companyNotFound:" + id);
    }
}
