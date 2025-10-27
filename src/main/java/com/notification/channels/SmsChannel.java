package com.notification.channels;

import com.notification.core.AbstractNotificationChannel;
import com.notification.core.NotificationMessage;
import com.notification.core.NotificationProvider;
import com.notification.core.NotificationResult;
import com.notification.retry.RetryPolicy;
import com.notification.validation.ValidationUtils;

/**
 * SMS notification channel.
 * Handles SMS-specific validation and sending logic.
 */
public class SmsChannel extends AbstractNotificationChannel {

    public SmsChannel(NotificationProvider provider) {
        this(provider, RetryPolicy.defaultPolicy());
    }

    public SmsChannel(NotificationProvider provider, RetryPolicy retryPolicy) {
        super(provider, retryPolicy);
    }

    @Override
    public NotificationResult validate(NotificationMessage message) {
        return ValidationUtils.validateSms(message);
    }

    @Override
    public String getChannelType() {
        return "sms";
    }
}

