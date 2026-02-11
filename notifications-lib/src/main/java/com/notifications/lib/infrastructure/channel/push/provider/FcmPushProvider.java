package com.notifications.lib.infrastructure.channel.push.provider;

import com.notifications.lib.domain.model.PushNotification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Objects;

public class FcmPushProvider implements PushProvider {

    private static final Logger log =
            LoggerFactory.getLogger(FcmPushProvider.class);

    private final String serverKey;

    public FcmPushProvider(String serverKey) {
        this.serverKey = Objects.requireNonNull(
                serverKey, "FCM serverKey must not be null"
        );
    }

    @Override
    public void send(PushNotification notification) {
        Objects.requireNonNull(
                notification, "PushNotification must not be null"
        );

        log.info(
                "[FCM] Push sent | recipient={} | title={} | data={}",
                notification.recipient(),
                notification.title(),
                notification.data()
        );

        log.trace(
                "[FCM] Push payload | message={}",
                notification.message()
        );
    }
}
