package com.teamon5.livepick.notification.infrastructure.mysql.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
@Table(name = "notification_settings")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class NotificationSettingEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, unique = true, length = 36)
  private UUID userId;

  @Column(nullable = false)
  private boolean allEnabled;

  @Column(nullable = false)
  private boolean benefitCouponEnabled;

  @Column(nullable = false)
  private boolean shopEnabled;

  @Column(nullable = false)
  private boolean liveEnabled;

  @Column(nullable = false)
  private boolean nightEnabled;

  private LocalDateTime marketingConsentedAt;

  private LocalDateTime nightConsentedAt;

  @UpdateTimestamp
  @Column(nullable = false)
  private LocalDateTime updatedAt;
}
