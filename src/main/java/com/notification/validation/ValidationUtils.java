package com.notification.validation;

import com.notification.core.NotificationMessage;
import com.notification.core.NotificationResult;

import java.util.regex.Pattern;

/**
 * Utility class for common validation operations.
 */
public class ValidationUtils {
    
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );
    
    private static final Pattern PHONE_PATTERN = Pattern.compile(
        "^\\+?[1-9]\\d{1,14}$" // E.164 format
    );

    private ValidationUtils() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * Validates email format.
     */
    public static NotificationResult validateEmail(NotificationMessage message) {
        if (message.getTo() == null || message.getTo().trim().isEmpty()) {
            return NotificationResult.failure("Email recipient is required");
        }

        if (!EMAIL_PATTERN.matcher(message.getTo()).matches()) {
            return NotificationResult.failure("Invalid email format: " + message.getTo());
        }

        if (message.getBody() == null || message.getBody().trim().isEmpty()) {
            return NotificationResult.failure("Email body is required");
        }

        return NotificationResult.success("Email validation passed");
    }

    /**
     * Validates SMS format.
     */
    public static NotificationResult validateSms(NotificationMessage message) {
        if (message.getTo() == null || message.getTo().trim().isEmpty()) {
            return NotificationResult.failure("Phone number is required");
        }

        if (!PHONE_PATTERN.matcher(message.getTo()).matches()) {
            return NotificationResult.failure("Invalid phone number format: " + message.getTo());
        }

        if (message.getBody() == null || message.getBody().trim().isEmpty()) {
            return NotificationResult.failure("SMS body is required");
        }

        if (message.getBody().length() > 1600) {
            return NotificationResult.failure("SMS body exceeds maximum length of 1600 characters");
        }

        return NotificationResult.success("SMS validation passed");
    }

    /**
     * Validates push notification format.
     */
    public static NotificationResult validatePush(NotificationMessage message) {
        if (message.getTo() == null || message.getTo().trim().isEmpty()) {
            return NotificationResult.failure("Device token is required");
        }

        if (message.getTo().length() < 10) {
            return NotificationResult.failure("Invalid device token");
        }

        if (message.getBody() == null || message.getBody().trim().isEmpty()) {
            return NotificationResult.failure("Push notification body is required");
        }

        return NotificationResult.success("Push notification validation passed");
    }

    /**
     * Checks if a string is null or empty.
     */
    public static boolean isEmpty(String str) {
        return str == null || str.trim().isEmpty();
    }
}

