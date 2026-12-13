package com.teamon5.livepick.notification.infrastructure.messaging;

import com.msa.common.event.EventEnvelope;
import com.msa.common.event.EventJson;
import com.msa.common.event.EventPayload;
import com.teamon5.livepick.notification.application.client.NotificationTestEventPublisher;
import com.teamon5.livepick.notification.application.dto.NotificationTestSendCommand;
import com.teamon5.livepick.notification.domain.enums.NotificationTestEventType;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
public class NotificationTestEventPublisherImpl implements NotificationTestEventPublisher {

  private final KafkaTemplate<String, String> kafkaTemplate;
  private final ObjectMapper objectMapper;

  @Override
  public String publish(NotificationTestEventType eventType, NotificationTestSendCommand command) {
    EventEnvelope<EventPayload> envelope = NotificationTestEventMessages.envelope(eventType);
    ProducerRecord<String, String> record = new ProducerRecord<>(
        NotificationTestEventMessages.TOPIC, envelope.kafkaKey(), EventJson.toJson(envelope));
    record.headers().add(
        NotificationTestEventMessages.SEND_HEADER,
        objectMapper.writeValueAsBytes(command));
    kafkaTemplate.send(record).join();
    return envelope.eventId();
  }
}
