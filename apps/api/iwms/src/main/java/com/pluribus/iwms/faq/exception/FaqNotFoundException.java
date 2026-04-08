package com.pluribus.iwms.faq.exception;

public class FaqNotFoundException extends RuntimeException {

    public FaqNotFoundException(Long faqId) {
        super("FAQ not found: " + faqId);
    }
}
