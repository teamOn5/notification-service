package com.teamon5.livepick.notification.domain.model;

import static com.teamon5.livepick.notification.domain.exception.NotificationErrorCode.INVALID_NOTIFICATION_DELIVERY;

import com.teamon5.livepick.notification.domain.enums.ChannelType;
import com.teamon5.livepick.notification.domain.enums.DeliveryStatus;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class NotificationDelivery {

  private static final int SENT_TOKEN_MAX_LENGTH = 255;
  private static final int FAILURE_REASON_MAX_LENGTH = 100;

  private final Long id;
  private final Long notificationId;
  private final Long tokenId;
  private final ChannelType channelType;
  private final String sentToken;
  private final DeliveryStatus status;
  private final int attemptCount;
  private final LocalDateTime nextRetryAt;
  private final LocalDateTime sentAt;
  private final String failureReason;
  private final LocalDateTime createdAt;

  // 발송 후 토큰이 갱신·비활성화돼도 실제로 보낸 대상을 남기기 위해 토큰 값을 스냅샷으로 저장한다.
  public static NotificationDelivery create(
      Long notificationId, Long tokenId, ChannelType channelType, String sentToken) {
    ModelValidator.requireNonNull(notificationId, INVALID_NOTIFICATION_DELIVERY, "notificationId");
    ModelValidator.requireNonNull(tokenId, INVALID_NOTIFICATION_DELIVERY, "tokenId");
    ModelValidator.requireNonNull(channelType, INVALID_NOTIFICATION_DELIVERY, "channelType");
    ModelValidator.requireDeliverableChannel(channelType);
    ModelValidator.requireText(
        sentToken, SENT_TOKEN_MAX_LENGTH, INVALID_NOTIFICATION_DELIVERY, "sentToken");
    return new NotificationDelivery(
        null,
        notificationId,
        tokenId,
        channelType,
        sentToken,
        DeliveryStatus.PENDING,
        0,
        null,
        null,
        null,
        null);
  }

  public NotificationDelivery sent(LocalDateTime sentAt) {
    ModelValidator.requireNonNull(sentAt, INVALID_NOTIFICATION_DELIVERY, "sentAt");
    return new NotificationDelivery(
        id,
        notificationId,
        tokenId,
        channelType,
        sentToken,
        DeliveryStatus.SENT,
        attemptCount + 1,
        null,
        sentAt,
        null,
        createdAt);
  }

  public NotificationDelivery failed(String reason) {
    return new NotificationDelivery(
        id,
        notificationId,
        tokenId,
        channelType,
        sentToken,
        DeliveryStatus.FAILED,
        attemptCount + 1,
        nextRetryAt,
        sentAt,
        truncate(reason, FAILURE_REASON_MAX_LENGTH),
        createdAt);
  }

  private static String truncate(String value, int maxLength) {
    if (value == null || value.length() <= maxLength) {
      return value;
    }
    return value.substring(0, maxLength);
  }

  public static NotificationDelivery restore(
      Long id,
      Long notificationId,
      Long tokenId,
      ChannelType channelType,
      String sentToken,
      DeliveryStatus status,
      int attemptCount,
      LocalDateTime nextRetryAt,
      LocalDateTime sentAt,
      String failureReason,
      LocalDateTime createdAt) {
    return new NotificationDelivery(
        id,
        notificationId,
        tokenId,
        channelType,
        sentToken,
        status,
        attemptCount,
        nextRetryAt,
        sentAt,
        failureReason,
        createdAt);
  }
}
