package com.teamon5.livepick.notification.application.dto;

import com.teamon5.livepick.notification.domain.enums.ChannelType;
import com.teamon5.livepick.notification.domain.enums.NotificationType;

public record NotificationTemplateUpdateCommand(
    NotificationType notificationType,
    ChannelType channelType,
    String titleTemplate,
    String contentTemplate,
    Boolean active) {}
