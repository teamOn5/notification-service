package com.teamon5.livepick.notification.application.service;

import com.teamon5.livepick.notification.application.dto.NotificationSettingUpdateCommand;
import com.teamon5.livepick.notification.application.dto.NotificationSettingUpdateResult;
import com.teamon5.livepick.notification.domain.model.NotificationSetting;
import java.util.UUID;

public interface NotificationSettingService {

  NotificationSetting get(UUID userId);

  NotificationSetting createDefault(UUID userId);

  NotificationSettingUpdateResult update(UUID userId, NotificationSettingUpdateCommand command);
}
