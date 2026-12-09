package com.teamon5.livepick.notification.infrastructure.messaging;

import com.msa.common.core.error.BusinessException;
import com.msa.common.core.error.CommonErrorCode;
import com.msa.common.event.EventEnvelope;
import com.msa.common.event.EventJson;
import com.msa.common.event.EventPayload;
import com.msa.common.event.coupon.CouponEventType;
import com.msa.common.event.coupon.CouponExpiringEvent;
import com.msa.common.event.live.LiveCanceledEvent;
import com.msa.common.event.live.LiveEventType;
import com.msa.common.event.live.LiveStartedEvent;
import com.msa.common.event.shop.ShopEventType;
import com.msa.common.event.shop.ShopSubscribedEvent;
import com.teamon5.livepick.notification.domain.enums.NotificationTestEventType;
import java.time.LocalDateTime;
import java.util.UUID;

final class NotificationTestEventMessages {

  static final String TOPIC = "notification.test.events";
  static final String SEND_HEADER = "notification-test-send";

  private NotificationTestEventMessages() {}

  static EventPayload sample(NotificationTestEventType eventType) {
    LocalDateTime now = LocalDateTime.now();
    UUID shopUuid = UUID.randomUUID();
    UUID userUuid = UUID.randomUUID();
    return switch (eventType) {
      case LIVE_STARTED -> new LiveStartedEvent(
          UUID.randomUUID(), shopUuid, "테스트 쇼핑몰", "테스트 라이브", null, null,
          now, now.plusHours(1));
      case LIVE_CANCELED -> new LiveCanceledEvent(
          UUID.randomUUID(), shopUuid, "테스트 라이브", now.plusHours(1), "TEST");
      case SHOP_SUBSCRIBED -> new ShopSubscribedEvent(shopUuid, userUuid, now);
      case COUPON_EXPIRING -> new CouponExpiringEvent(
          UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), shopUuid, userUuid,
          "테스트 쿠폰", 0L, now.plusDays(1));
    };
  }

  static NotificationTestEventType typeOf(String eventType) {
    return switch (eventType) {
      case LiveEventType.STARTED -> NotificationTestEventType.LIVE_STARTED;
      case LiveEventType.CANCELED -> NotificationTestEventType.LIVE_CANCELED;
      case ShopEventType.SUBSCRIBED -> NotificationTestEventType.SHOP_SUBSCRIBED;
      case CouponEventType.EXPIRING -> NotificationTestEventType.COUPON_EXPIRING;
      default -> throw new BusinessException(
          CommonErrorCode.INVALID_INPUT, "테스트 이벤트가 아닙니다: " + eventType);
    };
  }

  static EventPayload decode(String json, NotificationTestEventType eventType) {
    return switch (eventType) {
      case LIVE_STARTED -> EventJson.fromJson(json, LiveStartedEvent.class).payload();
      case LIVE_CANCELED -> EventJson.fromJson(json, LiveCanceledEvent.class).payload();
      case SHOP_SUBSCRIBED -> EventJson.fromJson(json, ShopSubscribedEvent.class).payload();
      case COUPON_EXPIRING -> EventJson.fromJson(json, CouponExpiringEvent.class).payload();
    };
  }

  static EventEnvelope<EventPayload> envelope(NotificationTestEventType eventType) {
    return EventEnvelope.of(sample(eventType));
  }
}
