package com.teamon5.livepick.notification.application.client;

import java.util.List;
import java.util.UUID;

public interface ShopSubscriberClient {

  List<UUID> findSubscriberUserIds(UUID shopId);
}
