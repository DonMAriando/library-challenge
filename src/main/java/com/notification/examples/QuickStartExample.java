package com.notification.examples;

import com.notification.channels.EmailChannel;
import com.notification.channels.PushChannel;
import com.notification.channels.SmsChannel;
import com.notification.core.NotificationMessage;
import com.notification.core.NotificationResult;
import com.notification.core.NotificationService;
import com.notification.providers.FCMProvider;
import com.notification.providers.SendGridProvider;
import com.notification.providers.TwilioProvider;
import com.notification.retry.RetryPolicy;

import java.util.Map;

/**
 * Quick start example demonstrating the basic usage of the Notification Library.
 */
public class QuickStartExample {

    public static void main(String[] args) {
        // Build the notification service with multiple channels
        NotificationService service = NotificationService.builder()
                .addChannel("email", new EmailChannel(
                        new SendGridProvider("YOUR_SENDGRID_API_KEY", "noreply@example.com")
                ))
                .addChannel("sms", new SmsChannel(
                        new TwilioProvider("YOUR_ACCOUNT_SID", "YOUR_AUTH_TOKEN", "+1234567890"),
                        RetryPolicy.builder().maxAttempts(3).delayMillis(1000).build()
                ))
                .addChannel("push", new PushChannel(
                        new FCMProvider("YOUR_FCM_SERVER_KEY", "YOUR_PROJECT_ID")
                ))
                .build();

        // Example 1: Send a simple email
        System.out.println("=== Example 1: Send Email ===");
        NotificationMessage emailMessage = NotificationMessage.builder()
                .to("user@example.com")
                .subject("Welcome!")
                .body("Thank you for joining our platform.")
                .build();

        NotificationResult emailResult = service.send("email", emailMessage);
        System.out.println("Email Result: " + emailResult);

        // Example 2: Send an SMS
        System.out.println("\n=== Example 2: Send SMS ===");
        NotificationMessage smsMessage = NotificationMessage.builder()
                .to("+1234567890")
                .body("Your verification code is: 123456")
                .build();

        NotificationResult smsResult = service.send("sms", smsMessage);
        System.out.println("SMS Result: " + smsResult);

        // Example 3: Send async
        System.out.println("\n=== Example 3: Send Async ===");
        service.sendAsync("email", emailMessage)
                .thenAccept(result -> System.out.println("Async Result: " + result))
                .join();

        // Example 4: Broadcast to multiple channels
        System.out.println("\n=== Example 4: Broadcast ===");
        NotificationMessage broadcastMessage = NotificationMessage.builder()
                .to("user@example.com") // Will be used for email
                .subject("Important Update")
                .body("Your account has been verified!")
                .addMetadata("phoneNumber", "+1234567890") // Additional data for SMS
                .build();

        Map<String, NotificationResult> results = service.broadcast(
                new String[]{"email", "sms"},
                broadcastMessage
        );

        results.forEach((channel, result) ->
                System.out.println(channel + ": " + result.getMessage())
        );

        // Example 5: Custom retry policy
        System.out.println("\n=== Example 5: Custom Retry Policy ===");
        RetryPolicy aggressiveRetry = RetryPolicy.builder()
                .maxAttempts(5)
                .delayMillis(500)
                .backoffMultiplier(1.5)
                .build();

        NotificationService serviceWithRetry = NotificationService.builder()
                .addChannel("email", new EmailChannel(
                        new SendGridProvider("API_KEY", "from@example.com"),
                        aggressiveRetry
                ))
                .build();

        NotificationResult retryResult = serviceWithRetry.send("email", emailMessage);
        System.out.println("Result with retry: " + retryResult);

        System.out.println("\n=== Available Channels ===");
        for (String channel : service.getAvailableChannels()) {
            System.out.println("- " + channel);
        }
    }
}

