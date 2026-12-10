package com.teamon5.livepick.notification.domain.enums;

public enum NotificationType {
  PAYMENT_COMPLETED,
  PAYMENT_CANCELED,
  ORDER_COMPLETED,
  ORDER_CANCELED,
  ORDER_DELIVERED,
  COUPON_EXPIRING,
  LIVE_CREATED,
  LIVE_UPDATED,
  LIVE_STARTED,
  LIVE_CANCELED,
  LIVE_START_SCHEDULED,
  INQUIRY_CREATED,
  INQUIRY_UPDATED,
  INQUIRY_ANSWERED,
  SHOP_SUBSCRIBED;

  public NotificationCategory category() {
    return switch (this) {
      case PAYMENT_COMPLETED, PAYMENT_CANCELED -> NotificationCategory.PAYMENT;
      case ORDER_COMPLETED, ORDER_CANCELED -> NotificationCategory.ORDER;
      case ORDER_DELIVERED -> NotificationCategory.DELIVERY;
      case COUPON_EXPIRING -> NotificationCategory.BENEFIT_COUPON;
      case LIVE_CREATED, LIVE_UPDATED, LIVE_STARTED, LIVE_CANCELED, LIVE_START_SCHEDULED ->
          NotificationCategory.LIVE;
      case INQUIRY_CREATED, INQUIRY_UPDATED, INQUIRY_ANSWERED -> NotificationCategory.INQUIRY;
      case SHOP_SUBSCRIBED -> NotificationCategory.SHOP;
    };
  }
}
