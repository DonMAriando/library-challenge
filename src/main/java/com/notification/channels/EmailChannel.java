package com.notification.channels;

import com.notification.core.AbstractNotificationChannel;
import com.notification.core.NotificationMessage;
import com.notification.core.NotificationProvider;
import com.notification.core.NotificationResult;
import com.notification.retry.RetryPolicy;
import com.notification.validation.ValidationUtils;

/**
 * Email notification channel.
 * Handles email-specific validation and sending logic.
 */
public class EmailChannel extends AbstractNotificationChannel {

    public EmailChannel(NotificationProvider provider) {
        this(provider, RetryPolicy.defaultPolicy());
    }

    public EmailChannel(NotificationProvider provider, RetryPolicy retryPolicy) {
        super(provider, retryPolicy);
    }

    @Override
    public NotificationResult validate(NotificationMessage message) {
        return ValidationUtils.validateEmail(message);
    }

    @Override
    public String getChannelType() {
        return "email";
    }
}

