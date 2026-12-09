package com.teamon5.livepick.notification.infrastructure.messaging;

import com.msa.common.core.error.BusinessException;
import com.msa.common.event.EventJson;
import com.teamon5.livepick.notification.application.dto.NotificationTestSendCommand;
import com.teamon5.livepick.notification.application.dto.NotificationTestSendResult;
import com.teamon5.livepick.notification.application.facade.NotificationTestFacade;
import com.teamon5.livepick.notification.domain.enums.NotificationTestEventType;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.header.Header;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationTestEventConsumer {

  private final NotificationTestFacade notificationTestFacade;
  private final ObjectMapper objectMapper;

  @KafkaListener(topics = NotificationTestEventMessages.TOPIC)
  public void consume(ConsumerRecord<String, String> record) {
    String json = record.value();
    Header sendHeader = record.headers().lastHeader(NotificationTestEventMessages.SEND_HEADER);
    if (sendHeader == null) {
      log.warn("알림 테스트 이벤트에 발송 대상 헤더가 없어 건너뜁니다. offset={}", record.offset());
      return;
    }
    try {
      NotificationTestEventType eventType =
          NotificationTestEventMessages.typeOf(EventJson.readEventType(json));
      NotificationTestEventMessages.decode(json, eventType);
      NotificationTestSendCommand command =
          objectMapper.readValue(sendHeader.value(), NotificationTestSendCommand.class);
      NotificationTestSendResult result = notificationTestFacade.sendTestEvent(
          eventType, UUID.fromString(EventJson.readEventId(json)), command);
      log.info("알림 테스트 이벤트 발송 완료. eventType={}, sent={}, failed={}",
          eventType, result.sentCount(), result.failedCount());
    } catch (BusinessException | JacksonException e) {
      log.warn("알림 테스트 이벤트 발송 실패. offset={}, reason={}", record.offset(), e.getMessage());
    }
  }
}
