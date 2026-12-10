package com.teamon5.livepick.notification.infrastructure.client;

import java.util.List;
import java.util.UUID;

public record ShopSubscribersResponse(UUID shopId, List<UUID> userIds) {}
