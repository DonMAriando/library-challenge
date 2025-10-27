package com.notification.core;

import java.util.concurrent.CompletableFuture;

/**
 * Main interface for notification channels.
 * Defines contract for both synchronous and asynchronous notification sending.
 * 
 * Implementations: EmailChannel, SmsChannel, PushChannel, etc.
 */
public interface NotificationChannel {
    
    /**
     * Sends a notification synchronously.
     * 
     * @param message The notification message to send
     * @return Result of the send operation
     */
    NotificationResult send(NotificationMessage message);

    /**
     * Sends a notification asynchronously.
     * 
     * @param message The notification message to send
     * @return CompletableFuture with the result
     */
    CompletableFuture<NotificationResult> sendAsync(NotificationMessage message);

    /**
     * Validates if a message is valid for this channel.
     * 
     * @param message The message to validate
     * @return Validation result
     */
    NotificationResult validate(NotificationMessage message);

    /**
     * Returns the channel type name.
     * 
     * @return Channel name (e.g., "email", "sms", "push")
     */
    String getChannelType();
}

