package com.teamon5.livepick.notification.application.dto;

import com.teamon5.livepick.notification.domain.model.Notification;
import java.util.List;

public record NotificationListResult(
    List<Notification> notifications,
    String nextCursor,
    boolean hasNext,
    long unreadCount) {}
