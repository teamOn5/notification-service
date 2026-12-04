package com.teamon5.livepick.notification.domain.model;

import static com.teamon5.livepick.notification.domain.exception.NotificationErrorCode.INVALID_NOTIFICATION_TEMPLATE;

import com.teamon5.livepick.notification.domain.enums.ChannelType;
import com.teamon5.livepick.notification.domain.enums.NotificationType;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class NotificationTemplate {

  private static final int TITLE_TEMPLATE_MAX_LENGTH = 50;

  private final Long id;
  private final NotificationType notificationType;
  private final ChannelType channelType;
  private final String titleTemplate;
  private final String contentTemplate;
  private final boolean active;
  private final LocalDateTime createdAt;
  private final LocalDateTime updatedAt;

  public static NotificationTemplate create(
      NotificationType notificationType,
      ChannelType channelType,
      String titleTemplate,
      String contentTemplate) {
    ModelValidator.requireNonNull(
        notificationType, INVALID_NOTIFICATION_TEMPLATE, "notificationType");
    ModelValidator.requireNonNull(channelType, INVALID_NOTIFICATION_TEMPLATE, "channelType");
    ModelValidator.requireText(
        titleTemplate, TITLE_TEMPLATE_MAX_LENGTH, INVALID_NOTIFICATION_TEMPLATE, "titleTemplate");
    ModelValidator.requireNotBlank(
        contentTemplate, INVALID_NOTIFICATION_TEMPLATE, "contentTemplate");
    return new NotificationTemplate(
        null, notificationType, channelType, titleTemplate, contentTemplate, true, null, null);
  }

  public static NotificationTemplate restore(
      Long id,
      NotificationType notificationType,
      ChannelType channelType,
      String titleTemplate,
      String contentTemplate,
      boolean active,
      LocalDateTime createdAt,
      LocalDateTime updatedAt) {
    return new NotificationTemplate(
        id,
        notificationType,
        channelType,
        titleTemplate,
        contentTemplate,
        active,
        createdAt,
        updatedAt);
  }
}
