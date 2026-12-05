package com.teamon5.livepick.notification.presentation.dto;

import com.teamon5.livepick.notification.application.dto.NotificationListResult;
import java.util.List;

public record NotificationListResponse(
    List<NotificationResponse> notifications,
    long unreadCount,
    String nextCursor,
    boolean hasNext) {

  public static NotificationListResponse from(NotificationListResult result) {
    return new NotificationListResponse(
        result.notifications().content().stream().map(NotificationResponse::from).toList(),
        result.unreadCount(),
        result.notifications().nextCursor(),
        result.notifications().hasNext());
  }
}
