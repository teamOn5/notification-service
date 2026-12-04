package com.teamon5.livepick.notification.application.dto;

import com.teamon5.livepick.notification.domain.model.NotificationSetting;

public record NotificationSettingUpdateResult(
    NotificationSetting setting, ConsentResult consentResult) {}
