package com.teamon5.livepick.notification.application.service;

import com.teamon5.livepick.notification.application.dto.NotificationSendCommand;
import com.teamon5.livepick.notification.application.dto.NotificationSendResult;

public interface NotificationSendService {

  NotificationSendResult send(NotificationSendCommand command);
}
