package com.notifications.lib.infrastructure.channel.sms;

import com.notifications.lib.domain.model.SmsNotification;
import com.notifications.lib.domain.result.NotificationResult;
import com.notifications.lib.infrastructure.channel.sms.provider.SmsProvider;
import com.notifications.lib.infrastructure.channel.sms.validation.PhoneValidator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SmsChannelTest {

    @Test
    void shouldSendSmsSuccessfullyWhenNotificationIsValid() {
        SmsProvider provider = notification -> {};
        SmsChannel channel = new SmsChannel(provider, new PhoneValidator());

        NotificationResult result = channel.send(
                new SmsNotification("+50379202076", "message try")
        );

        assertTrue(result.isSuccess());
    }

    @Test
    void shouldFailWithValidationErrorWhenSmsNotificationIsInvalid() {
        SmsProvider provider = notification -> {};
        SmsChannel channel = new SmsChannel(provider, new PhoneValidator());

        NotificationResult result = channel.send(
                new SmsNotification("text", "")
        );

        assertAll(
                () -> assertFalse(result.isSuccess()),
                () -> assertEquals("SMS_VALIDATION", result.errorSource())
        );
    }
}
