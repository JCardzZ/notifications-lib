package com.notifications.lib.domain.model;

public record EmailNotification(
        String recipient,
        String subject,
        String message
) implements Notification { }
