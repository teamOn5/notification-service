package com.teamon5.livepick.notification.presentation.dto;

import com.teamon5.livepick.notification.domain.enums.NotificationTestEventType;

public record NotificationTestEventResponse(String eventId, NotificationTestEventType eventType) {}
