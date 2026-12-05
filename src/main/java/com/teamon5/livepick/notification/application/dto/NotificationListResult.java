package com.teamon5.livepick.notification.application.dto;

import com.msa.common.core.page.CursorResult;
import com.teamon5.livepick.notification.domain.model.Notification;

public record NotificationListResult(CursorResult<Notification> notifications, long unreadCount) {}
