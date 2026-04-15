package com.pluribus.iwms.notification.exception;

public class NotificationNotFoundException extends RuntimeException {

    public NotificationNotFoundException(Long notificationId) {
        super("Notification not found: " + notificationId);
    }

    public NotificationNotFoundException(String reference) {
        super("Notification not found: " + reference);
    }
}
