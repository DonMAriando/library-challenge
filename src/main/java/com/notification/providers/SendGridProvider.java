package com.notification.providers;

import com.notification.core.NotificationMessage;
import com.notification.core.NotificationProvider;
import com.notification.core.NotificationResult;

import java.util.logging.Logger;

/**
 * Mock implementation of SendGrid email provider.
 * In production, this would use SendGrid's API client.
 */
public class SendGridProvider implements NotificationProvider {
    
    private static final Logger logger = Logger.getLogger(SendGridProvider.class.getName());
    
    private final String apiKey;
    private final String fromEmail;

    public SendGridProvider(String apiKey, String fromEmail) {
        if (apiKey == null || apiKey.trim().isEmpty()) {
            throw new IllegalArgumentException("API Key is required");
        }
        if (fromEmail == null || fromEmail.trim().isEmpty()) {
            throw new IllegalArgumentException("From email is required");
        }
        this.apiKey = apiKey;
        this.fromEmail = fromEmail;
    }

    @Override
    public NotificationResult send(NotificationMessage message) throws Exception {
        logger.info("SendGrid: Sending email from " + fromEmail + " to " + message.getTo());
        logger.info("SendGrid: Subject: " + message.getSubject());
        logger.info("SendGrid: Body: " + message.getBody());
        
        // Simulate API call
        simulateNetworkDelay();
        
        // Mock success response
        return NotificationResult.success("Email sent successfully via SendGrid");
    }

    @Override
    public String getProviderName() {
        return "SendGrid";
    }

    @Override
    public boolean isReady() {
        return apiKey != null && !apiKey.isEmpty();
    }

    private void simulateNetworkDelay() throws InterruptedException {
        Thread.sleep(100); // Simulate network latency
    }
}

