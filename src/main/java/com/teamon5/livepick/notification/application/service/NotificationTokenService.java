package com.teamon5.livepick.notification.application.service;

import com.teamon5.livepick.notification.application.dto.NotificationTokenRegisterResult;
import com.teamon5.livepick.notification.domain.model.NotificationToken;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface NotificationTokenService {

  NotificationTokenRegisterResult register(UUID userId, String token, String deviceName);

  List<NotificationToken> getTokens(UUID userId);

  List<NotificationToken> getActivePushTokens(Collection<UUID> userIds);

  void deactivate(UUID userId, UUID tokenId);

  void activate(UUID userId, UUID tokenId);

  void delete(UUID userId, UUID tokenId);
}
