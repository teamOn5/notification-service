package com.teamon5.livepick.notification.application.facade;

import com.msa.common.core.error.BusinessException;
import com.msa.common.core.type.UserRole;
import com.teamon5.livepick.notification.application.client.NotificationTestEventPublisher;
import com.teamon5.livepick.notification.application.dto.NotificationSendCommand;
import com.teamon5.livepick.notification.application.dto.NotificationSendResult;
import com.teamon5.livepick.notification.application.dto.NotificationTestSendCommand;
import com.teamon5.livepick.notification.application.dto.NotificationTestSendResult;
import com.teamon5.livepick.notification.application.service.NotificationSendService;
import com.teamon5.livepick.notification.application.service.NotificationTemplateService;
import com.teamon5.livepick.notification.application.service.NotificationTokenService;
import com.teamon5.livepick.notification.domain.enums.NotificationTestEventType;
import com.teamon5.livepick.notification.domain.exception.NotificationErrorCode;
import com.teamon5.livepick.notification.domain.model.NotificationTemplate;
import com.teamon5.livepick.notification.domain.model.NotificationToken;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NotificationTestFacade {

  private final NotificationTemplateService notificationTemplateService;
  private final NotificationTokenService notificationTokenService;
  private final NotificationSendService notificationSendService;
  private final NotificationTestEventPublisher notificationTestEventPublisher;

  public NotificationTestSendResult sendByTemplate(
      String userRole, UUID templateUuid, NotificationTestSendCommand command) {
    requireAdmin(userRole);
    NotificationTemplate template = notificationTemplateService.findByUuid(templateUuid);
    template.requireActive();
    return sendToRecipients(template, UUID.randomUUID(), command);
  }

  public String publishEvent(
      String userRole, NotificationTestEventType eventType, NotificationTestSendCommand command) {
    requireAdmin(userRole);
    return notificationTestEventPublisher.publish(eventType, command);
  }

  public NotificationTestSendResult sendTestEvent(
      NotificationTestEventType eventType, UUID eventId, NotificationTestSendCommand command) {
    NotificationTemplate template =
        notificationTemplateService.findActivePushTemplate(eventType.notificationType());
    return sendToRecipients(template, eventId, command);
  }

  private NotificationTestSendResult sendToRecipients(
      NotificationTemplate template, UUID sourceEventId, NotificationTestSendCommand command) {
    List<UUID> recipients = command.recipientUserIds().stream().distinct().toList();
    Map<UUID, List<NotificationToken>> tokensByUser =
        notificationTokenService.getActivePushTokens(recipients).stream()
            .collect(Collectors.groupingBy(NotificationToken::getUserId));

    int tokenCount = 0;
    int sentCount = 0;
    int failedCount = 0;
    for (UUID recipientId : recipients) {
      List<NotificationToken> tokens = tokensByUser.getOrDefault(recipientId, List.of());
      NotificationSendResult result = notificationSendService.send(
          new NotificationSendCommand(
              template, recipientId, sourceEventId, command.variables(), tokens));
      tokenCount += result.tokenCount();
      sentCount += result.sentCount();
      failedCount += result.failedCount();
    }
    return new NotificationTestSendResult(recipients.size(), tokenCount, sentCount, failedCount);
  }

  private void requireAdmin(String userRole) {
    if (!UserRole.MANAGER.name().equals(userRole)) {
      throw new BusinessException(NotificationErrorCode.NOTIFICATION_ADMIN_FORBIDDEN);
    }
  }
}
