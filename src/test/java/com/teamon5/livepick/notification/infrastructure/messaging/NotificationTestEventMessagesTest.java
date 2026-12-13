package com.teamon5.livepick.notification.infrastructure.messaging;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.msa.common.core.error.BusinessException;
import com.msa.common.event.EventJson;
import com.msa.common.event.EventPayload;
import com.teamon5.livepick.notification.domain.enums.NotificationTestEventType;
import org.junit.jupiter.api.Test;

class NotificationTestEventMessagesTest {

  @Test
  void 샘플_이벤트를_JSON으로_보냈다가_읽으면_같은_종류로_판별된다() {
    for (NotificationTestEventType eventType : NotificationTestEventType.values()) {
      String json = EventJson.toJson(NotificationTestEventMessages.envelope(eventType));

      EventPayload payload = NotificationTestEventMessages.decode(json, eventType);

      assertThat(NotificationTestEventMessages.typeOf(EventJson.readEventType(json)))
          .isEqualTo(eventType);
      assertThat(payload.eventType()).isEqualTo(EventJson.readEventType(json));
    }
  }

  @Test
  void 알림_테스트_대상이_아닌_이벤트_타입이면_예외() {
    assertThatThrownBy(() -> NotificationTestEventMessages.typeOf("ShopCreated"))
        .isInstanceOf(BusinessException.class);
  }
}
