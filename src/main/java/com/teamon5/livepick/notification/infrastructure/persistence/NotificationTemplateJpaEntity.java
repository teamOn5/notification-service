package com.teamon5.livepick.notification.infrastructure.persistence;

import com.teamon5.livepick.notification.domain.enums.ChannelType;
import com.teamon5.livepick.notification.domain.enums.NotificationType;
import com.teamon5.livepick.notification.domain.model.NotificationTemplate;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
@Table(
    name = "notification_templates",
    uniqueConstraints =
        @UniqueConstraint(
            name = "uk_notification_templates_type_channel",
            columnNames = {"notification_type", "channel_type"}))
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class NotificationTemplateJpaEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 50)
  private NotificationType notificationType;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 10)
  private ChannelType channelType;

  @Column(nullable = false, length = 50)
  private String titleTemplate;

  @Column(nullable = false, columnDefinition = "TEXT")
  private String contentTemplate;

  @Column(name = "is_active", nullable = false)
  private boolean active;

  @CreationTimestamp
  @Column(nullable = false, updatable = false)
  private LocalDateTime createdAt;

  @UpdateTimestamp
  @Column(nullable = false)
  private LocalDateTime updatedAt;

  public static NotificationTemplateJpaEntity from(NotificationTemplate template) {
    return new NotificationTemplateJpaEntity(
        template.getId(),
        template.getNotificationType(),
        template.getChannelType(),
        template.getTitleTemplate(),
        template.getContentTemplate(),
        template.isActive(),
        template.getCreatedAt(),
        template.getUpdatedAt());
  }

  public NotificationTemplate toDomain() {
    return NotificationTemplate.restore(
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
