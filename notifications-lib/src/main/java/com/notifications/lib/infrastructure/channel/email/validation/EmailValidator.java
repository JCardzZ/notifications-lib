package com.notifications.lib.infrastructure.channel.email.validation;

import com.notifications.lib.domain.exceptions.NotificationValidationException;
import com.notifications.lib.domain.model.EmailNotification;

import java.util.regex.Pattern;

public class EmailValidator {

    private static final Pattern EMAIL_REGEX =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");

    public void validate(EmailNotification notification) {

        if (notification == null) {
            throw new NotificationValidationException(
                    "EmailNotification must not be null"
            );
        }

        if (isInvalidEmail(notification.recipient())) {
            throw new NotificationValidationException(
                    "Invalid email recipient"
            );
        }

        if (isBlank(notification.subject())) {
            throw new NotificationValidationException(
                    "Email subject must not be blank"
            );
        }

        if (isBlank(notification.message())) {
            throw new NotificationValidationException(
                    "Email message must not be blank"
            );
        }
    }

    private boolean isInvalidEmail(String email) {
        return isBlank(email) || !EMAIL_REGEX.matcher(email).matches();
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
