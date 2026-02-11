package com.notifications.lib.application.sender;

import com.notifications.lib.domain.result.NotificationResult;
import com.notifications.lib.domain.model.Notification;

public interface NotificationSender {

    NotificationResult send(Notification notification);
}
