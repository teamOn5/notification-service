package com.teamon5.livepick.notification.application.service;

import com.teamon5.livepick.notification.domain.enums.NotificationCategory;
import java.util.UUID;

public interface NotificationCommandService {

  void delete(UUID userId, UUID notificationUuid);

  int deleteReadNotifications(UUID userId, NotificationCategory category);
}
