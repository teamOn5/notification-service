package com.teamon5.livepick.notification.infrastructure.messaging;

import com.msa.common.core.error.BusinessException;
import com.msa.common.event.EventJson;
import com.msa.common.event.EventTopics;
import com.msa.common.event.coupon.CouponEventType;
import com.msa.common.event.coupon.CouponExpiringEvent;
import com.teamon5.livepick.notification.application.facade.NotificationDispatchFacade;
import com.teamon5.livepick.notification.domain.enums.NotificationType;
import java.util.Collections;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class CouponEventConsumer {

  private final NotificationDispatchFacade notificationDispatchFacade;

  @KafkaListener(topics = EventTopics.COUPON_EVENTS)
  public void consume(String json) {
    String eventType = EventJson.readEventType(json);
    try {
      switch (eventType) {
        case CouponEventType.EXPIRING -> handleExpiring(json);
        default -> {
        }
      }
    } catch (BusinessException e) {
      log.warn("쿠폰 알림 처리에 실패했습니다. eventType={}, reason={}", eventType, e.getMessage());
    }
  }

  private void handleExpiring(String json) {
    CouponExpiringEvent event = EventJson.fromJson(json, CouponExpiringEvent.class).payload();
    NotificationType notificationType = NotificationType.COUPON_EXPIRING;
    notificationDispatchFacade.dispatch(
        notificationType,
        List.of(event.userUuid()),
        NotificationSourceIds.of(json, notificationType),
        Collections.singletonMap("couponName", event.couponName()));
  }
}
