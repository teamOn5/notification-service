package com.teamon5.livepick.notification.domain.enums;

public enum ChannelType {
  IN_APP,
  PUSH,
  EMAIL;

  public boolean isDeliverable() {
    return this != IN_APP;
  }
}
