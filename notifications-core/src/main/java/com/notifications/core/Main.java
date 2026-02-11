package com.notifications.core;

import com.notifications.lib.application.async.AsyncNotificationSender;
import com.notifications.lib.application.async.BatchNotificationSender;
import com.notifications.lib.application.sender.NotificationSender;
import com.notifications.lib.domain.model.EmailNotification;
import com.notifications.lib.domain.model.PushNotification;
import com.notifications.lib.domain.model.SmsNotification;
import com.notifications.lib.domain.result.NotificationResult;
import com.notifications.lib.infrastructure.channel.email.provider.MailgunEmailProvider;
import com.notifications.lib.infrastructure.channel.push.provider.FcmPushProvider;
import com.notifications.lib.infrastructure.channel.sms.provider.TwilioSmsProvider;
import com.notifications.lib.infrastructure.config.NotificationConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class Main {

    private static final Logger log = LoggerFactory.getLogger(Main.class);


    private static final String CONTACT_EMAIL = "notifications@gmail.com";
    private static final String CONTACT_PHONE = "+79304567";
    private static final String DEVICE_TOKEN  = "validDeviceToken12345";


    private static final String MODE_SYNC   = "sync";
    private static final String MODE_ASYNC  = "async";
    private static final String MODE_BATCH  = "batch";
    private static final String MODE_FAILED = "failed";
    private static final String MODE_ALL    = "runAll";

    private static final int DEFAULT_POOL_SIZE = 2;

    private Main() {
        // utility class
    }

    public static void main(String[] args) {
        String mode = resolveMode(args);

        log.info("══════════════════════════════════════════════");
        log.info(" Notifications Demo starting | mode='{}'", mode);
        log.info("══════════════════════════════════════════════");

        NotificationSender sender = buildSender();

        switch (mode) {
            case MODE_SYNC   -> runSync(sender);
            case MODE_ASYNC  -> runAsync(sender);
            case MODE_BATCH  -> runBatch(sender);
            case MODE_FAILED -> runAsyncValidator(sender);
            default          -> runAll(sender);
        }

        log.info("══════════════════════════════════════════════");
        log.info(" Notifications Demo finished successfully");
        log.info("══════════════════════════════════════════════");
    }

    private static String resolveMode(String[] args) {
        return (args != null && args.length > 0) ? args[0] : MODE_ALL;
    }

    private static NotificationSender buildSender() {
        log.info("[BOOT] Initializing NotificationSender configuration");

        return NotificationConfig.builder()
                .withEmail(new MailgunEmailProvider("MAILGUN_API_KEY"))
                .withSms(new TwilioSmsProvider("TWILIO_SID", "TWILIO_TOKEN"))
                .withPush(new FcmPushProvider("FCM_SERVER_KEY"))
                .buildSender();
    }


    private static void runSync(NotificationSender sender) {
        log.info("[SYNC] Starting synchronous notifications flow");

        sender.send(new EmailNotification(
                CONTACT_EMAIL,
                "Welcome",
                "Hello from Notifications Lib"
        ));

        log.debug("[SYNC] Email sent to {}", CONTACT_EMAIL);

        sender.send(new SmsNotification(
                CONTACT_PHONE,
                "Your verification code is 1234"
        ));

        log.debug("[SYNC] SMS sent to {}", CONTACT_PHONE);

        sender.send(new PushNotification(
                DEVICE_TOKEN,
                "Hi!",
                "You have a new message",
                Map.of("key", "value")
        ));

        log.debug("[SYNC] Push notification sent to deviceToken={}", DEVICE_TOKEN);
        log.info("[SYNC] Flow completed");
    }


    private static void runAsync(NotificationSender sender) {
        log.info("[ASYNC] Starting async notifications flow");

        ExecutorService executor = Executors.newFixedThreadPool(DEFAULT_POOL_SIZE);

        try {
            AsyncNotificationSender asyncSender =
                    new AsyncNotificationSender(sender, executor);

            CompletableFuture<NotificationResult> sms =
                    asyncSender.sendAsync(new SmsNotification(
                            CONTACT_PHONE,
                            "Async SMS message"
                    ));

            CompletableFuture<NotificationResult> email =
                    asyncSender.sendAsync(new EmailNotification(
                            CONTACT_EMAIL,
                            "Welcome",
                            "Hello from Notifications Lib"
                    ));

            CompletableFuture<NotificationResult> push =
                    asyncSender.sendAsync(new PushNotification(
                            DEVICE_TOKEN,
                            "Hi!",
                            "You have a new message",
                            Map.of("key", "value")
                    ));

            CompletableFuture.allOf(sms, email, push).join();

            log.info("[ASYNC] All async notifications completed");

        } finally {
            shutdownExecutor(executor);
        }
    }


    private static void runAsyncValidator(NotificationSender sender) {
        log.warn("[ASYNC-VALIDATION] Starting async flow with invalid data");

        ExecutorService executor = Executors.newFixedThreadPool(DEFAULT_POOL_SIZE);

        try {
            AsyncNotificationSender asyncSender =
                    new AsyncNotificationSender(sender, executor);

            CompletableFuture<NotificationResult> sms =
                    asyncSender.sendAsync(new SmsNotification(
                            "invalid-phone",
                            "Async SMS message"
                    ));

            CompletableFuture<NotificationResult> email =
                    asyncSender.sendAsync(new EmailNotification(
                            "invalid-email",
                            "Welcome",
                            "Hello from Notifications Lib"
                    ));

            CompletableFuture<NotificationResult> push =
                    asyncSender.sendAsync(new PushNotification(
                            "",
                            "Hi!",
                            "You have a new message",
                            Map.of("key", "value")
                    ));

            CompletableFuture.allOf(sms, email, push).join();

            log.warn("[ASYNC-VALIDATION] Validation errors flow completed");

        } finally {
            shutdownExecutor(executor);
        }
    }


    private static void runBatch(NotificationSender sender) {
        log.info("[BATCH] Starting batch notifications flow");

        ExecutorService executor = Executors.newFixedThreadPool(DEFAULT_POOL_SIZE);

        try {
            AsyncNotificationSender asyncSender =
                    new AsyncNotificationSender(sender, executor);

            BatchNotificationSender batchSender =
                    new BatchNotificationSender(asyncSender);

            batchSender.sendBatchAsync(List.of(
                    new SmsNotification(CONTACT_PHONE, "Batch message 1"),
                    new SmsNotification(CONTACT_PHONE, "Batch message 2"),
                    new SmsNotification("invalid", ""),
                    new PushNotification(
                            DEVICE_TOKEN,
                            "Hi!",
                            "You have a new message",
                            Map.of("key", "value")
                    )
            )).join();

            log.info("[BATCH] Batch execution finished");

        } finally {
            shutdownExecutor(executor);
        }
    }


    private static void runAll(NotificationSender sender) {
        log.info("[ALL] Executing all notification flows");
        runSync(sender);
        runAsync(sender);
        runBatch(sender);
    }


    private static void shutdownExecutor(ExecutorService executor) {
        log.debug("[EXECUTOR] Shutting down executor service");
        executor.shutdown();
    }
}
