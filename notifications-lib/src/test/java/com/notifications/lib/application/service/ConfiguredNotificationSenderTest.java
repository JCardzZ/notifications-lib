package com.notifications.lib.application.service;

import com.notifications.lib.application.config.ChannelsRegistry;
import com.notifications.lib.application.port.NotificationChannel;
import com.notifications.lib.domain.model.EmailNotification;
import com.notifications.lib.domain.model.SmsNotification;
import com.notifications.lib.domain.result.NotificationResult;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ConfiguredNotificationSenderTest {

    @Test
    void shouldRouteEmailNotificationSuccessfullyWhenChannelIsConfigured() {
        ChannelsRegistry registry = new ChannelsRegistry();

        NotificationChannel<EmailNotification> emailChannel =
                notification -> NotificationResult.success();

        registry.register(EmailNotification.class, emailChannel);

        ConfiguredNotificationSender sender =
                new ConfiguredNotificationSender(registry);

        EmailNotification notification =
                new EmailNotification("user@gmail.com", "subject", "Body");

        NotificationResult result = sender.send(notification);

        assertTrue(
                result.isSuccess(),
                "Expected email notification to be routed successfully"
        );
    }

    @Test
    void shouldReturnConfigurationErrorWhenChannelIsNotRegistered() {
        ChannelsRegistry registry = new ChannelsRegistry();
        ConfiguredNotificationSender sender =
                new ConfiguredNotificationSender(registry);

        SmsNotification notification =
                new SmsNotification("+50378906534", "Hola");

        NotificationResult result = sender.send(notification);

        assertAll(
                () -> assertFalse(result.isSuccess(), "Expected notification to fail"),
                () -> assertEquals(
                        "CONFIGURATION",
                        result.errorSource(),
                        "Expected CONFIGURATION error source"
                )
        );
    }
}
