package com.yarago.notification.dto;

import com.yarago.notification.enums.NotificationType;
import com.yarago.notification.enums.Priority;
import com.yarago.notification.enums.RecipientType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationRequest {

    @NotBlank(message = "Recipient ID is required")
    private String recipientId;

    @NotNull(message = "Recipient type is required")
    private RecipientType recipientType;

    @NotBlank(message = "Recipient name is required")
    private String recipientName;

    private String recipientPhone;
    private String recipientEmail;

    @NotNull(message = "Notification type is required")
    private NotificationType notificationType;

    private String templateCode; // If using template

    private String subject; // For direct messages or email
    private String message; // For direct messages

    private Map<String, String> messageParams; // Variables for template

    private Priority priority;
    private LocalDateTime scheduledAt; // For scheduled notifications
}
