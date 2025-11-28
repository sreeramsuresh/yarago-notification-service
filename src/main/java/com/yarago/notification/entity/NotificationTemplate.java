package com.yarago.notification.entity;

import com.yarago.notification.enums.NotificationType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;
import org.springframework.data.redis.core.index.Indexed;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Notification Template entity stored in Redis
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@RedisHash(value = "notification_templates", timeToLive = -1) // No expiration
public class NotificationTemplate implements Serializable {

    @Id
    private String id;

    @Indexed
    private String templateCode; // Unique code like APPOINTMENT_CONFIRMATION

    private String templateName;

    @Indexed
    private NotificationType templateType; // SMS, EMAIL

    private String category; // APPOINTMENT, BILLING, PRESCRIPTION, etc.

    private String subject; // For email templates

    private String body; // Template body with {variable} placeholders

    private List<String> variables; // List of variable names used in template

    @Indexed
    private Boolean isActive;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String createdBy;
    private String updatedBy;
}
