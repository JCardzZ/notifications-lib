package com.notifications.lib.infrastructure.channel.sms.validation;

import com.notifications.lib.domain.exceptions.NotificationValidationException;
import com.notifications.lib.domain.model.SmsNotification;

import java.util.regex.Pattern;

public class PhoneValidator {

    private static final Pattern PHONE_REGEX =
            Pattern.compile("^\\+[1-9]\\d{7,14}$");

    public void validate(SmsNotification notification) {

        if (notification == null) {
            throw new NotificationValidationException(
                    "SmsNotification must not be null"
            );
        }

        if (isInvalidPhone(notification.recipient())) {
            throw new NotificationValidationException(
                    "Invalid phone, expected format: +79897654"
            );
        }

        if (isBlank(notification.message())) {
            throw new NotificationValidationException(
                    "SMS message must not be blank"
            );
        }
    }

    private boolean isInvalidPhone(String phone) {
        return isBlank(phone) || !PHONE_REGEX.matcher(phone).matches();
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
