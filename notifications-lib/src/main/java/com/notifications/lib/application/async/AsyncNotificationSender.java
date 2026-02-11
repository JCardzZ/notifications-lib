package com.notifications.lib.application.async;

import com.notifications.lib.application.sender.NotificationSender;
import com.notifications.lib.domain.model.Notification;
import com.notifications.lib.domain.result.NotificationResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

public class AsyncNotificationSender {

    private static final Logger log =
            LoggerFactory.getLogger(AsyncNotificationSender.class);

    private static final String ERROR_CODE_ASYNC = "ASYNC_SYSTEM";

    private final NotificationSender sender;
    private final Executor executor;

    public AsyncNotificationSender(NotificationSender sender, Executor executor) {
        this.sender = Objects.requireNonNull(
                sender, "NotificationSender must not be null"
        );
        this.executor = Objects.requireNonNull(
                executor, "Executor must not be null"
        );
    }

    public CompletableFuture<NotificationResult> sendAsync(Notification notification) {
        Objects.requireNonNull(notification, "Notification must not be null");

        log.debug(
                "[ASYNC] Notification submitted | type={}",
                notification.getClass().getSimpleName()
        );

        return CompletableFuture
                .supplyAsync(() -> execute(notification), executor)
                .exceptionally(ex -> handleFailure(notification, ex));
    }

    private NotificationResult execute(Notification notification) {
        log.trace(
                "[ASYNC] Executing notification | type={}",
                notification.getClass().getSimpleName()
        );

        return sender.send(notification);
    }

    private NotificationResult handleFailure(Notification notification, Throwable ex) {
        log.error(
                "[ASYNC][ERROR] Notification failed | type={} | cause={}",
                notification.getClass().getSimpleName(),
                ex.getMessage(),
                ex
        );

        return NotificationResult.failure(
                ERROR_CODE_ASYNC,
                "Error during async notification execution",
                ex
        );
    }
}
