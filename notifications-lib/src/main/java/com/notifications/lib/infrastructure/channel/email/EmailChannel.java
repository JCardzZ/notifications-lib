package com.notifications.lib.infrastructure.channel.email;

import com.notifications.lib.application.port.NotificationChannel;
import com.notifications.lib.domain.exceptions.NotificationValidationException;
import com.notifications.lib.domain.model.EmailNotification;
import com.notifications.lib.domain.result.NotificationResult;
import com.notifications.lib.infrastructure.channel.email.provider.EmailProvider;
import com.notifications.lib.infrastructure.channel.email.validation.EmailValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Objects;

public class EmailChannel implements NotificationChannel<EmailNotification> {

    private static final Logger log =
            LoggerFactory.getLogger(EmailChannel.class);

    private static final String ERROR_VALIDATION     = "VALIDATION";
    private static final String ERROR_EMAIL_PROVIDER = "EMAIL_PROVIDER";

    private final EmailProvider provider;
    private final EmailValidator validator;

    public EmailChannel(EmailProvider provider, EmailValidator validator) {
        this.provider = Objects.requireNonNull(
                provider, "EmailProvider must not be null"
        );
        this.validator = Objects.requireNonNull(
                validator, "EmailValidator must not be null"
        );
    }

    @Override
    public NotificationResult send(EmailNotification notification) {

        try {
            validator.validate(notification);

            log.debug(
                    "[EMAIL] Sending email | recipient={}",
                    notification.recipient()
            );

            provider.send(notification);

            log.trace(
                    "[EMAIL] Email sent successfully | recipient={}",
                    notification.recipient()
            );

            return NotificationResult.success();

        } catch (NotificationValidationException ex) {
            log.warn(
                    "[EMAIL][VALIDATION] Validation failed | recipient={} | reason={}",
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
                    "[EMAIL][PROVIDER] Provider failure | recipient={}",
                    safeRecipient(notification),
                    ex
            );

            return NotificationResult.failure(
                    ERROR_EMAIL_PROVIDER,
                    "Unexpected email provider failure",
                    ex
            );
        }
    }

    private String safeRecipient(EmailNotification notification) {
        return notification == null ? null : notification.recipient();
    }
}
