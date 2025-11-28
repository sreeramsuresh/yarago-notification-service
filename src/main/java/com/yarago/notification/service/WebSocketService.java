package com.yarago.notification.service;

import com.yarago.notification.dto.NotificationResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

/**
 * WebSocket Service for real-time notifications
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class WebSocketService {

    private final SimpMessagingTemplate messagingTemplate;

    public void sendToUser(String userId, NotificationResponse notification) {
        String destination = "/topic/user/" + userId;
        log.info("Sending WebSocket notification to user {} on destination {}", userId, destination);

        try {
            messagingTemplate.convertAndSend(destination, notification);
            log.info("WebSocket notification sent successfully to user {}", userId);
        } catch (Exception e) {
            log.error("Failed to send WebSocket notification to user {}: {}", userId, e.getMessage(), e);
        }
    }

    public void sendToPatient(String patientId, NotificationResponse notification) {
        String destination = "/topic/patient/" + patientId;
        log.info("Sending WebSocket notification to patient {} on destination {}", patientId, destination);

        try {
            messagingTemplate.convertAndSend(destination, notification);
            log.info("WebSocket notification sent successfully to patient {}", patientId);
        } catch (Exception e) {
            log.error("Failed to send WebSocket notification to patient {}: {}", patientId, e.getMessage(), e);
        }
    }

    public void broadcastToAll(NotificationResponse notification) {
        String destination = "/topic/notifications";
        log.info("Broadcasting WebSocket notification to all users");

        try {
            messagingTemplate.convertAndSend(destination, notification);
            log.info("WebSocket notification broadcast successful");
        } catch (Exception e) {
            log.error("Failed to broadcast WebSocket notification: {}", e.getMessage(), e);
        }
    }
}
