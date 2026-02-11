package com.notifications.lib.application.async;

import com.notifications.lib.application.sender.NotificationSender;
import com.notifications.lib.domain.model.SmsNotification;
import com.notifications.lib.domain.result.NotificationResult;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.*;

class BatchNotificationSenderTest {

    @Test
    void shouldReturnMixedResultsWhenBatchContainsValidAndInvalidNotifications() {
        NotificationSender sender = notification -> {
            SmsNotification sms = (SmsNotification) notification;

            if ("invalid".equals(sms.recipient())) {
                return NotificationResult.failure(
                        "SMS_VALIDATION",
                        "Invalid phone",
                        null
                );
            }
            return NotificationResult.success();
        };

        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            AsyncNotificationSender asyncSender =
                    new AsyncNotificationSender(sender, executor);

            BatchNotificationSender batchSender =
                    new BatchNotificationSender(asyncSender);

            List<SmsNotification> notifications = List.of(
                    new SmsNotification("+50375678990", "OK"),
                    new SmsNotification("invalid", "")
            );

            List<NotificationResult> results =
                    batchSender.sendBatchAsync(notifications).join();

            assertAll(
                    () -> assertEquals(2, results.size(), "Batch size must match input size"),
                    () -> assertTrue(results.get(0).isSuccess(), "First notification should succeed"),
                    () -> assertFalse(results.get(1).isSuccess(), "Second notification should fail")
            );

        } finally {
            executor.shutdown();
        }
    }
}
