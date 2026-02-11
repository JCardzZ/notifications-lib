package com.notifications.lib.infrastructure.channel.sms.provider;

import com.notifications.lib.domain.model.SmsNotification;

public interface SmsProvider {
    void send(SmsNotification notification);
}
