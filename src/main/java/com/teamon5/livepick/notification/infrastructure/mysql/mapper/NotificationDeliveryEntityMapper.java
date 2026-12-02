package com.teamon5.livepick.notification.infrastructure.mysql.mapper;

import com.teamon5.livepick.notification.domain.model.NotificationDelivery;
import com.teamon5.livepick.notification.infrastructure.mysql.entity.NotificationDeliveryEntity;

public final class NotificationDeliveryEntityMapper {

  private NotificationDeliveryEntityMapper() {}

  public static NotificationDeliveryEntity toEntity(NotificationDelivery delivery) {
    return new NotificationDeliveryEntity(
        delivery.getId(),
        delivery.getNotificationId(),
        delivery.getTokenId(),
        delivery.getChannelType(),
        delivery.getSentToken(),
        delivery.getStatus(),
        delivery.getAttemptCount(),
        delivery.getNextRetryAt(),
        delivery.getSentAt(),
        delivery.getFailureReason(),
        delivery.getCreatedAt());
  }

  public static NotificationDelivery toDomain(NotificationDeliveryEntity entity) {
    return NotificationDelivery.restore(
        entity.getId(),
        entity.getNotificationId(),
        entity.getTokenId(),
        entity.getChannelType(),
        entity.getSentToken(),
        entity.getStatus(),
        entity.getAttemptCount(),
        entity.getNextRetryAt(),
        entity.getSentAt(),
        entity.getFailureReason(),
        entity.getCreatedAt());
  }
}
