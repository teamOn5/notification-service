package com.teamon5.livepick.notification.infrastructure.mysql.mapper;

import com.teamon5.livepick.notification.domain.model.NotificationSetting;
import com.teamon5.livepick.notification.infrastructure.mysql.entity.NotificationSettingEntity;

public final class NotificationSettingEntityMapper {

  private NotificationSettingEntityMapper() {}

  public static NotificationSettingEntity toEntity(NotificationSetting setting) {
    return new NotificationSettingEntity(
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

  public static NotificationSetting toDomain(NotificationSettingEntity entity) {
    return NotificationSetting.restore(
        entity.getId(),
        entity.getUserId(),
        entity.isAllEnabled(),
        entity.isBenefitCouponEnabled(),
        entity.isShopEnabled(),
        entity.isLiveEnabled(),
        entity.isNightEnabled(),
        entity.getMarketingConsentedAt(),
        entity.getNightConsentedAt(),
        entity.getUpdatedAt());
  }
}
