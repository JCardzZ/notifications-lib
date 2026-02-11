package com.notifications.lib.infrastructure.channel.email.provider;

import com.notifications.lib.domain.model.EmailNotification;

public interface EmailProvider {
    void send(EmailNotification notification);
}
