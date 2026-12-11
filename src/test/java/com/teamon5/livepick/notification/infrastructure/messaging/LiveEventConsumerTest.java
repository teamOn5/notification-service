package com.teamon5.livepick.notification.infrastructure.messaging;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import com.msa.common.core.error.BusinessException;
import com.msa.common.core.error.CommonErrorCode;
import com.msa.common.event.EventEnvelope;
import com.msa.common.event.EventJson;
import com.msa.common.event.EventPayload;
import com.msa.common.event.live.LiveCanceledEvent;
import com.msa.common.event.live.LiveCreatedEvent;
import com.msa.common.event.live.LiveEnteredEvent;
import com.msa.common.event.live.LiveStartScheduledEvent;
import com.msa.common.event.live.LiveStartedEvent;
import com.teamon5.livepick.notification.application.client.LiveReservationClient;
import com.teamon5.livepick.notification.application.client.ShopSubscriberClient;
import com.teamon5.livepick.notification.application.facade.NotificationDispatchFacade;
import com.teamon5.livepick.notification.domain.enums.NotificationType;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class LiveEventConsumerTest {

  private final ShopSubscriberClient shopSubscriberClient = mock(ShopSubscriberClient.class);
  private final LiveReservationClient liveReservationClient = mock(LiveReservationClient.class);
  private final NotificationDispatchFacade dispatchFacade =
      mock(NotificationDispatchFacade.class);
  private final LiveEventConsumer consumer = new LiveEventConsumer(
      shopSubscriberClient, liveReservationClient, dispatchFacade);

  @Test
  void 라이브_생성_이벤트는_쇼핑몰_구독자에게_알림을_보낸다() {
    UUID shopUuid = UUID.randomUUID();
    List<UUID> subscribers = List.of(UUID.randomUUID());
    given(shopSubscriberClient.findSubscriberUserIds(shopUuid)).willReturn(subscribers);
    String json = toJson(new LiveCreatedEvent(UUID.randomUUID(), shopUuid, UUID.randomUUID(),
        "라이브 제목", null, null, null, LocalDateTime.now(), LocalDateTime.now(),
        List.of(), List.of(), List.of()));

    consumer.consume(json);

    verify(dispatchFacade).dispatch(eq(NotificationType.LIVE_CREATED), eq(subscribers),
        any(UUID.class), anyMap());
  }

  @Test
  void 라이브_시작_이벤트는_예약자에게_알림을_보낸다() {
    UUID liveUuid = UUID.randomUUID();
    List<UUID> reservers = List.of(UUID.randomUUID());
    given(liveReservationClient.findReservedUserIds(liveUuid)).willReturn(reservers);
    String json = toJson(new LiveStartedEvent(liveUuid, UUID.randomUUID(), "샵", "라이브 제목",
        null, null, LocalDateTime.now(), LocalDateTime.now()));

    consumer.consume(json);

    verify(dispatchFacade).dispatch(eq(NotificationType.LIVE_STARTED), eq(reservers),
        any(UUID.class), anyMap());
  }

  @Test
  void 라이브_예정_이벤트는_생성자에게_알림을_보낸다() {
    UUID sellerUuid = UUID.randomUUID();
    String json = toJson(new LiveStartScheduledEvent(UUID.randomUUID(), UUID.randomUUID(),
        sellerUuid, "라이브 제목", LocalDateTime.now(), LocalDateTime.now()));

    consumer.consume(json);

    verify(dispatchFacade).dispatch(eq(NotificationType.LIVE_START_SCHEDULED),
        eq(List.of(sellerUuid)), any(UUID.class), anyMap());
  }

  @Test
  void 라이브_취소_이벤트는_예약자에게_알림을_보낸다() {
    UUID liveUuid = UUID.randomUUID();
    List<UUID> reservers = List.of(UUID.randomUUID());
    given(liveReservationClient.findReservedUserIds(liveUuid)).willReturn(reservers);
    String json = toJson(new LiveCanceledEvent(liveUuid, UUID.randomUUID(), "라이브 제목",
        LocalDateTime.now(), "SELLER_CANCELED"));

    consumer.consume(json);

    verify(dispatchFacade).dispatch(eq(NotificationType.LIVE_CANCELED), eq(reservers),
        any(UUID.class), eq(Map.of("title", "라이브 취소",
            "content", "라이브 제목 라이브가 취소됐어요.")));
  }

  @Test
  void 알림과_무관한_라이브_이벤트는_처리하지_않는다() {
    String json = toJson(new LiveEnteredEvent(UUID.randomUUID(), UUID.randomUUID(),
        UUID.randomUUID(), "device"));

    consumer.consume(json);

    verifyNoInteractions(shopSubscriberClient, liveReservationClient, dispatchFacade);
  }

  @Test
  void 외부_서비스_조회가_실패하면_예외를_던지지_않는다() {
    UUID liveUuid = UUID.randomUUID();
    given(liveReservationClient.findReservedUserIds(liveUuid))
        .willThrow(new BusinessException(CommonErrorCode.EXTERNAL_SERVICE_ERROR));
    String json = toJson(new LiveStartedEvent(liveUuid, UUID.randomUUID(), "샵", "라이브 제목",
        null, null, LocalDateTime.now(), LocalDateTime.now()));

    assertThatCode(() -> consumer.consume(json)).doesNotThrowAnyException();
  }

  private static String toJson(EventPayload payload) {
    return EventJson.toJson(EventEnvelope.of(payload));
  }
}
