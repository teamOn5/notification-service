package com.teamon5.livepick.notification.presentation.dto;

import com.teamon5.livepick.notification.application.dto.NotificationReadResult;
import com.teamon5.livepick.notification.domain.model.Notification;
import java.time.OffsetDateTime;
import java.util.UUID;

public record NotificationReadResponse(
    UUID notificationId,
    boolean isRead,
    OffsetDateTime readAt,
    long unreadCount) {

  public static NotificationReadResponse from(NotificationReadResult result) {
    Notification notification = result.notification();
    return new NotificationReadResponse(
        notification.getNotificationUuid(),
        notification.isRead(),
        NotificationResponse.toOffset(notification.getReadAt()),
        result.unreadCount());
  }
}
