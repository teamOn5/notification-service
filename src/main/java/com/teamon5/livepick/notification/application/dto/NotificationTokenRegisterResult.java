package com.teamon5.livepick.notification.application.dto;

import com.teamon5.livepick.notification.domain.model.NotificationToken;

public record NotificationTokenRegisterResult(NotificationToken token, boolean created) {}
