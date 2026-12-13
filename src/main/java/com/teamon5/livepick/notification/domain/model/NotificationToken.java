package com.teamon5.livepick.notification.domain.model;

import static com.teamon5.livepick.notification.domain.exception.NotificationErrorCode.INVALID_NOTIFICATION_TOKEN;
import static com.teamon5.livepick.notification.domain.exception.NotificationErrorCode.NOTIFICATION_TOKEN_DELETE_FORBIDDEN;
import static com.teamon5.livepick.notification.domain.exception.NotificationErrorCode.NOTIFICATION_TOKEN_FORBIDDEN;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.notification.domain.enums.ChannelType;
import com.teamon5.livepick.notification.domain.enums.TokenStatus;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class NotificationToken {

  private static final int TOKEN_MAX_LENGTH = 255;
  private static final int DEVICE_NAME_MAX_LENGTH = 50;

  private final Long id;
  private final UUID uuid;
  private final UUID userId;
  private final ChannelType channelType;
  private final String token;
  private final String deviceName;
  private final TokenStatus status;
  private final int failureCount;
  private final String failureReason;
  private final LocalDateTime lastUsedAt;
  private final LocalDateTime createdAt;
  private final LocalDateTime updatedAt;

  public static NotificationToken create(
      UUID userId, ChannelType channelType, String token, String deviceName) {
    ModelValidator.requireNonNull(userId, INVALID_NOTIFICATION_TOKEN, "userId");
    ModelValidator.requireNonNull(channelType, INVALID_NOTIFICATION_TOKEN, "channelType");
    ModelValidator.requireDeliverableChannel(channelType);
    ModelValidator.requireText(token, TOKEN_MAX_LENGTH, INVALID_NOTIFICATION_TOKEN, "token");
    ModelValidator.checkMaxLength(
        deviceName, DEVICE_NAME_MAX_LENGTH, INVALID_NOTIFICATION_TOKEN, "deviceName");
    return new NotificationToken(
        null,
        UUID.randomUUID(),
        userId,
        channelType,
        token,
        deviceName,
        TokenStatus.ACTIVE,
        0,
        null,
        null,
        null,
        null);
  }

  public NotificationToken reactivate(UUID userId, String deviceName) {
    ModelValidator.requireNonNull(userId, INVALID_NOTIFICATION_TOKEN, "userId");
    String nextDeviceName = deviceName == null ? this.deviceName : deviceName;
    ModelValidator.checkMaxLength(
        nextDeviceName, DEVICE_NAME_MAX_LENGTH, INVALID_NOTIFICATION_TOKEN, "deviceName");
    return new NotificationToken(
        id,
        uuid,
        userId,
        channelType,
        token,
        nextDeviceName,
        TokenStatus.ACTIVE,
        0,
        null,
        lastUsedAt,
        createdAt,
        updatedAt);
  }

  public NotificationToken deactivate() {
    return new NotificationToken(
        id,
        uuid,
        userId,
        channelType,
        token,
        deviceName,
        TokenStatus.INACTIVE,
        failureCount,
        failureReason,
        lastUsedAt,
        createdAt,
        updatedAt);
  }

  public NotificationToken activate() {
    return new NotificationToken(
        id,
        uuid,
        userId,
        channelType,
        token,
        deviceName,
        TokenStatus.ACTIVE,
        0,
        null,
        lastUsedAt,
        createdAt,
        updatedAt);
  }

  public void requireOwnedBy(UUID requesterId) {
    if (!userId.equals(requesterId)) {
      throw new BusinessException(NOTIFICATION_TOKEN_FORBIDDEN);
    }
  }

  public void requireDeletable() {
    if (channelType != ChannelType.PUSH) {
      throw new BusinessException(NOTIFICATION_TOKEN_DELETE_FORBIDDEN);
    }
  }

  public static NotificationToken restore(
      Long id,
      UUID uuid,
      UUID userId,
      ChannelType channelType,
      String token,
      String deviceName,
      TokenStatus status,
      int failureCount,
      String failureReason,
      LocalDateTime lastUsedAt,
      LocalDateTime createdAt,
      LocalDateTime updatedAt) {
    return new NotificationToken(
        id,
        uuid,
        userId,
        channelType,
        token,
        deviceName,
        status,
        failureCount,
        failureReason,
        lastUsedAt,
        createdAt,
        updatedAt);
  }
}
