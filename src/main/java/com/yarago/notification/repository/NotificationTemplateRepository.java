package com.yarago.notification.repository;

import com.yarago.notification.entity.NotificationTemplate;
import com.yarago.notification.enums.NotificationType;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NotificationTemplateRepository extends CrudRepository<NotificationTemplate, String> {

    Optional<NotificationTemplate> findByTemplateCode(String templateCode);

    List<NotificationTemplate> findByTemplateType(NotificationType templateType);

    List<NotificationTemplate> findByIsActive(Boolean isActive);

    List<NotificationTemplate> findByTemplateTypeAndIsActive(NotificationType templateType, Boolean isActive);

    boolean existsByTemplateCode(String templateCode);
}
