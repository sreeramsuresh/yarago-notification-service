package com.yarago.notification.entity;

import com.yarago.notification.enums.NotificationStatus;
import com.yarago.notification.enums.NotificationType;
import com.yarago.notification.enums.Priority;
import com.yarago.notification.enums.RecipientType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;
import org.springframework.data.redis.core.index.Indexed;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * Notification entity stored in Redis
 * Pattern: NOT-YYYYMMDD-XXXX
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@RedisHash(value = "notifications", timeToLive = 2592000) // 30 days TTL
public class Notification implements Serializable {

    @Id
    private String id;

    @Indexed
    private String notificationId; // NOT-YYYYMMDD-XXXX

    @Indexed
    private String recipientId; // patientId or userId

    @Indexed
    private RecipientType recipientType; // PATIENT, STAFF

    private String recipientName;
    private String recipientPhone;
    private String recipientEmail;

    @Indexed
    private NotificationType notificationType; // SMS, EMAIL, PUSH, WEBSOCKET

    @Indexed
    private String templateCode;
    private String templateName;

    private String subject;
    private String message;
    private Map<String, String> messageParams; // Variables for template

    @Indexed
    private NotificationStatus status; // PENDING, SENT, DELIVERED, FAILED, READ

    @Indexed
    private Priority priority; // LOW, NORMAL, HIGH, URGENT

    private LocalDateTime scheduledAt;
    private LocalDateTime sentAt;
    private LocalDateTime deliveredAt;
    private LocalDateTime readAt;

    private Integer retryCount;
    private Integer maxRetries;
    private String lastError;

    @Indexed
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private String createdBy;
    private String updatedBy;
}
