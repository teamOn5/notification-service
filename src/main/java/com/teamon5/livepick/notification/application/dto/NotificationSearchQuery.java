package com.teamon5.livepick.notification.application.dto;

import com.teamon5.livepick.notification.domain.enums.NotificationCategory;
import java.util.UUID;

public record NotificationSearchQuery(
    UUID userId,
    NotificationCategory category,
    Boolean isRead,
    String cursor,
    int size) {}
