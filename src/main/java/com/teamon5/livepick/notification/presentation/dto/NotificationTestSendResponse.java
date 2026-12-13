package com.teamon5.livepick.notification.presentation.dto;

import com.teamon5.livepick.notification.application.dto.NotificationTestSendResult;

public record NotificationTestSendResponse(
    int recipientCount, int tokenCount, int sentCount, int failedCount) {

  public static NotificationTestSendResponse from(NotificationTestSendResult result) {
    return new NotificationTestSendResponse(
        result.recipientCount(), result.tokenCount(), result.sentCount(), result.failedCount());
  }
}
