package com.teamon5.livepick.notification.application.dto;

public record NotificationSettingUpdateCommand(
    Boolean allEnabled,
    Boolean benefitCouponEnabled,
    Boolean shopEnabled,
    Boolean liveEnabled,
    Boolean nightEnabled) {}
