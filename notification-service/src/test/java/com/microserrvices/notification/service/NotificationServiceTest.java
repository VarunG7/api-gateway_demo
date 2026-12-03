package com.microserrvices.notification.service;

import com.microserrvices.notification.model.Notification;
import com.microserrvices.notification.repository.NotificationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;

    @InjectMocks
    private NotificationService notificationService;

    @Test
    void sendNotification_persistsSentRecordWithTimestamp() {
        when(notificationRepository.save(any(Notification.class))).thenAnswer(inv -> inv.getArgument(0));

        Notification saved = notificationService.sendNotification(
                "alice@example.com", "Book Issued", "Clean Code has been issued.");

        assertThat(saved.getId()).isNotBlank();
        assertThat(saved.getRecipientEmail()).isEqualTo("alice@example.com");
        assertThat(saved.getStatus()).isEqualTo("SENT");
        assertThat(saved.getTimestamp()).isNotNull();
    }
}
