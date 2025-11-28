package com.yarago.notification.repository;

import com.yarago.notification.entity.Notification;
import com.yarago.notification.enums.NotificationStatus;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NotificationRepository extends CrudRepository<Notification, String> {

    Optional<Notification> findByNotificationId(String notificationId);

    List<Notification> findByRecipientIdOrderByCreatedAtDesc(String recipientId);

    List<Notification> findByStatus(NotificationStatus status);

    List<Notification> findByRecipientIdAndStatus(String recipientId, NotificationStatus status);

    long countByRecipientIdAndStatus(String recipientId, NotificationStatus status);
}
