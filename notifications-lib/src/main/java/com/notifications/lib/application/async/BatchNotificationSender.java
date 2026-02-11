package com.notifications.lib.application.async;

import com.notifications.lib.domain.model.Notification;
import com.notifications.lib.domain.result.NotificationResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

public class BatchNotificationSender {

    private static final Logger log =
            LoggerFactory.getLogger(BatchNotificationSender.class);

    private final AsyncNotificationSender asyncSender;

    public BatchNotificationSender(AsyncNotificationSender asyncSender) {
        this.asyncSender = Objects.requireNonNull(
                asyncSender, "AsyncNotificationSender must not be null"
        );
    }

    public <T extends Notification> CompletableFuture<List<NotificationResult>> sendBatchAsync(
            List<T> notifications) {

        if (notifications == null || notifications.isEmpty()) {
            log.debug("[BATCH] Empty batch request received");
            return CompletableFuture.completedFuture(List.of());
        }

        int batchSize = notifications.size();
        log.info("[BATCH] Batch execution started | size={}", batchSize);

        List<CompletableFuture<NotificationResult>> futures =
                notifications.stream()
                        .map(asyncSender::sendAsync)
                        .toList();

        return CompletableFuture
                .allOf(futures.toArray(new CompletableFuture[0]))
                .thenApply(v -> collectResults(futures, batchSize));
    }

    private List<NotificationResult> collectResults(
            List<CompletableFuture<NotificationResult>> futures,
            int batchSize) {

        List<NotificationResult> results =
                futures.stream()
                        .map(CompletableFuture::join)
                        .toList();

        long failures = results.stream()
                .filter(result -> !result.isSuccess())
                .count();

        if (failures > 0) {
            log.warn(
                    "[BATCH] Batch completed with failures | total={} | failed={}",
                    batchSize,
                    failures
            );
        } else {
            log.info(
                    "[BATCH] Batch completed successfully | total={}",
                    batchSize
            );
        }

        return results;
    }
}
