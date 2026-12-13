package com.teamon5.livepick.notification.infrastructure.messaging;

import com.msa.common.event.EventJson;
import com.teamon5.livepick.notification.domain.enums.NotificationType;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

// 한 이벤트에서 알림 타입이 여러 개 나올 수 있어서(예: 결제한 주문 취소) 같은 수신자에게 중복 저장되지 않도록 타입마다 ID를 나눈다.
final class NotificationSourceIds {

  private NotificationSourceIds() {}

  static UUID of(String json, NotificationType notificationType) {
    String eventId = EventJson.readEventId(json);
    return UUID.nameUUIDFromBytes(
        (eventId + ":" + notificationType.name()).getBytes(StandardCharsets.UTF_8));
  }
}
