package com.pluribus.iwms.internshipannouncement.exception;

public class AnnouncementNotFoundException extends RuntimeException {

    public AnnouncementNotFoundException(Long id) {
        super("Internship announcement not found with id: " + id);
    }
}
