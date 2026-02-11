package com.notifications.lib.infrastructure.channel.push.validation;

import com.notifications.lib.domain.exceptions.NotificationValidationException;
import com.notifications.lib.domain.model.PushNotification;

public class PushTokenValidator {

    private static final int MIN_TOKEN_LENGTH = 10;

    public void validate(PushNotification notification) {

        if (notification == null) {
            throw new NotificationValidationException(
                    "PushNotification must not be null"
            );
        }

        if (isInvalidToken(notification.recipient())) {
            throw new NotificationValidationException(
                    "Invalid push recipient token"
            );
        }

        if (isBlank(notification.message())) {
            throw new NotificationValidationException(
                    "Push message must not be blank"
            );
        }
    }

    private boolean isInvalidToken(String token) {
        return isBlank(token) || token.trim().length() < MIN_TOKEN_LENGTH;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
