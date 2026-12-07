package com.teamon5.livepick.notification.infrastructure.mysql.mapper;

import com.teamon5.livepick.notification.domain.model.NotificationTemplate;
import com.teamon5.livepick.notification.infrastructure.mysql.entity.NotificationTemplateEntity;

public final class NotificationTemplateEntityMapper {

  private NotificationTemplateEntityMapper() {}

  public static NotificationTemplateEntity toEntity(NotificationTemplate template) {
    return new NotificationTemplateEntity(
        template.getId(),
        template.getTemplateUuid(),
        template.getNotificationType(),
        template.getChannelType(),
        template.getTitleTemplate(),
        template.getContentTemplate(),
        template.isActive(),
        template.getCreatedAt(),
        template.getUpdatedAt());
  }

  public static NotificationTemplate toDomain(NotificationTemplateEntity entity) {
    return NotificationTemplate.restore(
        entity.getId(),
        entity.getTemplateUuid(),
        entity.getNotificationType(),
        entity.getChannelType(),
        entity.getTitleTemplate(),
        entity.getContentTemplate(),
        entity.isActive(),
        entity.getCreatedAt(),
        entity.getUpdatedAt());
  }
}
