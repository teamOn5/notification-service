package com.teamon5.livepick.notification.domain.model;

import static com.teamon5.livepick.notification.domain.exception.NotificationErrorCode.INVALID_NOTIFICATION_TEMPLATE;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.notification.domain.enums.ChannelType;
import com.teamon5.livepick.notification.domain.enums.NotificationType;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class NotificationTemplate {

  private static final int TITLE_TEMPLATE_MAX_LENGTH = 50;

  private final Long id;
  private final UUID templateUuid;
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
      String contentTemplate,
      boolean active) {
    ModelValidator.requireNonNull(
        notificationType, INVALID_NOTIFICATION_TEMPLATE, "notificationType");
    ModelValidator.requireNonNull(channelType, INVALID_NOTIFICATION_TEMPLATE, "channelType");
    ModelValidator.requireText(
        titleTemplate, TITLE_TEMPLATE_MAX_LENGTH, INVALID_NOTIFICATION_TEMPLATE, "titleTemplate");
    ModelValidator.requireNotBlank(
        contentTemplate, INVALID_NOTIFICATION_TEMPLATE, "contentTemplate");
    ModelValidator.requireTemplateVariables(
        titleTemplate, INVALID_NOTIFICATION_TEMPLATE, "titleTemplate");
    ModelValidator.requireTemplateVariables(
        contentTemplate, INVALID_NOTIFICATION_TEMPLATE, "contentTemplate");
    return new NotificationTemplate(
        null,
        UUID.randomUUID(),
        notificationType,
        channelType,
        titleTemplate,
        contentTemplate,
        active,
        null,
        null);
  }

  public NotificationTemplate update(String titleTemplate, String contentTemplate, Boolean active) {
    if (titleTemplate == null && contentTemplate == null && active == null) {
      throw new BusinessException(
          INVALID_NOTIFICATION_TEMPLATE, "변경할 템플릿 항목이 없습니다.");
    }
    String nextTitle = this.titleTemplate;
    if (titleTemplate != null) {
      ModelValidator.requireText(
          titleTemplate, TITLE_TEMPLATE_MAX_LENGTH, INVALID_NOTIFICATION_TEMPLATE, "titleTemplate");
      ModelValidator.requireTemplateVariables(
          titleTemplate, INVALID_NOTIFICATION_TEMPLATE, "titleTemplate");
      nextTitle = titleTemplate;
    }
    String nextContent = this.contentTemplate;
    if (contentTemplate != null) {
      ModelValidator.requireNotBlank(
          contentTemplate, INVALID_NOTIFICATION_TEMPLATE, "contentTemplate");
      ModelValidator.requireTemplateVariables(
          contentTemplate, INVALID_NOTIFICATION_TEMPLATE, "contentTemplate");
      nextContent = contentTemplate;
    }
    return new NotificationTemplate(
        id,
        templateUuid,
        notificationType,
        channelType,
        nextTitle,
        nextContent,
        active == null ? this.active : active,
        createdAt,
        updatedAt);
  }

  public static NotificationTemplate restore(
      Long id,
      UUID templateUuid,
      NotificationType notificationType,
      ChannelType channelType,
      String titleTemplate,
      String contentTemplate,
      boolean active,
      LocalDateTime createdAt,
      LocalDateTime updatedAt) {
    return new NotificationTemplate(
        id,
        templateUuid,
        notificationType,
        channelType,
        titleTemplate,
        contentTemplate,
        active,
        createdAt,
        updatedAt);
  }
}
