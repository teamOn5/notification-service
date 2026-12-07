package com.teamon5.livepick.notification.presentation.dto;

import com.teamon5.livepick.notification.domain.enums.ChannelType;
import com.teamon5.livepick.notification.domain.enums.TokenStatus;
import com.teamon5.livepick.notification.domain.model.NotificationToken;
import java.time.OffsetDateTime;
import java.time.ZoneId;

public record NotificationTokenResponse(
    ChannelType channelType,
    TokenStatus status,
    OffsetDateTime updatedAt) {

  private static final ZoneId SERVICE_ZONE = ZoneId.of("Asia/Seoul");

  public static NotificationTokenResponse from(NotificationToken token) {
    return new NotificationTokenResponse(
        token.getChannelType(),
        token.getStatus(),
        token.getUpdatedAt().atZone(SERVICE_ZONE).toOffsetDateTime());
  }
}
