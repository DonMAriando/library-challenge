package com.notification;

import com.notification.core.NotificationChannel;
import com.notification.core.NotificationMessage;
import com.notification.core.NotificationResult;
import com.notification.core.NotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class NotificationServiceTest {

    @Mock
    private NotificationChannel mockEmailChannel;

    @Mock
    private NotificationChannel mockSmsChannel;

    private NotificationService notificationService;

    @BeforeEach
    void setUp() {
        when(mockEmailChannel.getChannelType()).thenReturn("email");
        when(mockSmsChannel.getChannelType()).thenReturn("sms");

        notificationService = NotificationService.builder()
                .addChannel("email", mockEmailChannel)
                .addChannel("sms", mockSmsChannel)
                .build();
    }

    @Test
    void testSendThroughEmailChannel() {
        // Arrange
        NotificationMessage message = NotificationMessage.builder()
                .to("test@example.com")
                .subject("Test")
                .body("Test body")
                .build();

        when(mockEmailChannel.send(any())).thenReturn(NotificationResult.success("Sent"));

        // Act
        NotificationResult result = notificationService.send("email", message);

        // Assert
        assertTrue(result.isSuccess());
        verify(mockEmailChannel, times(1)).send(message);
        verify(mockSmsChannel, never()).send(any());
    }

    @Test
    void testSendThroughNonExistentChannel() {
        // Arrange
        NotificationMessage message = NotificationMessage.builder()
                .to("test@example.com")
                .body("Test")
                .build();

        // Act
        NotificationResult result = notificationService.send("nonexistent", message);

        // Assert
        assertFalse(result.isSuccess());
        assertTrue(result.getMessage().contains("Channel not found"));
    }

    @Test
    void testBroadcast() {
        // Arrange
        NotificationMessage message = NotificationMessage.builder()
                .to("recipient")
                .body("Broadcast message")
                .build();

        when(mockEmailChannel.send(any())).thenReturn(NotificationResult.success("Email sent"));
        when(mockSmsChannel.send(any())).thenReturn(NotificationResult.success("SMS sent"));

        // Act
        Map<String, NotificationResult> results = notificationService.broadcast(
                new String[]{"email", "sms"}, 
                message
        );

        // Assert
        assertEquals(2, results.size());
        assertTrue(results.get("email").isSuccess());
        assertTrue(results.get("sms").isSuccess());
        verify(mockEmailChannel, times(1)).send(message);
        verify(mockSmsChannel, times(1)).send(message);
    }

    @Test
    void testSendAsync() {
        // Arrange
        NotificationMessage message = NotificationMessage.builder()
                .to("test@example.com")
                .body("Async test")
                .build();

        when(mockEmailChannel.sendAsync(any()))
                .thenReturn(CompletableFuture.completedFuture(NotificationResult.success("Sent async")));

        // Act
        NotificationResult result = notificationService.sendAsync("email", message).join();

        // Assert
        assertTrue(result.isSuccess());
        verify(mockEmailChannel, times(1)).sendAsync(message);
    }

    @Test
    void testBroadcastAsync() {
        // Arrange
        NotificationMessage message = NotificationMessage.builder()
                .to("recipient")
                .body("Async broadcast")
                .build();

        when(mockEmailChannel.sendAsync(any()))
                .thenReturn(CompletableFuture.completedFuture(NotificationResult.success("Email sent")));
        when(mockSmsChannel.sendAsync(any()))
                .thenReturn(CompletableFuture.completedFuture(NotificationResult.success("SMS sent")));

        // Act
        Map<String, NotificationResult> results = notificationService.broadcastAsync(
                new String[]{"email", "sms"}, 
                message
        ).join();

        // Assert
        assertEquals(2, results.size());
        assertTrue(results.get("email").isSuccess());
        assertTrue(results.get("sms").isSuccess());
    }

    @Test
    void testHasChannel() {
        assertTrue(notificationService.hasChannel("email"));
        assertTrue(notificationService.hasChannel("sms"));
        assertFalse(notificationService.hasChannel("push"));
    }

    @Test
    void testGetAvailableChannels() {
        String[] channels = notificationService.getAvailableChannels();
        assertEquals(2, channels.length);
    }

    @Test
    void testBuilderWithNoChannels() {
        NotificationService emptyService = NotificationService.builder().build();
        assertNotNull(emptyService);
        assertEquals(0, emptyService.getAvailableChannels().length);
    }

    @Test
    void testBuilderThrowsExceptionForNullChannelName() {
        assertThrows(IllegalArgumentException.class, () -> {
            NotificationService.builder()
                    .addChannel(null, mockEmailChannel)
                    .build();
        });
    }

    @Test
    void testBuilderThrowsExceptionForNullChannel() {
        assertThrows(IllegalArgumentException.class, () -> {
            NotificationService.builder()
                    .addChannel("email", null)
                    .build();
        });
    }
}

