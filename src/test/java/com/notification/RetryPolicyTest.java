package com.notification;

import com.notification.core.NotificationResult;
import com.notification.retry.RetryPolicy;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class RetryPolicyTest {

    @Test
    void testSuccessOnFirstAttempt() {
        // Arrange
        RetryPolicy policy = RetryPolicy.builder()
                .maxAttempts(3)
                .delayMillis(10)
                .build();

        // Act
        NotificationResult result = policy.execute(() -> NotificationResult.success("Success"));

        // Assert
        assertTrue(result.isSuccess());
        assertEquals("Success", result.getMessage());
    }

    @Test
    void testSuccessAfterRetries() {
        // Arrange
        AtomicInteger attempts = new AtomicInteger(0);
        RetryPolicy policy = RetryPolicy.builder()
                .maxAttempts(3)
                .delayMillis(10)
                .build();

        // Act
        NotificationResult result = policy.execute(() -> {
            int attempt = attempts.incrementAndGet();
            if (attempt < 3) {
                return NotificationResult.failure("Failed attempt " + attempt);
            }
            return NotificationResult.success("Success on attempt " + attempt);
        });

        // Assert
        assertTrue(result.isSuccess());
        assertEquals(3, attempts.get());
    }

    @Test
    void testFailureAfterAllRetries() {
        // Arrange
        AtomicInteger attempts = new AtomicInteger(0);
        RetryPolicy policy = RetryPolicy.builder()
                .maxAttempts(3)
                .delayMillis(10)
                .build();

        // Act
        NotificationResult result = policy.execute(() -> {
            attempts.incrementAndGet();
            return NotificationResult.failure("Always fails");
        });

        // Assert
        assertFalse(result.isSuccess());
        assertEquals(3, attempts.get());
    }

    @Test
    void testNoRetryPolicy() {
        // Arrange
        AtomicInteger attempts = new AtomicInteger(0);
        RetryPolicy policy = RetryPolicy.noRetry();

        // Act
        NotificationResult result = policy.execute(() -> {
            attempts.incrementAndGet();
            return NotificationResult.failure("Failed");
        });

        // Assert
        assertFalse(result.isSuccess());
        assertEquals(1, attempts.get()); // Only one attempt
    }

    @Test
    void testDefaultPolicy() {
        RetryPolicy policy = RetryPolicy.defaultPolicy();
        assertNotNull(policy);
    }

    @Test
    void testBuilderValidation() {
        assertThrows(IllegalArgumentException.class, () -> {
            RetryPolicy.builder().maxAttempts(0).build();
        });

        assertThrows(IllegalArgumentException.class, () -> {
            RetryPolicy.builder().delayMillis(-1).build();
        });

        assertThrows(IllegalArgumentException.class, () -> {
            RetryPolicy.builder().backoffMultiplier(0.5).build();
        });
    }

    @Test
    void testBackoffMultiplier() {
        // Arrange
        AtomicInteger attempts = new AtomicInteger(0);
        long startTime = System.currentTimeMillis();
        
        RetryPolicy policy = RetryPolicy.builder()
                .maxAttempts(3)
                .delayMillis(50)
                .backoffMultiplier(2.0)
                .build();

        // Act
        policy.execute(() -> {
            attempts.incrementAndGet();
            return NotificationResult.failure("Failed");
        });

        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;

        // Assert
        assertEquals(3, attempts.get());
        // Should wait approximately: 50ms + 100ms = 150ms minimum
        assertTrue(duration >= 140, "Duration was " + duration + "ms, expected >= 140ms");
    }
}

