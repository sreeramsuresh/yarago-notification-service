package com.yarago.notification.dto;

import com.yarago.notification.enums.NotificationStatus;
import com.yarago.notification.enums.NotificationType;
import com.yarago.notification.enums.Priority;
import com.yarago.notification.enums.RecipientType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationResponse {

    private String id;
    private String notificationId;
    private String recipientId;
    private RecipientType recipientType;
    private String recipientName;
    private String recipientPhone;
    private String recipientEmail;
    private NotificationType notificationType;
    private String templateCode;
    private String templateName;
    private String subject;
    private String message;
    private Map<String, String> messageParams;
    private NotificationStatus status;
    private Priority priority;
    private LocalDateTime scheduledAt;
    private LocalDateTime sentAt;
    private LocalDateTime deliveredAt;
    private LocalDateTime readAt;
    private Integer retryCount;
    private String lastError;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
