package com.notifications.lib.infrastructure.config;

import com.notifications.lib.application.config.ChannelsRegistry;
import com.notifications.lib.application.sender.NotificationSender;
import com.notifications.lib.application.service.ConfiguredNotificationSender;
import com.notifications.lib.domain.model.EmailNotification;
import com.notifications.lib.domain.model.PushNotification;
import com.notifications.lib.domain.model.SmsNotification;
import com.notifications.lib.infrastructure.channel.email.EmailChannel;
import com.notifications.lib.infrastructure.channel.email.provider.EmailProvider;
import com.notifications.lib.infrastructure.channel.email.validation.EmailValidator;
import com.notifications.lib.infrastructure.channel.push.PushChannel;
import com.notifications.lib.infrastructure.channel.push.provider.PushProvider;
import com.notifications.lib.infrastructure.channel.push.validation.PushTokenValidator;
import com.notifications.lib.infrastructure.channel.sms.SmsChannel;
import com.notifications.lib.infrastructure.channel.sms.provider.SmsProvider;
import com.notifications.lib.infrastructure.channel.sms.validation.PhoneValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Objects;


public class NotificationConfig {

    private static final Logger log =
            LoggerFactory.getLogger(NotificationConfig.class);

    private final ChannelsRegistry registry = new ChannelsRegistry();

    private NotificationConfig() {
    }

    public static NotificationConfig builder() {
        log.debug("[CONFIG] Initializing NotificationConfig builder");
        return new NotificationConfig();
    }

    public NotificationConfig withEmail(EmailProvider provider) {
        Objects.requireNonNull(provider, "EmailProvider must not be null");

        EmailChannel channel =
                new EmailChannel(provider, new EmailValidator());

        registry.register(EmailNotification.class, channel);

        log.info("[CONFIG] Email channel registered");

        return this;
    }

    public NotificationConfig withSms(SmsProvider provider) {
        Objects.requireNonNull(provider, "SmsProvider must not be null");

        SmsChannel channel =
                new SmsChannel(provider, new PhoneValidator());

        registry.register(SmsNotification.class, channel);

        log.info("[CONFIG] SMS channel registered");

        return this;
    }

    public NotificationConfig withPush(PushProvider provider) {
        Objects.requireNonNull(provider, "PushProvider must not be null");

        PushChannel channel =
                new PushChannel(provider, new PushTokenValidator());

        registry.register(PushNotification.class, channel);

        log.info("[CONFIG] Push channel registered");

        return this;
    }

    public NotificationSender buildSender() {
        log.info("[CONFIG] Building NotificationSender");
        return new ConfiguredNotificationSender(registry);
    }
}
