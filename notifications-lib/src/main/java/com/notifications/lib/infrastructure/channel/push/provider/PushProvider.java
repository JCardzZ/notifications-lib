package com.notifications.lib.infrastructure.channel.push.provider;

import com.notifications.lib.domain.model.PushNotification;

public interface PushProvider {
    void send(PushNotification notification);
}
