package com.teamon5.livepick.notification.presentation.dto;

import com.teamon5.livepick.notification.domain.enums.ChannelType;
import com.teamon5.livepick.notification.domain.enums.NotificationType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record NotificationTemplateRegisterRequest(
    @NotNull NotificationType notificationType,
    @NotNull ChannelType channelType,
    @NotBlank @Size(max = 50) String titleTemplate,
    @NotBlank String contentTemplate,
    Boolean isActive) {

  public boolean activeOrDefault() {
    return isActive == null || isActive;
  }
}
