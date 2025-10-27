package com.notification.channels;

import com.notification.core.AbstractNotificationChannel;
import com.notification.core.NotificationMessage;
import com.notification.core.NotificationProvider;
import com.notification.core.NotificationResult;
import com.notification.retry.RetryPolicy;
import com.notification.validation.ValidationUtils;

/**
 * Push notification channel.
 * Handles push-specific validation and sending logic.
 */
public class PushChannel extends AbstractNotificationChannel {

    public PushChannel(NotificationProvider provider) {
        this(provider, RetryPolicy.defaultPolicy());
    }

    public PushChannel(NotificationProvider provider, RetryPolicy retryPolicy) {
        super(provider, retryPolicy);
    }

    @Override
    public NotificationResult validate(NotificationMessage message) {
        return ValidationUtils.validatePush(message);
    }

    @Override
    public String getChannelType() {
        return "push";
    }
}

