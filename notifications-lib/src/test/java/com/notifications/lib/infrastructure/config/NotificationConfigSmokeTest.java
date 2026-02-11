package com.notifications.lib.infrastructure.config;

import com.notifications.lib.application.sender.NotificationSender;
import com.notifications.lib.infrastructure.channel.email.provider.MailgunEmailProvider;
import com.notifications.lib.infrastructure.channel.push.provider.FcmPushProvider;
import com.notifications.lib.infrastructure.channel.sms.provider.TwilioSmsProvider;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NotificationConfigSmokeTest {

    @Test
    void shouldBuildNotificationSenderWhenAllChannelsAreConfigured() {
        NotificationSender sender = NotificationConfig.builder()
                .withEmail(new MailgunEmailProvider("valueApiKey"))
                .withSms(new TwilioSmsProvider("valueAccountSid", "Bearer token"))
                .withPush(new FcmPushProvider("valuePushServerKey"))
                .buildSender();

        assertNotNull(sender);
    }
}
