package com.teamon5.livepick.notification.infrastructure.persistence;

import com.teamon5.livepick.notification.domain.enums.NotificationCategory;
import com.teamon5.livepick.notification.domain.enums.NotificationType;
import com.teamon5.livepick.notification.domain.model.Notification;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(
    name = "notifications",
    uniqueConstraints =
        @UniqueConstraint(
            name = "uk_notifications_source_event_recipient",
            columnNames = {"source_event_id", "recipient_id"}),
    indexes =
        @Index(
            name = "idx_notifications_recipient_created",
            columnList = "recipient_id, created_at"))
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class NotificationJpaEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, unique = true, updatable = false, length = 36)
  private UUID notificationUuid;

  @Column(nullable = false, length = 36)
  private UUID recipientId;

  @Column(nullable = false, length = 36)
  private UUID sourceEventId;

  private Long templateId;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 50)
  private NotificationType notificationType;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private NotificationCategory category;

  @Column(name = "is_marketing", nullable = false)
  private boolean marketing;

  @Column(nullable = false, length = 100)
  private String title;

  @Column(length = 1000)
  private String content;

  @JdbcTypeCode(SqlTypes.JSON)
  @Column(nullable = false)
  private String payload;

  private String targetLink;

  @Column(name = "is_read", nullable = false)
  private boolean read;

  private LocalDateTime readAt;

  @CreationTimestamp
  @Column(nullable = false, updatable = false)
  private LocalDateTime createdAt;

  private LocalDateTime deletedAt;

  public static NotificationJpaEntity from(Notification notification) {
    return new NotificationJpaEntity(
        notification.getId(),
        notification.getNotificationUuid(),
        notification.getRecipientId(),
        notification.getSourceEventId(),
        notification.getTemplateId(),
        notification.getNotificationType(),
        notification.getCategory(),
        notification.isMarketing(),
        notification.getTitle(),
        notification.getContent(),
        notification.getPayload(),
        notification.getTargetLink(),
        notification.isRead(),
        notification.getReadAt(),
        notification.getCreatedAt(),
        notification.getDeletedAt());
  }

  public Notification toDomain() {
    return Notification.restore(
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
