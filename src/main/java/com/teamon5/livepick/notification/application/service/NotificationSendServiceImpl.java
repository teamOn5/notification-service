package com.teamon5.livepick.notification.application.service;

import com.teamon5.livepick.notification.application.client.PushSender;
import com.teamon5.livepick.notification.application.dto.NotificationSendCommand;
import com.teamon5.livepick.notification.application.dto.NotificationSendResult;
import com.teamon5.livepick.notification.application.dto.PushSendResult;
import com.teamon5.livepick.notification.domain.enums.ChannelType;
import com.teamon5.livepick.notification.domain.model.Notification;
import com.teamon5.livepick.notification.domain.model.NotificationDelivery;
import com.teamon5.livepick.notification.domain.model.NotificationTemplate;
import com.teamon5.livepick.notification.domain.model.NotificationToken;
import com.teamon5.livepick.notification.infrastructure.mysql.mapper.NotificationDeliveryEntityMapper;
import com.teamon5.livepick.notification.infrastructure.mysql.mapper.NotificationEntityMapper;
import com.teamon5.livepick.notification.infrastructure.mysql.repository.NotificationDeliveryJpaRepository;
import com.teamon5.livepick.notification.infrastructure.mysql.repository.NotificationJpaRepository;
import java.time.LocalDateTime;
import java.time.ZoneId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NotificationSendServiceImpl implements NotificationSendService {

  private static final ZoneId SERVICE_ZONE = ZoneId.of("Asia/Seoul");
  private static final String EMPTY_PAYLOAD = "{}";

  private final NotificationJpaRepository notificationJpaRepository;
  private final NotificationDeliveryJpaRepository notificationDeliveryJpaRepository;
  private final PushSender pushSender;

  @Override
  public NotificationSendResult send(NotificationSendCommand command) {
    NotificationTemplate template = command.template();
    String title = template.renderTitle(command.variables());
    String content = template.renderContent(command.variables());
    Notification notification = saveNotification(command, title, content);

    int sentCount = 0;
    int failedCount = 0;
    for (NotificationToken token : command.tokens()) {
      NotificationDelivery delivery = saveDelivery(
          NotificationDelivery.create(
              notification.getId(), token.getId(), ChannelType.PUSH, token.getToken()));
      PushSendResult result = pushSender.send(token.getToken(), title, content);
      if (result.success()) {
        saveDelivery(delivery.sent(now()));
        sentCount++;
      } else {
        saveDelivery(delivery.failed(result.failureReason()));
        failedCount++;
      }
    }
    return new NotificationSendResult(command.tokens().size(), sentCount, failedCount);
  }

  private Notification saveNotification(NotificationSendCommand command, String title,
      String content) {
    NotificationTemplate template = command.template();
    Notification notification = Notification.create(
        command.recipientId(),
        command.sourceEventId(),
        template.getId(),
        template.getNotificationType(),
        template.getNotificationType().category(),
        false,
        title,
        content,
        EMPTY_PAYLOAD,
        null);
    return NotificationEntityMapper.toDomain(
        notificationJpaRepository.saveAndFlush(NotificationEntityMapper.toEntity(notification)));
  }

  private NotificationDelivery saveDelivery(NotificationDelivery delivery) {
    return NotificationDeliveryEntityMapper.toDomain(
        notificationDeliveryJpaRepository.saveAndFlush(
            NotificationDeliveryEntityMapper.toEntity(delivery)));
  }

  private LocalDateTime now() {
    return LocalDateTime.now(SERVICE_ZONE);
  }
}
