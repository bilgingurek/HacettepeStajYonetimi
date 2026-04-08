package com.pluribus.iwms.internship.exception;

public class AnnouncementNotFoundException extends RuntimeException {

    public AnnouncementNotFoundException(Long id) {
        super("Internship announcement not found with id: " + id);
    }
}
