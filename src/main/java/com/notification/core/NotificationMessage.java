package com.notification.core;

import java.util.HashMap;
import java.util.Map;

/**
 * Represents a notification message with common fields across all channels.
 * This class is immutable and uses a Builder pattern for flexible construction.
 */
public class NotificationMessage {
    private final String to;
    private final String subject;
    private final String body;
    private final Map<String, Object> metadata;

    private NotificationMessage(Builder builder) {
        this.to = builder.to;
        this.subject = builder.subject;
        this.body = builder.body;
        this.metadata = new HashMap<>(builder.metadata);
    }

    public String getTo() {
        return to;
    }

    public String getSubject() {
        return subject;
    }

    public String getBody() {
        return body;
    }

    public Map<String, Object> getMetadata() {
        return new HashMap<>(metadata);
    }

    public Object getMetadata(String key) {
        return metadata.get(key);
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String to;
        private String subject;
        private String body;
        private Map<String, Object> metadata = new HashMap<>();

        public Builder to(String to) {
            this.to = to;
            return this;
        }

        public Builder subject(String subject) {
            this.subject = subject;
            return this;
        }

        public Builder body(String body) {
            this.body = body;
            return this;
        }

        public Builder metadata(Map<String, Object> metadata) {
            this.metadata = new HashMap<>(metadata);
            return this;
        }

        public Builder addMetadata(String key, Object value) {
            this.metadata.put(key, value);
            return this;
        }

        public NotificationMessage build() {
            return new NotificationMessage(this);
        }
    }

    @Override
    public String toString() {
        return "NotificationMessage{" +
                "to='" + to + '\'' +
                ", subject='" + subject + '\'' +
                ", body='" + body + '\'' +
                ", metadata=" + metadata +
                '}';
    }
}

