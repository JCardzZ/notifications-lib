package com.notifications.lib.application.port;

import com.notifications.lib.domain.result.NotificationResult;
import com.notifications.lib.domain.model.Notification;

public interface NotificationChannel<T extends Notification> {
    NotificationResult send(T notification);
}
