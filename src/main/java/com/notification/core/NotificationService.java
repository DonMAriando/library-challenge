package com.notification.core;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Logger;

/**
 * Main service class for sending notifications.
 * Provides a unified interface to send notifications through different channels.
 * 
 * Use the builder pattern to configure channels:
 * 
 * <pre>
 * NotificationService service = NotificationService.builder()
 *     .addChannel("email", new EmailChannel(new SendGridProvider("API_KEY", "from@example.com")))
 *     .addChannel("sms", new SmsChannel(new TwilioProvider("SID", "TOKEN", "+1234567890")))
 *     .build();
 * 
 * service.send("email", message);
 * </pre>
 */
public class NotificationService {
    
    private static final Logger logger = Logger.getLogger(NotificationService.class.getName());
    
    private final Map<String, NotificationChannel> channels;

    private NotificationService(Builder builder) {
        this.channels = new HashMap<>(builder.channels);
    }

    /**
     * Sends a notification through the specified channel.
     * 
     * @param channelName Name of the channel (e.g., "email", "sms", "push")
     * @param message The notification message to send
     * @return Result of the send operation
     */
    public NotificationResult send(String channelName, NotificationMessage message) {
        logger.info("Sending notification via channel: " + channelName);
        
        NotificationChannel channel = channels.get(channelName);
        if (channel == null) {
            String errorMsg = "Channel not found: " + channelName + ". Available channels: " + channels.keySet();
            logger.severe(errorMsg);
            return NotificationResult.failure(errorMsg);
        }

        return channel.send(message);
    }

    /**
     * Sends a notification asynchronously through the specified channel.
     * 
     * @param channelName Name of the channel
     * @param message The notification message to send
     * @return CompletableFuture with the result
     */
    public CompletableFuture<NotificationResult> sendAsync(String channelName, NotificationMessage message) {
        logger.info("Sending notification asynchronously via channel: " + channelName);
        
        NotificationChannel channel = channels.get(channelName);
        if (channel == null) {
            String errorMsg = "Channel not found: " + channelName;
            logger.severe(errorMsg);
            return CompletableFuture.completedFuture(NotificationResult.failure(errorMsg));
        }

        return channel.sendAsync(message);
    }

    /**
     * Sends the same notification to multiple channels simultaneously.
     * 
     * @param channelNames Array of channel names
     * @param message The notification message to send
     * @return Map of channel names to results
     */
    public Map<String, NotificationResult> broadcast(String[] channelNames, NotificationMessage message) {
        logger.info("Broadcasting notification to " + channelNames.length + " channels");
        
        Map<String, NotificationResult> results = new HashMap<>();
        
        for (String channelName : channelNames) {
            results.put(channelName, send(channelName, message));
        }
        
        return results;
    }

    /**
     * Sends the same notification to multiple channels asynchronously.
     * 
     * @param channelNames Array of channel names
     * @param message The notification message to send
     * @return CompletableFuture with map of results
     */
    public CompletableFuture<Map<String, NotificationResult>> broadcastAsync(String[] channelNames, NotificationMessage message) {
        logger.info("Broadcasting notification asynchronously to " + channelNames.length + " channels");
        
        CompletableFuture<?>[] futures = new CompletableFuture[channelNames.length];
        Map<String, CompletableFuture<NotificationResult>> futureMap = new HashMap<>();
        
        for (int i = 0; i < channelNames.length; i++) {
            String channelName = channelNames[i];
            CompletableFuture<NotificationResult> future = sendAsync(channelName, message);
            futureMap.put(channelName, future);
            futures[i] = future;
        }
        
        return CompletableFuture.allOf(futures).thenApply(v -> {
            Map<String, NotificationResult> results = new HashMap<>();
            futureMap.forEach((name, future) -> results.put(name, future.join()));
            return results;
        });
    }

    /**
     * Gets a channel by name.
     * 
     * @param channelName Name of the channel
     * @return The channel, or null if not found
     */
    public NotificationChannel getChannel(String channelName) {
        return channels.get(channelName);
    }

    /**
     * Checks if a channel exists.
     * 
     * @param channelName Name of the channel
     * @return true if the channel exists
     */
    public boolean hasChannel(String channelName) {
        return channels.containsKey(channelName);
    }

    /**
     * Gets all available channel names.
     * 
     * @return Array of channel names
     */
    public String[] getAvailableChannels() {
        return channels.keySet().toArray(new String[0]);
    }

    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builder for NotificationService.
     * Allows flexible configuration of notification channels.
     */
    public static class Builder {
        private final Map<String, NotificationChannel> channels = new HashMap<>();

        /**
         * Adds a notification channel.
         * 
         * @param name Unique name for the channel
         * @param channel The channel implementation
         * @return This builder
         */
        public Builder addChannel(String name, NotificationChannel channel) {
            if (name == null || name.trim().isEmpty()) {
                throw new IllegalArgumentException("Channel name cannot be null or empty");
            }
            if (channel == null) {
                throw new IllegalArgumentException("Channel cannot be null");
            }
            
            if (channels.containsKey(name)) {
                logger.warning("Replacing existing channel: " + name);
            }
            
            channels.put(name, channel);
            logger.info("Added channel: " + name + " (" + channel.getChannelType() + ")");
            return this;
        }

        /**
         * Adds multiple channels at once.
         * 
         * @param channels Map of channel names to channel implementations
         * @return This builder
         */
        public Builder addChannels(Map<String, NotificationChannel> channels) {
            channels.forEach(this::addChannel);
            return this;
        }

        /**
         * Builds the NotificationService instance.
         * 
         * @return Configured NotificationService
         */
        public NotificationService build() {
            if (channels.isEmpty()) {
                logger.warning("Building NotificationService with no channels configured");
            }
            return new NotificationService(this);
        }
    }
}

