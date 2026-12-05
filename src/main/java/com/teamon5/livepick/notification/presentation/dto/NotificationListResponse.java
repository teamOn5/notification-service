package com.teamon5.livepick.notification.presentation.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.teamon5.livepick.notification.application.dto.NotificationListResult;
import java.util.List;

public record NotificationListResponse(
    @JsonProperty("notifications") List<NotificationResponse> notifications,
    @JsonProperty("unread_count") long unreadCount,
    @JsonProperty("next_cursor") String nextCursor,
    @JsonProperty("has_next") boolean hasNext) {

  public static NotificationListResponse from(NotificationListResult result) {
    return new NotificationListResponse(
        result.notifications().content().stream().map(NotificationResponse::from).toList(),
        result.unreadCount(),
        result.notifications().nextCursor(),
        result.notifications().hasNext());
  }
}
