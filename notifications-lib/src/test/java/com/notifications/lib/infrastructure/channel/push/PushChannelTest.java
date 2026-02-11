package com.notifications.lib.infrastructure.channel.push;

import com.notifications.lib.domain.model.PushNotification;
import com.notifications.lib.domain.result.NotificationResult;
import com.notifications.lib.infrastructure.channel.push.provider.PushProvider;
import com.notifications.lib.infrastructure.channel.push.validation.PushTokenValidator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PushChannelTest {

    @Test
    void shouldSendPushSuccessfullyWhenNotificationIsValid() {
        PushProvider provider = notification -> {};
        PushChannel channel = new PushChannel(provider, new PushTokenValidator());

        NotificationResult result = channel.send(
                new PushNotification("validToken12345", "Hello", "content message", null)
        );

        assertTrue(result.isSuccess());
    }

    @Test
    void shouldFailWithValidationErrorWhenPushNotificationIsInvalid() {
        PushProvider provider = notification -> {};
        PushChannel channel = new PushChannel(provider, new PushTokenValidator());

        NotificationResult result = channel.send(
                new PushNotification("short", "Hello", "", null)
        );

        assertAll(
                () -> assertFalse(result.isSuccess()),
                () -> assertEquals("PUSH_VALIDATION", result.errorSource())
        );
    }
}
