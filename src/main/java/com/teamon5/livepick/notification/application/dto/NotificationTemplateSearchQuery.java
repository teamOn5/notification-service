package com.teamon5.livepick.notification.application.dto;

import com.teamon5.livepick.notification.domain.enums.ChannelType;
import com.teamon5.livepick.notification.domain.enums.NotificationType;

public record NotificationTemplateSearchQuery(
    NotificationType notificationType,
    ChannelType channelType,
    Boolean isActive,
    int page,
    int size) {}
