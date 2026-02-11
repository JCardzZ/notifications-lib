package com.notifications.lib.domain.result;

import java.time.LocalDateTime;

public final class NotificationResult {
    private final boolean success;
    private final String errorSource;
    private final String errorMessage;
    private final Throwable cause;
    private final LocalDateTime timestamp;

    private NotificationResult(boolean success, String errorSource, String errorMessage, Throwable cause) {
        this.success = success;
        this.errorSource = errorSource;
        this.errorMessage = errorMessage;
        this.cause = cause;
        this.timestamp = LocalDateTime.now();
    }


    public static NotificationResult success() {
        return new NotificationResult(true, null, "OK", null);
    }

    public static NotificationResult failure(String errorSource, String errorMessage, Throwable cause) {
        return new NotificationResult(false, errorSource, errorMessage, cause);
    }

    public boolean isSuccess() { return success; }
    public String errorSource() { return errorSource; }
    public String errorMessage() { return errorMessage; }
    public Throwable cause() { return cause; }
    public LocalDateTime timestamp() { return timestamp; }
}

