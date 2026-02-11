package com.notifications.lib.infrastructure.channel.email;

import com.notifications.lib.domain.model.EmailNotification;
import com.notifications.lib.domain.result.NotificationResult;
import com.notifications.lib.infrastructure.channel.email.provider.EmailProvider;
import com.notifications.lib.infrastructure.channel.email.validation.EmailValidator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EmailChannelTest {

    @Test
    void shouldSendEmailSuccessfullyWhenNotificationIsValid() {
        EmailProvider provider = notification -> {
        };

        EmailChannel channel =
                new EmailChannel(provider, new EmailValidator());

        EmailNotification notification =
                new EmailNotification(
                        "user@outlook.com",
                        "subject",
                        "message body"
                );

        NotificationResult result = channel.send(notification);

        assertTrue(
                result.isSuccess(),
                "Expected email to be sent successfully"
        );
    }

    @Test
    void shouldFailWithValidationErrorWhenEmailIsInvalid() {
        EmailProvider provider = notification -> {
        };

        EmailChannel channel =
                new EmailChannel(provider, new EmailValidator());

        EmailNotification notification =
                new EmailNotification(
                        "invalid-email",
                        "",
                        ""
                );

        NotificationResult result = channel.send(notification);

        assertAll(
                () -> assertFalse(result.isSuccess(), "Expected validation failure"),
                () -> assertEquals(
                        "VALIDATION",
                        result.errorSource(),
                        "Expected VALIDATION error source"
                )
        );
    }

    @Test
    void shouldFailWithProviderErrorWhenEmailProviderThrowsException() {
        EmailProvider provider = notification -> {
            throw new RuntimeException("Provider down");
        };

        EmailChannel channel =
                new EmailChannel(provider, new EmailValidator());

        EmailNotification notification =
                new EmailNotification(
                        "user@gmail.com",
                        "subject",
                        "message body"
                );

        NotificationResult result = channel.send(notification);

        assertAll(
                () -> assertFalse(result.isSuccess(), "Expected provider failure"),
                () -> assertEquals(
                        "EMAIL_PROVIDER",
                        result.errorSource(),
                        "Expected EMAIL_PROVIDER error source"
                )
        );
    }
}
