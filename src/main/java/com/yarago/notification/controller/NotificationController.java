package com.yarago.notification.controller;

import com.yarago.notification.dto.NotificationRequest;
import com.yarago.notification.dto.NotificationResponse;
import com.yarago.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
@Slf4j
public class NotificationController {

    private final NotificationService notificationService;

    @PostMapping("/send")
    public ResponseEntity<NotificationResponse> sendNotification(
            @Valid @RequestBody NotificationRequest request) {
        log.info("REST request to send notification to: {}", request.getRecipientId());
        NotificationResponse response = notificationService.sendNotification(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/send-bulk")
    public ResponseEntity<NotificationResponse> sendBulkNotification(
            @Valid @RequestBody List<NotificationRequest> requests) {
        log.info("REST request to send bulk notification to {} recipients", requests.size());
        NotificationResponse response = notificationService.sendBulkNotification(requests);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<NotificationResponse> getNotificationById(@PathVariable String id) {
        log.info("REST request to get notification by ID: {}", id);
        NotificationResponse response = notificationService.getNotificationById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/notification-id/{notificationId}")
    public ResponseEntity<NotificationResponse> getNotificationByNotificationId(
            @PathVariable String notificationId) {
        log.info("REST request to get notification by notification ID: {}", notificationId);
        NotificationResponse response = notificationService.getNotificationByNotificationId(notificationId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/recipient/{recipientId}")
    public ResponseEntity<List<NotificationResponse>> getNotificationsByRecipient(
            @PathVariable String recipientId) {
        log.info("REST request to get notifications for recipient: {}", recipientId);
        List<NotificationResponse> responses = notificationService.getNotificationsByRecipient(recipientId);
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/pending")
    public ResponseEntity<List<NotificationResponse>> getPendingNotifications() {
        log.info("REST request to get pending notifications");
        List<NotificationResponse> responses = notificationService.getPendingNotifications();
        return ResponseEntity.ok(responses);
    }

    @PatchMapping("/{id}/read")
    public ResponseEntity<NotificationResponse> markAsRead(@PathVariable String id) {
        log.info("REST request to mark notification as read: {}", id);
        NotificationResponse response = notificationService.markAsRead(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/recipient/{recipientId}/unread-count")
    public ResponseEntity<Long> getUnreadCount(@PathVariable String recipientId) {
        log.info("REST request to get unread count for recipient: {}", recipientId);
        long count = notificationService.getUnreadCount(recipientId);
        return ResponseEntity.ok(count);
    }
}
