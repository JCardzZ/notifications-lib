package com.notifications.lib.domain.exceptions;

public class NotificationValidationException extends RuntimeException {
    public NotificationValidationException(String message) {
        super(message);
    }
}
