package com.teamon5.livepick.notification.infrastructure.mysql.mapper;

import com.teamon5.livepick.notification.domain.model.NotificationToken;
import com.teamon5.livepick.notification.infrastructure.mysql.entity.NotificationTokenEntity;

public final class NotificationTokenEntityMapper {

  private NotificationTokenEntityMapper() {}

  public static NotificationTokenEntity toEntity(NotificationToken token) {
    return new NotificationTokenEntity(
        token.getId(),
        token.getUuid(),
        token.getUserId(),
        token.getChannelType(),
        token.getToken(),
        token.getDeviceName(),
        token.getStatus(),
        token.getFailureCount(),
        token.getFailureReason(),
        token.getLastUsedAt(),
        token.getCreatedAt(),
        token.getUpdatedAt());
  }

  public static NotificationToken toDomain(NotificationTokenEntity entity) {
    return NotificationToken.restore(
        entity.getId(),
        entity.getUuid(),
        entity.getUserId(),
        entity.getChannelType(),
        entity.getToken(),
        entity.getDeviceName(),
        entity.getStatus(),
        entity.getFailureCount(),
        entity.getFailureReason(),
        entity.getLastUsedAt(),
        entity.getCreatedAt(),
        entity.getUpdatedAt());
  }
}
