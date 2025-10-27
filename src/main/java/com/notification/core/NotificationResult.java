package com.notification.core;

/**
 * Represents the result of a notification send operation.
 * Contains success status, message, and optional exception details.
 */
public class NotificationResult {
    private final boolean success;
    private final String message;
    private final Exception exception;
    private final long timestamp;

    private NotificationResult(Builder builder) {
        this.success = builder.success;
        this.message = builder.message;
        this.exception = builder.exception;
        this.timestamp = System.currentTimeMillis();
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public Exception getException() {
        return exception;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public static NotificationResult success(String message) {
        return new Builder()
                .success(true)
                .message(message)
                .build();
    }

    public static NotificationResult failure(String message) {
        return new Builder()
                .success(false)
                .message(message)
                .build();
    }

    public static NotificationResult failure(String message, Exception exception) {
        return new Builder()
                .success(false)
                .message(message)
                .exception(exception)
                .build();
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private boolean success;
        private String message;
        private Exception exception;

        public Builder success(boolean success) {
            this.success = success;
            return this;
        }

        public Builder message(String message) {
            this.message = message;
            return this;
        }

        public Builder exception(Exception exception) {
            this.exception = exception;
            return this;
        }

        public NotificationResult build() {
            return new NotificationResult(this);
        }
    }

    @Override
    public String toString() {
        return "NotificationResult{" +
                "success=" + success +
                ", message='" + message + '\'' +
                ", exception=" + (exception != null ? exception.getClass().getSimpleName() : "none") +
                ", timestamp=" + timestamp +
                '}';
    }
}

