package com.teamon5.livepick.notification.presentation.dto;

import com.fasterxml.jackson.annotation.JsonRawValue;
import com.teamon5.livepick.notification.domain.model.Notification;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.UUID;

public record NotificationResponse(
    UUID notificationId,
    String notificationType,
    String category,
    String title,
    String content,
    String targetLink,
    @JsonRawValue String payload,
    boolean isRead,
    OffsetDateTime readAt,
    OffsetDateTime createdAt) {

  private static final ZoneId SERVICE_ZONE = ZoneId.of("Asia/Seoul");

  public static NotificationResponse from(Notification notification) {
    return new NotificationResponse(
        notification.getNotificationUuid(),
        notification.getNotificationType().name(),
        notification.getCategory().name(),
        notification.getTitle(),
        notification.getContent(),
        notification.getTargetLink(),
        notification.getPayload(),
        notification.isRead(),
        toOffset(notification.getReadAt()),
        toOffset(notification.getCreatedAt()));
  }

  private static OffsetDateTime toOffset(LocalDateTime time) {
    return time == null ? null : time.atZone(SERVICE_ZONE).toOffsetDateTime();
  }
}
