package com.teamon5.livepick.notification.domain.model;

import static com.teamon5.livepick.notification.domain.exception.NotificationErrorCode.INVALID_NOTIFICATION;

import com.teamon5.livepick.notification.domain.enums.NotificationCategory;
import com.teamon5.livepick.notification.domain.enums.NotificationType;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Notification {

  private static final int TITLE_MAX_LENGTH = 100;
  private static final int CONTENT_MAX_LENGTH = 1000;
  private static final int TARGET_LINK_MAX_LENGTH = 255;

  private final Long id;
  private final UUID notificationUuid;
  private final UUID recipientId;
  private final UUID sourceEventId;
  private final Long templateId;
  private final NotificationType notificationType;
  private final NotificationCategory category;
  private final boolean marketing;
  private final String title;
  private final String content;
  private final String payload;
  private final String targetLink;
  private final boolean read;
  private final LocalDateTime readAt;
  private final LocalDateTime createdAt;
  private final LocalDateTime deletedAt;

  public static Notification create(
      UUID recipientId,
      UUID sourceEventId,
      Long templateId,
      NotificationType notificationType,
      NotificationCategory category,
      boolean marketing,
      String title,
      String content,
      String payload,
      String targetLink) {
    ModelValidator.requireNonNull(recipientId, INVALID_NOTIFICATION, "recipientId");
    ModelValidator.requireNonNull(sourceEventId, INVALID_NOTIFICATION, "sourceEventId");
    ModelValidator.requireNonNull(notificationType, INVALID_NOTIFICATION, "notificationType");
    ModelValidator.requireNonNull(category, INVALID_NOTIFICATION, "category");
    ModelValidator.requireText(title, TITLE_MAX_LENGTH, INVALID_NOTIFICATION, "title");
    ModelValidator.checkMaxLength(content, CONTENT_MAX_LENGTH, INVALID_NOTIFICATION, "content");
    ModelValidator.requireNotBlank(payload, INVALID_NOTIFICATION, "payload");
    ModelValidator.checkMaxLength(
        targetLink, TARGET_LINK_MAX_LENGTH, INVALID_NOTIFICATION, "targetLink");
    return new Notification(
        null,
        UUID.randomUUID(),
        recipientId,
        sourceEventId,
        templateId,
        notificationType,
        category,
        marketing,
        title,
        content,
        payload,
        targetLink,
        false,
        null,
        null,
        null);
  }

  public Notification read(LocalDateTime readAt) {
    ModelValidator.requireNonNull(readAt, INVALID_NOTIFICATION, "readAt");
    return new Notification(
        id,
        notificationUuid,
        recipientId,
        sourceEventId,
        templateId,
        notificationType,
        category,
        marketing,
        title,
        content,
        payload,
        targetLink,
        true,
        readAt,
        createdAt,
        deletedAt);
  }

  public Notification delete(LocalDateTime deletedAt) {
    ModelValidator.requireNonNull(deletedAt, INVALID_NOTIFICATION, "deletedAt");
    return new Notification(
        id,
        notificationUuid,
        recipientId,
        sourceEventId,
        templateId,
        notificationType,
        category,
        marketing,
        title,
        content,
        payload,
        targetLink,
        read,
        readAt,
        createdAt,
        deletedAt);
  }

  public static Notification restore(
      Long id,
      UUID notificationUuid,
      UUID recipientId,
      UUID sourceEventId,
      Long templateId,
      NotificationType notificationType,
      NotificationCategory category,
      boolean marketing,
      String title,
      String content,
      String payload,
      String targetLink,
      boolean read,
      LocalDateTime readAt,
      LocalDateTime createdAt,
      LocalDateTime deletedAt) {
    return new Notification(
        id,
        notificationUuid,
        recipientId,
        sourceEventId,
        templateId,
        notificationType,
        category,
        marketing,
        title,
        content,
        payload,
        targetLink,
        read,
        readAt,
        createdAt,
        deletedAt);
  }
}
