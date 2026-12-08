package com.teamon5.livepick.notification.presentation.dto;

import com.teamon5.livepick.notification.application.dto.NotificationReadAllResult;

public record NotificationReadAllResponse(int updatedCount, long unreadCount) {

  public static NotificationReadAllResponse from(NotificationReadAllResult result) {
    return new NotificationReadAllResponse(result.updatedCount(), result.unreadCount());
  }
}
