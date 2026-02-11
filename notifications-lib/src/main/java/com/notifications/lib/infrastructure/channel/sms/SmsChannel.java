package com.notifications.lib.infrastructure.channel.sms;

import com.notifications.lib.application.port.NotificationChannel;
import com.notifications.lib.domain.exceptions.NotificationValidationException;
import com.notifications.lib.domain.model.SmsNotification;
import com.notifications.lib.domain.result.NotificationResult;
import com.notifications.lib.infrastructure.channel.sms.provider.SmsProvider;
import com.notifications.lib.infrastructure.channel.sms.validation.PhoneValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Objects;

public class SmsChannel implements NotificationChannel<SmsNotification> {

    private static final Logger log =
            LoggerFactory.getLogger(SmsChannel.class);

    private static final String ERROR_VALIDATION  = "SMS_VALIDATION";
    private static final String ERROR_SMS_PROVIDER = "SMS_PROVIDER";

    private final SmsProvider provider;
    private final PhoneValidator validator;

    public SmsChannel(SmsProvider provider, PhoneValidator validator) {
        this.provider = Objects.requireNonNull(
                provider, "SmsProvider must not be null"
        );
        this.validator = Objects.requireNonNull(
                validator, "PhoneValidator must not be null"
        );
    }

    @Override
    public NotificationResult send(SmsNotification notification) {

        try {
            validator.validate(notification);

            log.debug(
                    "[SMS] Sending SMS | recipient={}",
                    notification.recipient()
            );

            provider.send(notification);

            log.trace(
                    "[SMS] SMS sent successfully | recipient={}",
                    notification.recipient()
            );

            return NotificationResult.success();

        } catch (NotificationValidationException ex) {
            log.warn(
                    "[SMS][VALIDATION] Validation failed | recipient={} | reason={}",
                    safeRecipient(notification),
                    ex.getMessage()
            );

            return NotificationResult.failure(
                    ERROR_VALIDATION,
                    ex.getMessage(),
                    ex
            );

        } catch (Exception ex) {
            log.error(
                    "[SMS][PROVIDER] Provider failure | recipient={}",
                    safeRecipient(notification),
                    ex
            );

            return NotificationResult.failure(
                    ERROR_SMS_PROVIDER,
                    "Failed sending sms notification",
                    ex
            );
        }
    }

    private String safeRecipient(SmsNotification notification) {
        return notification == null ? null : notification.recipient();
    }
}
