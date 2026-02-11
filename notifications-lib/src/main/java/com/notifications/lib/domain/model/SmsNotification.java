package com.notifications.lib.domain.model;

public record SmsNotification(
        String recipient,
        String message
) implements Notification { }
