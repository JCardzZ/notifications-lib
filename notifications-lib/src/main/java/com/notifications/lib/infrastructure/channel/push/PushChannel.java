package com.notifications.lib.infrastructure.channel.push;

import com.notifications.lib.application.port.NotificationChannel;
import com.notifications.lib.domain.exceptions.NotificationValidationException;
import com.notifications.lib.domain.model.PushNotification;
import com.notifications.lib.domain.result.NotificationResult;
import com.notifications.lib.infrastructure.channel.push.provider.PushProvider;
import com.notifications.lib.infrastructure.channel.push.validation.PushTokenValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Objects;

public class PushChannel implements NotificationChannel<PushNotification> {

    private static final Logger log =
            LoggerFactory.getLogger(PushChannel.class);

    private static final String ERROR_VALIDATION     = "PUSH_VALIDATION";
    private static final String ERROR_PUSH_PROVIDER = "PUSH_PROVIDER";

    private final PushProvider provider;
    private final PushTokenValidator validator;

    public PushChannel(PushProvider provider, PushTokenValidator validator) {
        this.provider = Objects.requireNonNull(
                provider, "PushProvider must not be null"
        );
        this.validator = Objects.requireNonNull(
                validator, "PushTokenValidator must not be null"
        );
    }

    @Override
    public NotificationResult send(PushNotification notification) {

        try {
            validator.validate(notification);

            log.debug(
                    "[PUSH] Sending push | recipient={}",
                    notification.recipient()
            );

            provider.send(notification);

            log.trace(
                    "[PUSH] Push sent successfully | recipient={}",
                    notification.recipient()
            );

            return NotificationResult.success();

        } catch (NotificationValidationException ex) {
            log.warn(
                    "[PUSH][VALIDATION] Validation failed | recipient={} | reason={}",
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
                    "[PUSH][PROVIDER] Provider failure | recipient={}",
                    safeRecipient(notification),
                    ex
            );

            return NotificationResult.failure(
                    ERROR_PUSH_PROVIDER,
                    "Failed sending push notification",
                    ex
            );
        }
    }

    private String safeRecipient(PushNotification notification) {
        return notification == null ? null : notification.recipient();
    }
}
