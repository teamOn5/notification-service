package com.teamon5.livepick.notification.application.dto;

public record PushSendResult(boolean success, String failureReason) {

  public static PushSendResult sent() {
    return new PushSendResult(true, null);
  }

  public static PushSendResult failed(String failureReason) {
    return new PushSendResult(false, failureReason);
  }
}
