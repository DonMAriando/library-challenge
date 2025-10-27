package com.notification.providers;

import com.notification.core.NotificationMessage;
import com.notification.core.NotificationProvider;
import com.notification.core.NotificationResult;

import java.util.logging.Logger;

/**
 * Mock implementation of Twilio SMS provider.
 * In production, this would use Twilio's API client.
 */
public class TwilioProvider implements NotificationProvider {
    
    private static final Logger logger = Logger.getLogger(TwilioProvider.class.getName());
    
    private final String accountSid;
    private final String authToken;
    private final String fromNumber;

    public TwilioProvider(String accountSid, String authToken, String fromNumber) {
        if (accountSid == null || accountSid.trim().isEmpty()) {
            throw new IllegalArgumentException("Account SID is required");
        }
        if (authToken == null || authToken.trim().isEmpty()) {
            throw new IllegalArgumentException("Auth token is required");
        }
        if (fromNumber == null || fromNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("From number is required");
        }
        this.accountSid = accountSid;
        this.authToken = authToken;
        this.fromNumber = fromNumber;
    }

    @Override
    public NotificationResult send(NotificationMessage message) throws Exception {
        logger.info("Twilio: Sending SMS from " + fromNumber + " to " + message.getTo());
        logger.info("Twilio: Message: " + message.getBody());
        
        // Simulate API call
        simulateNetworkDelay();
        
        // Mock success response
        return NotificationResult.success("SMS sent successfully via Twilio");
    }

    @Override
    public String getProviderName() {
        return "Twilio";
    }

    @Override
    public boolean isReady() {
        return accountSid != null && authToken != null && !accountSid.isEmpty() && !authToken.isEmpty();
    }

    private void simulateNetworkDelay() throws InterruptedException {
        Thread.sleep(80); // Simulate network latency
    }
}

