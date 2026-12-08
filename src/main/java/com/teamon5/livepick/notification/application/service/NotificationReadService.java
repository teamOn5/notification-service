package com.teamon5.livepick.notification.application.service;

import com.teamon5.livepick.notification.application.dto.NotificationReadAllResult;
import com.teamon5.livepick.notification.application.dto.NotificationReadResult;
import com.teamon5.livepick.notification.domain.enums.NotificationCategory;
import java.util.UUID;

public interface NotificationReadService {

  NotificationReadResult read(UUID userId, UUID notificationUuid);

  NotificationReadAllResult readAll(UUID userId, NotificationCategory category);
}
