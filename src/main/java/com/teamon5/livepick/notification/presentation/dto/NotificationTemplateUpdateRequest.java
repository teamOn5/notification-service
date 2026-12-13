package com.teamon5.livepick.notification.presentation.dto;

import com.teamon5.livepick.notification.application.dto.NotificationTemplateUpdateCommand;
import com.teamon5.livepick.notification.domain.enums.ChannelType;
import com.teamon5.livepick.notification.domain.enums.NotificationType;
import jakarta.validation.constraints.Size;

public record NotificationTemplateUpdateRequest(
    NotificationType notificationType,
    ChannelType channelType,
    @Size(max = 50) String titleTemplate,
    String contentTemplate,
    Boolean isActive) {

  public NotificationTemplateUpdateCommand toCommand() {
    return new NotificationTemplateUpdateCommand(
        notificationType, channelType, titleTemplate, contentTemplate, isActive);
  }
}
