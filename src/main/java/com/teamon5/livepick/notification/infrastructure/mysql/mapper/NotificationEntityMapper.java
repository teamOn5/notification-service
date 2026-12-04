package com.teamon5.livepick.notification.infrastructure.mysql.mapper;

import com.teamon5.livepick.notification.domain.model.Notification;
import com.teamon5.livepick.notification.infrastructure.mysql.entity.NotificationEntity;

public final class NotificationEntityMapper {

  private NotificationEntityMapper() {}

  public static NotificationEntity toEntity(Notification notification) {
    return new NotificationEntity(
        notification.getId(),
        notification.getNotificationUuid(),
        notification.getRecipientId(),
        notification.getSourceEventId(),
        notification.getTemplateId(),
        notification.getNotificationType(),
        notification.getCategory(),
        notification.isMarketing(),
        notification.getTitle(),
        notification.getContent(),
        notification.getPayload(),
        notification.getTargetLink(),
        notification.isRead(),
        notification.getReadAt(),
        notification.getCreatedAt(),
        notification.getDeletedAt());
  }

  public static Notification toDomain(NotificationEntity entity) {
    return Notification.restore(
        entity.getId(),
        entity.getNotificationUuid(),
        entity.getRecipientId(),
        entity.getSourceEventId(),
        entity.getTemplateId(),
        entity.getNotificationType(),
        entity.getCategory(),
        entity.isMarketing(),
        entity.getTitle(),
        entity.getContent(),
        entity.getPayload(),
        entity.getTargetLink(),
        entity.isRead(),
        entity.getReadAt(),
        entity.getCreatedAt(),
        entity.getDeletedAt());
  }
}
