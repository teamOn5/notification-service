package com.teamon5.livepick.notification.presentation.dto;

import com.teamon5.livepick.notification.domain.enums.ChannelType;
import com.teamon5.livepick.notification.domain.enums.NotificationType;
import com.teamon5.livepick.notification.domain.model.NotificationTemplate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.UUID;

public record NotificationTemplateListItemResponse(
    UUID templateId,
    NotificationType notificationType,
    ChannelType channelType,
    String titleTemplate,
    String contentTemplate,
    boolean isActive,
    OffsetDateTime updatedAt) {

  private static final ZoneId SERVICE_ZONE = ZoneId.of("Asia/Seoul");

  public static NotificationTemplateListItemResponse from(NotificationTemplate template) {
    return new NotificationTemplateListItemResponse(
        template.getTemplateUuid(),
        template.getNotificationType(),
        template.getChannelType(),
        template.getTitleTemplate(),
        template.getContentTemplate(),
        template.isActive(),
        template.getUpdatedAt().atZone(SERVICE_ZONE).toOffsetDateTime());
  }
}
