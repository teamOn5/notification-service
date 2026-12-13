package com.teamon5.livepick.notification.application.dto;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public record NotificationTestSendCommand(
    List<UUID> recipientUserIds, Map<String, String> variables) {

  public NotificationTestSendCommand {
    recipientUserIds = recipientUserIds == null ? List.of() : List.copyOf(recipientUserIds);
    variables = variables == null ? Map.of() : Map.copyOf(variables);
  }
}
