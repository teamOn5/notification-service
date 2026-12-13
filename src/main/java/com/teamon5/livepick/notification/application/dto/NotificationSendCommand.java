package com.teamon5.livepick.notification.application.dto;

import com.teamon5.livepick.notification.domain.model.NotificationTemplate;
import com.teamon5.livepick.notification.domain.model.NotificationToken;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record NotificationSendCommand(
    NotificationTemplate template,
    UUID recipientId,
    UUID sourceEventId,
    Map<String, String> variables,
    List<NotificationToken> tokens) {}
