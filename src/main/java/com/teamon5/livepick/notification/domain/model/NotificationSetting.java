package com.teamon5.livepick.notification.domain.model;

import static com.teamon5.livepick.notification.domain.exception.NotificationErrorCode.EMPTY_NOTIFICATION_SETTING_UPDATE;
import static com.teamon5.livepick.notification.domain.exception.NotificationErrorCode.INVALID_NOTIFICATION_SETTING;
import static com.teamon5.livepick.notification.domain.exception.NotificationErrorCode.NIGHT_REQUIRES_BENEFIT_COUPON;

import com.msa.common.core.error.BusinessException;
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

  // null인 항목은 바꾸지 않는다. 혜택·쿠폰을 꺼도 야간 값은 그대로 둔다.
  public NotificationSetting update(
      Boolean allEnabled,
      Boolean benefitCouponEnabled,
      Boolean shopEnabled,
      Boolean liveEnabled,
      Boolean nightEnabled,
      LocalDateTime now) {
    requireAnyChange(allEnabled, benefitCouponEnabled, shopEnabled, liveEnabled, nightEnabled);
    boolean nextBenefitCoupon = valueOrCurrent(benefitCouponEnabled, this.benefitCouponEnabled);
    boolean nextNight = valueOrCurrent(nightEnabled, this.nightEnabled);
    validateNightConsent(nightEnabled, nextBenefitCoupon);
    return new NotificationSetting(
        id,
        userId,
        valueOrCurrent(allEnabled, this.allEnabled),
        nextBenefitCoupon,
        valueOrCurrent(shopEnabled, this.shopEnabled),
        valueOrCurrent(liveEnabled, this.liveEnabled),
        nextNight,
        consentedAt(this.benefitCouponEnabled, nextBenefitCoupon, marketingConsentedAt, now),
        consentedAt(this.nightEnabled, nextNight, nightConsentedAt, now),
        updatedAt);
  }

  private static void requireAnyChange(Boolean... values) {
    for (Boolean value : values) {
      if (value != null) {
        return;
      }
    }
    throw new BusinessException(EMPTY_NOTIFICATION_SETTING_UPDATE);
  }

  private static void validateNightConsent(Boolean nightEnabled, boolean benefitCouponEnabled) {
    if (Boolean.TRUE.equals(nightEnabled) && !benefitCouponEnabled) {
      throw new BusinessException(NIGHT_REQUIRES_BENEFIT_COUPON);
    }
  }

  private static boolean valueOrCurrent(Boolean value, boolean current) {
    return value != null ? value : current;
  }

  private static LocalDateTime consentedAt(
      boolean before, boolean after, LocalDateTime current, LocalDateTime now) {
    if (!after) {
      return null;
    }
    return before ? current : now;
  }
}
