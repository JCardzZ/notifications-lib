package com.notifications.lib.application.service;

import com.notifications.lib.application.config.ChannelsRegistry;
import com.notifications.lib.application.port.NotificationChannel;
import com.notifications.lib.application.sender.NotificationSender;
import com.notifications.lib.domain.exceptions.NotificationValidationException;
import com.notifications.lib.domain.model.Notification;
import com.notifications.lib.domain.result.NotificationResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Objects;

public class ConfiguredNotificationSender implements NotificationSender {

    private static final Logger log =
            LoggerFactory.getLogger(ConfiguredNotificationSender.class);

    private static final String ERROR_CORE_VALIDATION = "CORE_VALIDATION";
    private static final String ERROR_CONFIGURATION  = "CONFIGURATION";
    private static final String ERROR_SENDER          = "SENDER";

    private final ChannelsRegistry registry;

    public ConfiguredNotificationSender(ChannelsRegistry registry) {
        this.registry = Objects.requireNonNull(
                registry, "ChannelsRegistry must not be null"
        );
    }

    @Override
    public NotificationResult send(Notification notification) {

        if (notification == null) {
            log.warn("[SENDER] Notification is null");
            return NotificationResult.failure(
                    ERROR_CORE_VALIDATION,
                    "Notification must not be null",
                    null
            );
        }

        Class<? extends Notification> type = notification.getClass();

        try {
            log.debug(
                    "[SENDER] Dispatching notification | type={}",
                    type.getSimpleName()
            );

            NotificationChannel<Notification> channel = registry
                    .resolve(type)
                    .orElseThrow(() ->
                            new NotificationValidationException(
                                    "Channel not configured for notification type: "
                                            + type.getSimpleName()
                            )
                    );

            NotificationResult result = channel.send(notification);

            log.trace(
                    "[SENDER] Notification processed | type={} | success={}",
                    type.getSimpleName(),
                    result.isSuccess()
            );

            return result;

        } catch (NotificationValidationException ex) {
            log.warn(
                    "[SENDER][CONFIG] Configuration error | type={} | reason={}",
                    type.getSimpleName(),
                    ex.getMessage()
            );

            return NotificationResult.failure(
                    ERROR_CONFIGURATION,
                    ex.getMessage(),
                    ex
            );

        } catch (Exception ex) {
            log.error(
                    "[SENDER][ERROR] Unexpected error | type={}",
                    type.getSimpleName(),
                    ex
            );

            return NotificationResult.failure(
                    ERROR_SENDER,
                    "Unexpected error in sender layer",
                    ex
            );
        }
    }
}
