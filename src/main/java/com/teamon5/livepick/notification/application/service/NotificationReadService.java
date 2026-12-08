package com.teamon5.livepick.notification.application.service;

import com.teamon5.livepick.notification.application.dto.NotificationReadResult;
import java.util.UUID;

public interface NotificationReadService {

  NotificationReadResult read(UUID userId, UUID notificationUuid);
}
