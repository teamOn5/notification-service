package com.teamon5.livepick.notification.infrastructure.messaging;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import com.msa.common.event.EventEnvelope;
import com.msa.common.event.EventJson;
import com.msa.common.event.EventPayload;
import com.msa.common.event.coupon.CouponExpiringEvent;
import com.teamon5.livepick.notification.application.facade.NotificationDispatchFacade;
import com.teamon5.livepick.notification.domain.enums.NotificationType;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class CouponEventConsumerTest {

  private final NotificationDispatchFacade dispatchFacade = mock(NotificationDispatchFacade.class);
  private final CouponEventConsumer consumer = new CouponEventConsumer(dispatchFacade);

  @Test
  void 쿠폰_만료_임박_이벤트는_보유_회원에게_쿠폰_이름과_함께_알림을_보낸다() {
    UUID userUuid = UUID.randomUUID();
    String json = toJson(new CouponExpiringEvent(UUID.randomUUID(), UUID.randomUUID(),
        UUID.randomUUID(), UUID.randomUUID(), userUuid, "신규 쿠폰", 0L,
        LocalDateTime.now().plusDays(1)));

    consumer.consume(json);

    verify(dispatchFacade).dispatch(eq(NotificationType.COUPON_EXPIRING), eq(List.of(userUuid)),
        any(UUID.class), eq(Map.of("couponName", "신규 쿠폰")));
  }

  private static String toJson(EventPayload payload) {
    return EventJson.toJson(EventEnvelope.of(payload));
  }
}
