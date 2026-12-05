package com.teamon5.livepick.notification.application.service;

import com.teamon5.livepick.notification.application.dto.NotificationTokenRegisterResult;
import java.util.UUID;

public interface NotificationTokenService {

  NotificationTokenRegisterResult register(UUID userId, String token, String deviceName);
}
