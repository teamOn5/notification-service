package com.teamon5.livepick.notification.presentation.dto;

import com.teamon5.livepick.notification.application.dto.NotificationSettingUpdateCommand;

public record NotificationSettingUpdateRequest(
    Boolean allEnabled,
    Boolean benefitCouponEnabled,
    Boolean shopEnabled,
    Boolean liveEnabled,
    Boolean nightEnabled) {

  public NotificationSettingUpdateCommand toCommand() {
    return new NotificationSettingUpdateCommand(
        allEnabled, benefitCouponEnabled, shopEnabled, liveEnabled, nightEnabled);
  }
}
