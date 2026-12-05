package com.teamon5.livepick.notification.application.dto;

import com.msa.common.core.error.BusinessException;
import com.msa.common.core.error.CommonErrorCode;
import com.teamon5.livepick.notification.domain.model.Notification;
import java.nio.charset.StandardCharsets;
import java.time.DateTimeException;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.UUID;

public record NotificationCursor(LocalDateTime createdAt, UUID notificationUuid) {

  public static NotificationCursor from(Notification notification) {
    return new NotificationCursor(notification.getCreatedAt(), notification.getNotificationUuid());
  }

  public String encode() {
    String raw = createdAt + "|" + notificationUuid;
    return Base64.getUrlEncoder()
        .withoutPadding()
        .encodeToString(raw.getBytes(StandardCharsets.UTF_8));
  }

  public static NotificationCursor decode(String value) {
    try {
      String raw = new String(Base64.getUrlDecoder().decode(value), StandardCharsets.UTF_8);
      String[] parts = raw.split("\\|");
      return new NotificationCursor(LocalDateTime.parse(parts[0]), UUID.fromString(parts[1]));
    } catch (IllegalArgumentException | DateTimeException | ArrayIndexOutOfBoundsException e) {
      throw new BusinessException(CommonErrorCode.INVALID_INPUT, e);
    }
  }
}
