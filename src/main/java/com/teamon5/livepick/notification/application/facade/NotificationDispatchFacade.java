package com.teamon5.livepick.notification.application.facade;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.notification.application.dto.NotificationSendCommand;
import com.teamon5.livepick.notification.application.service.NotificationSendService;
import com.teamon5.livepick.notification.application.service.NotificationTemplateService;
import com.teamon5.livepick.notification.application.service.NotificationTokenService;
import com.teamon5.livepick.notification.domain.enums.NotificationType;
import com.teamon5.livepick.notification.domain.model.NotificationTemplate;
import com.teamon5.livepick.notification.domain.model.NotificationToken;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationDispatchFacade {

  private final NotificationTemplateService notificationTemplateService;
  private final NotificationTokenService notificationTokenService;
  private final NotificationSendService notificationSendService;

  public void dispatch(
      NotificationType notificationType,
      Collection<UUID> recipientIds,
      UUID sourceEventId,
      Map<String, String> variables) {
    List<UUID> recipients = recipientIds.stream().distinct().toList();
    if (recipients.isEmpty()) {
      return;
    }
    NotificationTemplate template = findActiveTemplate(notificationType, sourceEventId);
    if (template == null) {
      return;
    }
    Map<UUID, List<NotificationToken>> tokensByUser =
        notificationTokenService.getActivePushTokens(recipients).stream()
            .collect(Collectors.groupingBy(NotificationToken::getUserId));
    for (UUID recipientId : recipients) {
      sendTo(template, recipientId, sourceEventId, variables,
          tokensByUser.getOrDefault(recipientId, List.of()));
    }
  }

  private NotificationTemplate findActiveTemplate(
      NotificationType notificationType, UUID sourceEventId) {
    try {
      return notificationTemplateService.findActivePushTemplate(notificationType);
    } catch (BusinessException e) {
      log.info("활성 PUSH 템플릿이 없어 알림을 건너뜁니다. type={}, eventId={}",
          notificationType, sourceEventId);
      return null;
    }
  }

  private void sendTo(
      NotificationTemplate template,
      UUID recipientId,
      UUID sourceEventId,
      Map<String, String> variables,
      List<NotificationToken> tokens) {
    try {
      notificationSendService.send(
          new NotificationSendCommand(template, recipientId, sourceEventId, variables, tokens));
    } catch (BusinessException e) {
      log.warn("알림 발송을 건너뜁니다. type={}, recipientId={}, reason={}",
          template.getNotificationType(), recipientId, e.getMessage());
    }
  }
}
