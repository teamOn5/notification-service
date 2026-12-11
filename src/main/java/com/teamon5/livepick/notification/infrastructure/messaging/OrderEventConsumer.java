package com.teamon5.livepick.notification.infrastructure.messaging;

import com.msa.common.core.error.BusinessException;
import com.msa.common.event.EventJson;
import com.msa.common.event.EventTopics;
import com.msa.common.event.order.OrderCanceledEvent;
import com.msa.common.event.order.OrderCreatedEvent;
import com.msa.common.event.order.OrderDeliveryUpdatedEvent;
import com.msa.common.event.order.OrderEventType;
import com.msa.common.event.order.OrderPaidEvent;
import com.teamon5.livepick.notification.application.facade.NotificationDispatchFacade;
import com.teamon5.livepick.notification.domain.enums.NotificationType;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderEventConsumer {

  private final NotificationDispatchFacade notificationDispatchFacade;

  @KafkaListener(topics = EventTopics.ORDER_EVENTS)
  public void consume(String json) {
    String eventType = EventJson.readEventType(json);
    try {
      switch (eventType) {
        case OrderEventType.CREATED -> handleCreated(json);
        case OrderEventType.PAID -> handlePaid(json);
        case OrderEventType.CANCELED -> handleCanceled(json);
        case OrderEventType.DELIVERY_UPDATED -> handleDeliveryUpdated(json);
        default -> {
        }
      }
    } catch (BusinessException e) {
      log.warn("주문 알림 처리에 실패했습니다. eventType={}, reason={}", eventType, e.getMessage());
    }
  }

  private void handleCreated(String json) {
    OrderCreatedEvent event = EventJson.fromJson(json, OrderCreatedEvent.class).payload();
    dispatch(NotificationType.ORDER_COMPLETED, event.accountUuid(), json,
        Collections.singletonMap("orderNumber", event.orderNumber()));
  }

  private void handlePaid(String json) {
    OrderPaidEvent event = EventJson.fromJson(json, OrderPaidEvent.class).payload();
    dispatch(NotificationType.PAYMENT_COMPLETED, event.accountUuid(), json,
        Collections.singletonMap("orderNumber", event.orderNumber()));
  }

  private void handleCanceled(String json) {
    OrderCanceledEvent event = EventJson.fromJson(json, OrderCanceledEvent.class).payload();
    Map<String, String> variables = Collections.singletonMap("orderNumber", event.orderNumber());
    dispatch(NotificationType.ORDER_CANCELED, event.accountUuid(), json, variables);
    if (event.wasPaid()) {
      dispatch(NotificationType.PAYMENT_CANCELED, event.accountUuid(), json, variables);
    }
  }

  private void handleDeliveryUpdated(String json) {
    OrderDeliveryUpdatedEvent event =
        EventJson.fromJson(json, OrderDeliveryUpdatedEvent.class).payload();
    dispatch(NotificationType.ORDER_DELIVERED, event.accountUuid(), json,
        Collections.singletonMap("deliveryStatus", event.deliveryStatus()));
  }

  private void dispatch(NotificationType notificationType, String accountUuid, String json,
      Map<String, String> variables) {
    notificationDispatchFacade.dispatch(
        notificationType,
        List.of(UUID.fromString(accountUuid)),
        NotificationSourceIds.of(json, notificationType),
        variables);
  }
}
