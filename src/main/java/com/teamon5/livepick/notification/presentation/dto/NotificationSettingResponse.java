package com.teamon5.livepick.notification.presentation.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.teamon5.livepick.notification.application.dto.NotificationSettingUpdateResult;
import com.teamon5.livepick.notification.domain.model.NotificationSetting;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;

public record NotificationSettingResponse(
    boolean allEnabled,
    boolean benefitCouponEnabled,
    boolean shopEnabled,
    boolean liveEnabled,
    boolean nightEnabled,
    OffsetDateTime marketingConsentedAt,
    OffsetDateTime nightConsentedAt,
    @JsonInclude(JsonInclude.Include.NON_NULL) ConsentResultResponse consentResult,
    OffsetDateTime updatedAt) {

  private static final ZoneId SERVICE_ZONE = ZoneId.of("Asia/Seoul");

  public static NotificationSettingResponse from(NotificationSetting setting) {
    return of(setting, null);
  }

  public static NotificationSettingResponse from(NotificationSettingUpdateResult result) {
    ConsentResultResponse consentResult = result.consentResult() == null
        ? null
        : ConsentResultResponse.from(result.consentResult());
    return of(result.setting(), consentResult);
  }

  static OffsetDateTime toOffset(LocalDateTime time) {
    return time == null ? null : time.atZone(SERVICE_ZONE).toOffsetDateTime();
  }

  private static NotificationSettingResponse of(
      NotificationSetting setting, ConsentResultResponse consentResult) {
    return new NotificationSettingResponse(
        setting.isAllEnabled(),
        setting.isBenefitCouponEnabled(),
        setting.isShopEnabled(),
        setting.isLiveEnabled(),
        setting.isNightEnabled(),
        toOffset(setting.getMarketingConsentedAt()),
        toOffset(setting.getNightConsentedAt()),
        consentResult,
        toOffset(setting.getUpdatedAt()));
  }
}
