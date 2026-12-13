package com.teamon5.livepick.notification.presentation.dto;

import com.teamon5.livepick.notification.application.dto.NotificationTestSendCommand;
import com.teamon5.livepick.notification.domain.enums.NotificationTestEventType;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record NotificationTestEventSendRequest(
    @NotNull NotificationTestEventType eventType,
    @NotEmpty @Size(max = 100) List<UUID> recipientUserIds,
    @Size(max = 20) Map<String, String> variables) {

  public NotificationTestSendCommand toCommand() {
    return new NotificationTestSendCommand(recipientUserIds, variables);
  }
}
