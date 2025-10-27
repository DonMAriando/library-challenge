package com.notification;

import com.notification.channels.SmsChannel;
import com.notification.core.NotificationMessage;
import com.notification.core.NotificationProvider;
import com.notification.core.NotificationResult;
import com.notification.retry.RetryPolicy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class SmsChannelTest {

    @Mock
    private NotificationProvider mockProvider;

    private SmsChannel smsChannel;

    @BeforeEach
    void setUp() {
        when(mockProvider.isReady()).thenReturn(true);
        when(mockProvider.getProviderName()).thenReturn("MockSmsProvider");
        smsChannel = new SmsChannel(mockProvider, RetryPolicy.noRetry());
    }

    @Test
    void testSmsSendSuccess() throws Exception {
        // Arrange
        NotificationMessage message = NotificationMessage.builder()
                .to("+1234567890")
                .body("Test SMS message")
                .build();

        when(mockProvider.send(any())).thenReturn(NotificationResult.success("SMS sent"));

        // Act
        NotificationResult result = smsChannel.send(message);

        // Assert
        assertTrue(result.isSuccess());
        verify(mockProvider, times(1)).send(message);
    }

    @Test
    void testSmsSendWithInvalidPhoneNumber() throws Exception {
        // Arrange
        NotificationMessage message = NotificationMessage.builder()
                .to("invalid-phone")
                .body("Test SMS message")
                .build();

        // Act
        NotificationResult result = smsChannel.send(message);

        // Assert
        assertFalse(result.isSuccess());
        assertTrue(result.getMessage().contains("Invalid phone number format"));
        verify(mockProvider, never()).send(any());
    }

    @Test
    void testSmsSendWithTooLongMessage() {
        // Arrange
        String longMessage = "a".repeat(1601); // Exceeds 1600 character limit
        NotificationMessage message = NotificationMessage.builder()
                .to("+1234567890")
                .body(longMessage)
                .build();

        // Act
        NotificationResult result = smsChannel.send(message);

        // Assert
        assertFalse(result.isSuccess());
        assertTrue(result.getMessage().contains("exceeds maximum length"));
    }

    @Test
    void testSmsChannelType() {
        assertEquals("sms", smsChannel.getChannelType());
    }

    @Test
    void testSmsSendWithInternationalNumber() throws Exception {
        // Arrange
        NotificationMessage message = NotificationMessage.builder()
                .to("+541145678901") // Argentina
                .body("Test SMS")
                .build();

        when(mockProvider.send(any())).thenReturn(NotificationResult.success("SMS sent"));

        // Act
        NotificationResult result = smsChannel.send(message);

        // Assert
        assertTrue(result.isSuccess());
    }
}

