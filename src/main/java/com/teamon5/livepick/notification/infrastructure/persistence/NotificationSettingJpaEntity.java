package com.teamon5.livepick.notification.infrastructure.persistence;

import com.teamon5.livepick.notification.domain.model.NotificationSetting;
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
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
@Table(name = "notification_settings")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class NotificationSettingJpaEntity {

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

  public static NotificationSettingJpaEntity from(NotificationSetting setting) {
    return new NotificationSettingJpaEntity(
        setting.getId(),
        setting.getUserId(),
        setting.isAllEnabled(),
        setting.isBenefitCouponEnabled(),
        setting.isShopEnabled(),
        setting.isLiveEnabled(),
        setting.isNightEnabled(),
        setting.getMarketingConsentedAt(),
        setting.getNightConsentedAt(),
        setting.getUpdatedAt());
  }

  public NotificationSetting toDomain() {
    return NotificationSetting.restore(
        id,
        userId,
        allEnabled,
        benefitCouponEnabled,
        shopEnabled,
        liveEnabled,
        nightEnabled,
        marketingConsentedAt,
        nightConsentedAt,
        updatedAt);
  }
}
