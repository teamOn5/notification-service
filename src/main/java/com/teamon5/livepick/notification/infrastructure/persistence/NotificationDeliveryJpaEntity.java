package com.teamon5.livepick.notification.infrastructure.persistence;

import com.teamon5.livepick.notification.domain.enums.ChannelType;
import com.teamon5.livepick.notification.domain.enums.DeliveryStatus;
import com.teamon5.livepick.notification.domain.model.NotificationDelivery;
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
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(
    name = "notification_deliveries",
    uniqueConstraints =
        @UniqueConstraint(
            name = "uk_notification_deliveries_notification_token",
            columnNames = {"notification_id", "token_id"}),
    indexes =
        @Index(
            name = "idx_notification_deliveries_status_retry",
            columnList = "status, next_retry_at"))
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class NotificationDeliveryJpaEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private Long notificationId;

  @Column(nullable = false)
  private Long tokenId;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 10)
  private ChannelType channelType;

  @Column(nullable = false)
  private String sentToken;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 10)
  private DeliveryStatus status;

  @Column(nullable = false)
  private int attemptCount;

  private LocalDateTime nextRetryAt;

  private LocalDateTime sentAt;

  @Column(length = 100)
  private String failureReason;

  @CreationTimestamp
  @Column(nullable = false, updatable = false)
  private LocalDateTime createdAt;

  public static NotificationDeliveryJpaEntity from(NotificationDelivery delivery) {
    return new NotificationDeliveryJpaEntity(
        delivery.getId(),
        delivery.getNotificationId(),
        delivery.getTokenId(),
        delivery.getChannelType(),
        delivery.getSentToken(),
        delivery.getStatus(),
        delivery.getAttemptCount(),
        delivery.getNextRetryAt(),
        delivery.getSentAt(),
        delivery.getFailureReason(),
        delivery.getCreatedAt());
  }

  public NotificationDelivery toDomain() {
    return NotificationDelivery.restore(
        id,
        notificationId,
        tokenId,
        channelType,
        sentToken,
        status,
        attemptCount,
        nextRetryAt,
        sentAt,
        failureReason,
        createdAt);
  }
}
