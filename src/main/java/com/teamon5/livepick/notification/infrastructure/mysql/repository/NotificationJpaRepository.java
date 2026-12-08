package com.teamon5.livepick.notification.infrastructure.mysql.repository;

import com.teamon5.livepick.notification.infrastructure.mysql.entity.NotificationEntity;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface NotificationJpaRepository
    extends JpaRepository<NotificationEntity, Long>, JpaSpecificationExecutor<NotificationEntity> {

  long countByRecipientIdAndReadFalseAndDeletedAtIsNullAndCreatedAtGreaterThanEqual(
      UUID recipientId, LocalDateTime since);

  Optional<NotificationEntity> findByNotificationUuidAndRecipientIdAndDeletedAtIsNull(
      UUID notificationUuid, UUID recipientId);
}
