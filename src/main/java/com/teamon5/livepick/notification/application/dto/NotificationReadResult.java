package com.teamon5.livepick.notification.application.dto;

import com.teamon5.livepick.notification.domain.model.Notification;

public record NotificationReadResult(Notification notification, long unreadCount) {}
