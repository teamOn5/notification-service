package com.teamon5.livepick.notification.application.client;

import com.teamon5.livepick.notification.application.dto.NotificationTestSendCommand;
import com.teamon5.livepick.notification.domain.enums.NotificationTestEventType;

public interface NotificationTestEventPublisher {

  String publish(NotificationTestEventType eventType, NotificationTestSendCommand command);
}
