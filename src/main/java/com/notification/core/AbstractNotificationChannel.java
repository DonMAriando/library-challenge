package com.notification.core;

import com.notification.retry.RetryPolicy;

import java.util.concurrent.CompletableFuture;
import java.util.logging.Logger;

/**
 * Abstract base class for notification channels.
 * Provides common functionality like async sending, validation, and retry logic.
 * 
 * Following Template Method pattern for extensibility.
 */
public abstract class AbstractNotificationChannel implements NotificationChannel {
    
    protected final Logger logger = Logger.getLogger(getClass().getName());
    protected final NotificationProvider provider;
    protected final RetryPolicy retryPolicy;

    protected AbstractNotificationChannel(NotificationProvider provider, RetryPolicy retryPolicy) {
        this.provider = provider;
        this.retryPolicy = retryPolicy;
    }

    @Override
    public NotificationResult send(NotificationMessage message) {
        // Validate first
        NotificationResult validationResult = validate(message);
        if (!validationResult.isSuccess()) {
            logger.warning("Validation failed: " + validationResult.getMessage());
            return validationResult;
        }

        // Check provider readiness
        if (!provider.isReady()) {
            String errorMsg = "Provider " + provider.getProviderName() + " is not ready";
            logger.severe(errorMsg);
            return NotificationResult.failure(errorMsg);
        }

        // Send with retry policy
        return retryPolicy.execute(() -> {
            try {
                logger.info("Sending notification via " + getChannelType() + " to " + message.getTo());
                NotificationResult result = provider.send(message);
                
                if (result.isSuccess()) {
                    logger.info("Notification sent successfully via " + getChannelType());
                } else {
                    logger.warning("Notification failed: " + result.getMessage());
                }
                
                return result;
            } catch (Exception e) {
                logger.severe("Error sending notification: " + e.getMessage());
                return NotificationResult.failure("Error sending notification", e);
            }
        });
    }

    @Override
    public CompletableFuture<NotificationResult> sendAsync(NotificationMessage message) {
        return CompletableFuture.supplyAsync(() -> send(message));
    }

    @Override
    public abstract NotificationResult validate(NotificationMessage message);

    @Override
    public abstract String getChannelType();
}

