package com.teamon5.livepick.notification.presentation.dto;

import com.teamon5.livepick.notification.domain.enums.ChannelType;
import com.teamon5.livepick.notification.domain.enums.NotificationType;
import com.teamon5.livepick.notification.domain.model.NotificationTemplate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.UUID;

public record NotificationTemplateResponse(
    UUID templateId,
    NotificationType notificationType,
    ChannelType channelType,
    boolean isActive,
    OffsetDateTime createdAt) {

  private static final ZoneId SERVICE_ZONE = ZoneId.of("Asia/Seoul");

  public static NotificationTemplateResponse from(NotificationTemplate template) {
    return new NotificationTemplateResponse(
        template.getTemplateUuid(),
        template.getNotificationType(),
        template.getChannelType(),
        template.isActive(),
        template.getCreatedAt().atZone(SERVICE_ZONE).toOffsetDateTime());
  }
}
