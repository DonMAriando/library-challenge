package com.notification;

import com.notification.channels.EmailChannel;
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
class EmailChannelTest {

    @Mock
    private NotificationProvider mockProvider;

    private EmailChannel emailChannel;

    @BeforeEach
    void setUp() {
        when(mockProvider.isReady()).thenReturn(true);
        when(mockProvider.getProviderName()).thenReturn("MockEmailProvider");
        emailChannel = new EmailChannel(mockProvider, RetryPolicy.noRetry());
    }

    @Test
    void testEmailSendSuccess() throws Exception {
        // Arrange
        NotificationMessage message = NotificationMessage.builder()
                .to("test@example.com")
                .subject("Test Subject")
                .body("Test Body")
                .build();

        when(mockProvider.send(any())).thenReturn(NotificationResult.success("Email sent"));

        // Act
        NotificationResult result = emailChannel.send(message);

        // Assert
        assertTrue(result.isSuccess());
        verify(mockProvider, times(1)).send(message);
    }

    @Test
    void testEmailSendWithInvalidEmail() throws Exception {
        // Arrange
        NotificationMessage message = NotificationMessage.builder()
                .to("invalid-email")
                .subject("Test Subject")
                .body("Test Body")
                .build();

        // Act
        NotificationResult result = emailChannel.send(message);

        // Assert
        assertFalse(result.isSuccess());
        assertTrue(result.getMessage().contains("Invalid email format"));
        verify(mockProvider, never()).send(any());
    }

    @Test
    void testEmailSendWithEmptyRecipient() throws Exception {
        // Arrange
        NotificationMessage message = NotificationMessage.builder()
                .to("")
                .subject("Test Subject")
                .body("Test Body")
                .build();

        // Act
        NotificationResult result = emailChannel.send(message);

        // Assert
        assertFalse(result.isSuccess());
        assertTrue(result.getMessage().contains("Email recipient is required"));
    }

    @Test
    void testEmailSendWithEmptyBody() throws Exception {
        // Arrange
        NotificationMessage message = NotificationMessage.builder()
                .to("test@example.com")
                .subject("Test Subject")
                .body("")
                .build();

        // Act
        NotificationResult result = emailChannel.send(message);

        // Assert
        assertFalse(result.isSuccess());
        assertTrue(result.getMessage().contains("Email body is required"));
    }

    @Test
    void testEmailChannelType() {
        assertEquals("email", emailChannel.getChannelType());
    }

    @Test
    void testEmailSendAsyncSuccess() throws Exception {
        // Arrange
        NotificationMessage message = NotificationMessage.builder()
                .to("test@example.com")
                .subject("Test Subject")
                .body("Test Body")
                .build();

        when(mockProvider.send(any())).thenReturn(NotificationResult.success("Email sent"));

        // Act
        NotificationResult result = emailChannel.sendAsync(message).join();

        // Assert
        assertTrue(result.isSuccess());
    }

    @Test
    void testEmailSendWhenProviderNotReady() {
        // Arrange
        when(mockProvider.isReady()).thenReturn(false);
        
        NotificationMessage message = NotificationMessage.builder()
                .to("test@example.com")
                .subject("Test Subject")
                .body("Test Body")
                .build();

        // Act
        NotificationResult result = emailChannel.send(message);

        // Assert
        assertFalse(result.isSuccess());
        assertTrue(result.getMessage().contains("not ready"));
    }
}

