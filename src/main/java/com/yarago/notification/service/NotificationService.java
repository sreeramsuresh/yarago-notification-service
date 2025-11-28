package com.yarago.notification.service;

import com.yarago.notification.dto.NotificationRequest;
import com.yarago.notification.dto.NotificationResponse;
import com.yarago.notification.entity.Notification;
import com.yarago.notification.entity.NotificationTemplate;
import com.yarago.notification.enums.NotificationStatus;
import com.yarago.notification.enums.NotificationType;
import com.yarago.notification.enums.Priority;
import com.yarago.notification.enums.RecipientType;
import com.yarago.notification.repository.NotificationRepository;
import com.yarago.notification.repository.NotificationTemplateRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final NotificationTemplateRepository templateRepository;
    private final TemplateService templateService;
    private final SmsService smsService;
    private final EmailService emailService;
    private final WebSocketService webSocketService;

    @Value("${notification.retry.max-attempts:3}")
    private int maxRetries;

    private final AtomicLong notificationCounter = new AtomicLong(0);

    @Async("notificationExecutor")
    public NotificationResponse sendNotification(NotificationRequest request) {
        log.info("Processing notification request for recipient: {}", request.getRecipientId());

        // Create notification entity
        Notification notification = createNotification(request);

        // Save notification with PENDING status
        notification = notificationRepository.save(notification);
        log.info("Notification saved with ID: {}", notification.getNotificationId());

        // Send notification based on type
        boolean sent = sendNotificationByType(notification);

        // Update status
        if (sent) {
            notification.setStatus(NotificationStatus.SENT);
            notification.setSentAt(LocalDateTime.now());
        } else {
            notification.setStatus(NotificationStatus.FAILED);
            notification.setLastError("Failed to send notification");
        }

        notification = notificationRepository.save(notification);

        // Send WebSocket notification if enabled
        if (sent || notification.getNotificationType() == NotificationType.WEBSOCKET) {
            sendWebSocketNotification(notification);
        }

        return mapToResponse(notification);
    }

    public NotificationResponse sendBulkNotification(List<NotificationRequest> requests) {
        log.info("Processing bulk notification for {} recipients", requests.size());

        for (NotificationRequest request : requests) {
            sendNotification(request);
        }

        // Return summary response
        return NotificationResponse.builder()
                .message("Bulk notification sent to " + requests.size() + " recipients")
                .build();
    }

    public NotificationResponse getNotificationById(String id) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notification not found: " + id));
        return mapToResponse(notification);
    }

    public NotificationResponse getNotificationByNotificationId(String notificationId) {
        Notification notification = notificationRepository.findByNotificationId(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found: " + notificationId));
        return mapToResponse(notification);
    }

    public List<NotificationResponse> getNotificationsByRecipient(String recipientId) {
        return notificationRepository.findByRecipientIdOrderByCreatedAtDesc(recipientId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<NotificationResponse> getPendingNotifications() {
        return notificationRepository.findByStatus(NotificationStatus.PENDING).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public NotificationResponse markAsRead(String id) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notification not found: " + id));

        notification.setStatus(NotificationStatus.READ);
        notification.setReadAt(LocalDateTime.now());
        notification = notificationRepository.save(notification);

        log.info("Notification marked as read: {}", notification.getNotificationId());
        return mapToResponse(notification);
    }

    public long getUnreadCount(String recipientId) {
        return notificationRepository.countByRecipientIdAndStatus(recipientId, NotificationStatus.SENT);
    }

    private Notification createNotification(NotificationRequest request) {
        String notificationId = generateNotificationId();

        // Process message from template or direct message
        String message = request.getMessage();
        String subject = request.getSubject();
        String templateCode = request.getTemplateCode();
        String templateName = null;

        if (templateCode != null && !templateCode.isEmpty()) {
            NotificationTemplate template = templateRepository.findByTemplateCode(templateCode)
                    .orElseThrow(() -> new RuntimeException("Template not found: " + templateCode));

            message = templateService.processTemplate(templateCode, request.getMessageParams());
            subject = template.getSubject();
            templateName = template.getTemplateName();
        }

        return Notification.builder()
                .id(UUID.randomUUID().toString())
                .notificationId(notificationId)
                .recipientId(request.getRecipientId())
                .recipientType(request.getRecipientType())
                .recipientName(request.getRecipientName())
                .recipientPhone(request.getRecipientPhone())
                .recipientEmail(request.getRecipientEmail())
                .notificationType(request.getNotificationType())
                .templateCode(templateCode)
                .templateName(templateName)
                .subject(subject)
                .message(message)
                .messageParams(request.getMessageParams())
                .status(NotificationStatus.PENDING)
                .priority(request.getPriority() != null ? request.getPriority() : Priority.NORMAL)
                .scheduledAt(request.getScheduledAt())
                .retryCount(0)
                .maxRetries(maxRetries)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    private boolean sendNotificationByType(Notification notification) {
        try {
            switch (notification.getNotificationType()) {
                case SMS:
                    return sendSmsNotification(notification);
                case EMAIL:
                    return sendEmailNotification(notification);
                case WEBSOCKET:
                    // WebSocket is handled separately
                    return true;
                case PUSH:
                    // TODO: Implement push notification
                    log.warn("Push notifications not yet implemented");
                    return false;
                default:
                    log.warn("Unknown notification type: {}", notification.getNotificationType());
                    return false;
            }
        } catch (Exception e) {
            log.error("Error sending notification {}: {}", notification.getNotificationId(), e.getMessage(), e);
            return false;
        }
    }

    private boolean sendSmsNotification(Notification notification) {
        if (notification.getRecipientPhone() == null || notification.getRecipientPhone().isEmpty()) {
            log.error("Cannot send SMS: recipient phone is missing");
            return false;
        }

        return smsService.sendSms(notification.getRecipientPhone(), notification.getMessage());
    }

    private boolean sendEmailNotification(Notification notification) {
        if (notification.getRecipientEmail() == null || notification.getRecipientEmail().isEmpty()) {
            log.error("Cannot send email: recipient email is missing");
            return false;
        }

        return emailService.sendEmail(
                notification.getRecipientEmail(),
                notification.getSubject(),
                notification.getMessage()
        );
    }

    private void sendWebSocketNotification(Notification notification) {
        NotificationResponse response = mapToResponse(notification);

        if (notification.getRecipientType() == RecipientType.PATIENT) {
            webSocketService.sendToPatient(notification.getRecipientId(), response);
        } else if (notification.getRecipientType() == RecipientType.STAFF) {
            webSocketService.sendToUser(notification.getRecipientId(), response);
        }
    }

    private String generateNotificationId() {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        long counter = notificationCounter.incrementAndGet();
        return String.format("NOT-%s-%04d", dateStr, counter % 10000);
    }

    private NotificationResponse mapToResponse(Notification notification) {
        return NotificationResponse.builder()
                .id(notification.getId())
                .notificationId(notification.getNotificationId())
                .recipientId(notification.getRecipientId())
                .recipientType(notification.getRecipientType())
                .recipientName(notification.getRecipientName())
                .recipientPhone(notification.getRecipientPhone())
                .recipientEmail(notification.getRecipientEmail())
                .notificationType(notification.getNotificationType())
                .templateCode(notification.getTemplateCode())
                .templateName(notification.getTemplateName())
                .subject(notification.getSubject())
                .message(notification.getMessage())
                .messageParams(notification.getMessageParams())
                .status(notification.getStatus())
                .priority(notification.getPriority())
                .scheduledAt(notification.getScheduledAt())
                .sentAt(notification.getSentAt())
                .deliveredAt(notification.getDeliveredAt())
                .readAt(notification.getReadAt())
                .retryCount(notification.getRetryCount())
                .lastError(notification.getLastError())
                .createdAt(notification.getCreatedAt())
                .updatedAt(notification.getUpdatedAt())
                .build();
    }
}
