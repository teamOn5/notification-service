package com.teamon5.livepick.notification.infrastructure.messaging;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.msa.common.event.EventEnvelope;
import com.msa.common.event.EventJson;
import com.msa.common.event.EventPayload;
import com.msa.common.event.order.OrderCanceledEvent;
import com.msa.common.event.order.OrderCreatedEvent;
import com.msa.common.event.order.OrderDeliveryUpdatedEvent;
import com.msa.common.event.order.OrderPaidEvent;
import com.teamon5.livepick.notification.application.facade.NotificationDispatchFacade;
import com.teamon5.livepick.notification.domain.enums.NotificationType;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class OrderEventConsumerTest {

  private final NotificationDispatchFacade dispatchFacade = mock(NotificationDispatchFacade.class);
  private final OrderEventConsumer consumer = new OrderEventConsumer(dispatchFacade);

  @Test
  void 주문_생성은_회원에게_주문_완료_알림을_보낸다() {
    UUID accountUuid = UUID.randomUUID();
    String json = toJson(new OrderCreatedEvent(UUID.randomUUID().toString(), "ORD-1",
        accountUuid.toString(), "APP", "상품", 1000L, 0L, 0L, 1000L, List.of(), List.of(),
        Instant.now()));

    consumer.consume(json);

    verify(dispatchFacade).dispatch(eq(NotificationType.ORDER_COMPLETED), eq(List.of(accountUuid)),
        any(UUID.class), eq(Map.of("orderNumber", "ORD-1")));
  }

  @Test
  void 결제_완료는_회원에게_결제_완료_알림을_보낸다() {
    UUID accountUuid = UUID.randomUUID();
    String json = toJson(new OrderPaidEvent(UUID.randomUUID().toString(), "ORD-2",
        accountUuid.toString(), "PAY-1", 1000L, List.of(), List.of(), Instant.now()));

    consumer.consume(json);

    verify(dispatchFacade).dispatch(eq(NotificationType.PAYMENT_COMPLETED),
        eq(List.of(accountUuid)), any(UUID.class), eq(Map.of("orderNumber", "ORD-2")));
  }

  @Test
  void 결제한_주문_취소는_주문_취소와_결제_취소_알림을_각각_보낸다() {
    UUID accountUuid = UUID.randomUUID();
    String json = toJson(canceledEvent(accountUuid, true));

    consumer.consume(json);

    verify(dispatchFacade).dispatch(eq(NotificationType.ORDER_CANCELED), eq(List.of(accountUuid)),
        any(UUID.class), anyMap());
    verify(dispatchFacade).dispatch(eq(NotificationType.PAYMENT_CANCELED), eq(List.of(accountUuid)),
        any(UUID.class), anyMap());
  }

  @Test
  void 결제하지_않은_주문_취소는_주문_취소_알림만_보낸다() {
    UUID accountUuid = UUID.randomUUID();
    String json = toJson(canceledEvent(accountUuid, false));

    consumer.consume(json);

    verify(dispatchFacade).dispatch(eq(NotificationType.ORDER_CANCELED), eq(List.of(accountUuid)),
        any(UUID.class), anyMap());
    verify(dispatchFacade, never()).dispatch(eq(NotificationType.PAYMENT_CANCELED), any(), any(),
        anyMap());
  }

  @Test
  void 배송_변경은_회원에게_배송_상태를_넘겨_알림을_보낸다() {
    UUID accountUuid = UUID.randomUUID();
    String json = toJson(new OrderDeliveryUpdatedEvent(UUID.randomUUID().toString(), "OS-1",
        "SHOP-1", accountUuid.toString(), "SHIPPING", "CJ", "123", List.of(), Instant.now()));

    consumer.consume(json);

    verify(dispatchFacade).dispatch(eq(NotificationType.ORDER_DELIVERED), eq(List.of(accountUuid)),
        any(UUID.class), eq(Map.of("deliveryStatus", "SHIPPING")));
  }

  private static OrderCanceledEvent canceledEvent(UUID accountUuid, boolean wasPaid) {
    return new OrderCanceledEvent(UUID.randomUUID().toString(), "ORD-3",
        accountUuid.toString(), "FULL", wasPaid, List.of(), List.of(), 1000L, "단순 변심",
        "REQ-1", Instant.now());
  }

  private static String toJson(EventPayload payload) {
    return EventJson.toJson(EventEnvelope.of(payload));
  }
}
