package com.notifications.lib.infrastructure.channel.sms.provider;

import com.notifications.lib.domain.model.SmsNotification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Objects;

public class TwilioSmsProvider implements SmsProvider {

    private static final Logger log =
            LoggerFactory.getLogger(TwilioSmsProvider.class);

    private final String accountSid;
    private final String authToken;

    public TwilioSmsProvider(String accountSid, String authToken) {
        this.accountSid = Objects.requireNonNull(
                accountSid, "Twilio accountSid must not be null"
        );
        this.authToken = Objects.requireNonNull(
                authToken, "Twilio authToken must not be null"
        );
    }

    @Override
    public void send(SmsNotification notification) {
        Objects.requireNonNull(
                notification, "SmsNotification must not be null"
        );

        log.info(
                "[TWILIO] SMS sent | recipient={}",
                notification.recipient()
        );

        log.trace(
                "[TWILIO] SMS payload | message={}",
                notification.message()
        );
    }
}
