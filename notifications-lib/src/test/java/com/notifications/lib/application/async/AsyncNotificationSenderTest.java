package com.notifications.lib.application.async;

import com.notifications.lib.application.sender.NotificationSender;
import com.notifications.lib.domain.model.SmsNotification;
import com.notifications.lib.domain.result.NotificationResult;
import org.junit.jupiter.api.Test;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.assertTrue;

class AsyncNotificationSenderTest {

    @Test
    void shouldSendNotificationSuccessfullyAsync() {
        NotificationSender sender = notification -> NotificationResult.success();
        ExecutorService executor = Executors.newSingleThreadExecutor();

        try {
            AsyncNotificationSender asyncSender =
                    new AsyncNotificationSender(sender, executor);

            SmsNotification notification =
                    new SmsNotification("+79587634", "message");

            NotificationResult result =
                    asyncSender.sendAsync(notification).join();

            assertTrue(
                    result.isSuccess(),
                    "Expected async notification to be sent successfully"
            );

        } finally {
            executor.shutdown();
        }
    }
}
