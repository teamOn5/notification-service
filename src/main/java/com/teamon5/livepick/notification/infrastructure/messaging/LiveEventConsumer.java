package com.teamon5.livepick.notification.infrastructure.messaging;

import com.msa.common.core.error.BusinessException;
import com.msa.common.event.EventJson;
import com.msa.common.event.EventTopics;
import com.msa.common.event.live.LiveCanceledEvent;
import com.msa.common.event.live.LiveCreatedEvent;
import com.msa.common.event.live.LiveEventType;
import com.msa.common.event.live.LiveStartScheduledEvent;
import com.msa.common.event.live.LiveStartedEvent;
import com.msa.common.event.live.LiveUpdatedEvent;
import com.teamon5.livepick.notification.application.client.LiveReservationClient;
import com.teamon5.livepick.notification.application.client.ShopSubscriberClient;
import com.teamon5.livepick.notification.application.facade.NotificationDispatchFacade;
import com.teamon5.livepick.notification.domain.enums.NotificationType;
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
public class LiveEventConsumer {

  private final ShopSubscriberClient shopSubscriberClient;
  private final LiveReservationClient liveReservationClient;
  private final NotificationDispatchFacade notificationDispatchFacade;

  @KafkaListener(topics = EventTopics.LIVE_EVENTS)
  public void consume(String json) {
    String eventType = EventJson.readEventType(json);
    try {
      switch (eventType) {
        case LiveEventType.CREATED -> handleCreated(json);
        case LiveEventType.STARTED -> handleStarted(json);
        case LiveEventType.START_SCHEDULED -> handleStartScheduled(json);
        case LiveEventType.UPDATED -> handleUpdated(json);
        case LiveEventType.CANCELED -> handleCanceled(json);
        default -> {
        }
      }
    } catch (BusinessException e) {
      log.warn("라이브 알림 처리에 실패했습니다. eventType={}, reason={}", eventType, e.getMessage());
    }
  }

  private void handleCreated(String json) {
    LiveCreatedEvent event = EventJson.fromJson(json, LiveCreatedEvent.class).payload();
    List<UUID> recipients = shopSubscriberClient.findSubscriberUserIds(event.shopUuid());
    dispatch(NotificationType.LIVE_CREATED, recipients, json,
        "새 라이브 예정", event.title() + " 라이브가 등록됐어요.");
  }

  private void handleStarted(String json) {
    LiveStartedEvent event = EventJson.fromJson(json, LiveStartedEvent.class).payload();
    List<UUID> recipients = liveReservationClient.findReservedUserIds(event.liveUuid());
    dispatch(NotificationType.LIVE_STARTED, recipients, json,
        "라이브 시작", event.title() + " 라이브가 시작됐어요.");
  }

  private void handleStartScheduled(String json) {
    LiveStartScheduledEvent event =
        EventJson.fromJson(json, LiveStartScheduledEvent.class).payload();
    dispatch(NotificationType.LIVE_START_SCHEDULED, List.of(event.sellerUuid()), json,
        "라이브 예정 시간이 다가왔어요", event.title() + " 라이브 시작 시간이 다가왔어요.");
  }

  private void handleUpdated(String json) {
    LiveUpdatedEvent event = EventJson.fromJson(json, LiveUpdatedEvent.class).payload();
    List<UUID> recipients = liveReservationClient.findReservedUserIds(event.liveUuid());
    dispatch(NotificationType.LIVE_UPDATED, recipients, json,
        "라이브 정보가 변경됐어요", event.title() + " 라이브 정보가 수정됐어요.");
  }

  private void handleCanceled(String json) {
    LiveCanceledEvent event = EventJson.fromJson(json, LiveCanceledEvent.class).payload();
    List<UUID> recipients = liveReservationClient.findReservedUserIds(event.liveUuid());
    dispatch(NotificationType.LIVE_CANCELED, recipients, json,
        "라이브 취소", event.title() + " 라이브가 취소됐어요.");
  }

  private void dispatch(NotificationType notificationType, List<UUID> recipients, String json,
      String title, String content) {
    notificationDispatchFacade.dispatch(
        notificationType,
        recipients,
        UUID.fromString(EventJson.readEventId(json)),
        Map.of("title", title, "content", content));
  }
}
