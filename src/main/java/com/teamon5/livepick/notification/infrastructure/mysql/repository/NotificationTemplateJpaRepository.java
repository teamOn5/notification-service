package com.teamon5.livepick.notification.infrastructure.mysql.repository;

import com.teamon5.livepick.notification.domain.enums.ChannelType;
import com.teamon5.livepick.notification.domain.enums.NotificationType;
import com.teamon5.livepick.notification.infrastructure.mysql.entity.NotificationTemplateEntity;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface NotificationTemplateJpaRepository
    extends JpaRepository<NotificationTemplateEntity, Long>,
        JpaSpecificationExecutor<NotificationTemplateEntity> {

  Optional<NotificationTemplateEntity> findByTemplateUuid(UUID templateUuid);

  Optional<NotificationTemplateEntity> findByNotificationTypeAndChannelTypeAndActiveTrue(
      NotificationType notificationType, ChannelType channelType);
}
