package com.teamon5.livepick.notification.domain.enums;

public enum NotificationTestEventType {
  LIVE_STARTED(NotificationType.LIVE_STARTED),
  LIVE_CANCELED(NotificationType.LIVE_CANCELED),
  SHOP_SUBSCRIBED(NotificationType.SHOP_SUBSCRIBED),
  COUPON_EXPIRING(NotificationType.COUPON_EXPIRING);

  private final NotificationType notificationType;

  NotificationTestEventType(NotificationType notificationType) {
    this.notificationType = notificationType;
  }

  public NotificationType notificationType() {
    return notificationType;
  }
}
