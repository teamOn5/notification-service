package com.teamon5.livepick.notification.domain.model;

import static com.teamon5.livepick.notification.domain.exception.NotificationErrorCode.INVALID_NOTIFICATION_SETTING;

import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class NotificationSetting {

  private final Long id;
  private final UUID userId;
  private final boolean allEnabled;
  private final boolean benefitCouponEnabled;
  private final boolean shopEnabled;
  private final boolean liveEnabled;
  private final boolean nightEnabled;
  private final LocalDateTime marketingConsentedAt;
  private final LocalDateTime nightConsentedAt;
  private final LocalDateTime updatedAt;

  // 광고성(혜택·쿠폰)과 야간 수신은 별도 동의가 필요해 기본값이 꺼져 있다.
  public static NotificationSetting create(UUID userId) {
    ModelValidator.requireNonNull(userId, INVALID_NOTIFICATION_SETTING, "userId");
    return new NotificationSetting(null, userId, true, false, true, true, false, null, null, null);
  }

  public static NotificationSetting restore(
      Long id,
      UUID userId,
      boolean allEnabled,
      boolean benefitCouponEnabled,
      boolean shopEnabled,
      boolean liveEnabled,
      boolean nightEnabled,
      LocalDateTime marketingConsentedAt,
      LocalDateTime nightConsentedAt,
      LocalDateTime updatedAt) {
    return new NotificationSetting(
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
