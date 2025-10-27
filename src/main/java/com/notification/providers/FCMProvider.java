package com.notification.providers;

import com.notification.core.NotificationMessage;
import com.notification.core.NotificationProvider;
import com.notification.core.NotificationResult;

import java.util.logging.Logger;

/**
 * Mock implementation of Firebase Cloud Messaging (FCM) provider.
 * In production, this would use Firebase Admin SDK.
 */
public class FCMProvider implements NotificationProvider {
    
    private static final Logger logger = Logger.getLogger(FCMProvider.class.getName());
    
    private final String serverKey;
    private final String projectId;

    public FCMProvider(String serverKey, String projectId) {
        if (serverKey == null || serverKey.trim().isEmpty()) {
            throw new IllegalArgumentException("Server key is required");
        }
        if (projectId == null || projectId.trim().isEmpty()) {
            throw new IllegalArgumentException("Project ID is required");
        }
        this.serverKey = serverKey;
        this.projectId = projectId;
    }

    @Override
    public NotificationResult send(NotificationMessage message) throws Exception {
        logger.info("FCM: Sending push notification to device token " + message.getTo());
        logger.info("FCM: Title: " + message.getSubject());
        logger.info("FCM: Body: " + message.getBody());
        
        // Simulate API call
        simulateNetworkDelay();
        
        // Mock success response
        return NotificationResult.success("Push notification sent successfully via FCM");
    }

    @Override
    public String getProviderName() {
        return "Firebase Cloud Messaging";
    }

    @Override
    public boolean isReady() {
        return serverKey != null && projectId != null && !serverKey.isEmpty() && !projectId.isEmpty();
    }

    private void simulateNetworkDelay() throws InterruptedException {
        Thread.sleep(90); // Simulate network latency
    }
}

