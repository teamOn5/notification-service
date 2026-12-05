package com.teamon5.livepick.notification.application.service;

import com.teamon5.livepick.notification.application.dto.NotificationListResult;
import com.teamon5.livepick.notification.application.dto.NotificationSearchQuery;

public interface NotificationQueryService {

  NotificationListResult getNotifications(NotificationSearchQuery query);
}
