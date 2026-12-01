package com.teamon5.livepick.notification.infrastructure.persistence;

import com.teamon5.livepick.notification.domain.enums.ChannelType;
import com.teamon5.livepick.notification.domain.enums.TokenStatus;
import com.teamon5.livepick.notification.domain.model.NotificationToken;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
@Table(name = "notification_tokens")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class NotificationTokenJpaEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, length = 36)
  private UUID userId;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 10)
  private ChannelType channelType;

  @Column(nullable = false, unique = true)
  private String token;

  @Column(length = 50)
  private String deviceName;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 10)
  private TokenStatus status;

  @Column(nullable = false)
  private int failureCount;

  @Column(length = 100)
  private String failureReason;

  private LocalDateTime lastUsedAt;

  @CreationTimestamp
  @Column(nullable = false, updatable = false)
  private LocalDateTime createdAt;

  @UpdateTimestamp
  @Column(nullable = false)
  private LocalDateTime updatedAt;

  public static NotificationTokenJpaEntity from(NotificationToken token) {
    return new NotificationTokenJpaEntity(
        token.getId(),
        token.getUserId(),
        token.getChannelType(),
        token.getToken(),
        token.getDeviceName(),
        token.getStatus(),
        token.getFailureCount(),
        token.getFailureReason(),
        token.getLastUsedAt(),
        token.getCreatedAt(),
        token.getUpdatedAt());
  }

  public NotificationToken toDomain() {
    return NotificationToken.restore(
        id,
        userId,
        channelType,
        token,
        deviceName,
        status,
        failureCount,
        failureReason,
        lastUsedAt,
        createdAt,
        updatedAt);
  }
}
