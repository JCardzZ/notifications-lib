package com.notifications.lib.application.config;

import com.notifications.lib.application.port.NotificationChannel;
import com.notifications.lib.domain.model.Notification;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class ChannelsRegistry {

    private final Map<Class<? extends Notification>, NotificationChannel<?>> channels = new HashMap<>();

    public <T extends Notification> void register(Class<T> type, NotificationChannel<T> channel) {
        channels.put(type, channel);
    }

    @SuppressWarnings("unchecked")
    public <T extends Notification> Optional<NotificationChannel<T>> resolve(Class<? extends Notification> runtimeType) {
        return Optional.ofNullable((NotificationChannel<T>) channels.get(runtimeType));
    }

    public Optional<NotificationChannel<? extends Notification>> resolveRaw(Class<? extends Notification> runtimeType) {
        return Optional.ofNullable(channels.get(runtimeType));
    }
}