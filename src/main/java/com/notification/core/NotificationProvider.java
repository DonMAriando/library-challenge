package com.notification.core;

/**
 * Interface for notification providers.
 * Providers handle the actual communication with external services (SendGrid, Twilio, etc.)
 * 
 * This abstraction allows easy swapping of providers without changing channel logic.
 */
public interface NotificationProvider {
    
    /**
     * Sends a notification using the provider's implementation.
     * 
     * @param message The notification message
     * @return Result of the send operation
     * @throws Exception if the send operation fails
     */
    NotificationResult send(NotificationMessage message) throws Exception;

    /**
     * Returns the provider name.
     * 
     * @return Provider name (e.g., "SendGrid", "Twilio", "FCM")
     */
    String getProviderName();

    /**
     * Checks if the provider is properly configured and ready.
     * 
     * @return true if ready, false otherwise
     */
    boolean isReady();
}

