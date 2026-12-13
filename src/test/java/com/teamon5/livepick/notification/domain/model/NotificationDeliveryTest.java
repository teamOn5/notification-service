package com.teamon5.livepick.notification.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.notification.domain.enums.ChannelType;
import com.teamon5.livepick.notification.domain.enums.DeliveryStatus;
import com.teamon5.livepick.notification.domain.exception.NotificationErrorCode;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class NotificationDeliveryTest {

  @Test
  void 발송을_생성하면_PENDING_상태와_시도_횟수_0으로_시작한다() {
    NotificationDelivery delivery =
        NotificationDelivery.create(1L, 2L, ChannelType.PUSH, "fcm-token");

    assertThat(delivery.getStatus()).isEqualTo(DeliveryStatus.PENDING);
    assertThat(delivery.getAttemptCount()).isZero();
    assertThat(delivery.getSentAt()).isNull();
    assertThat(delivery.getNextRetryAt()).isNull();
  }

  @Test
  void IN_APP_채널은_발송_대상이_아니다() {
    assertThatThrownBy(() -> NotificationDelivery.create(1L, 2L, ChannelType.IN_APP, "token"))
        .isInstanceOf(BusinessException.class)
        .extracting(e -> ((BusinessException) e).getErrorCode())
        .isEqualTo(NotificationErrorCode.UNSUPPORTED_CHANNEL_TYPE);
  }

  @Test
  void 발송_토큰이_255자를_넘으면_예외() {
    String sentToken = "a".repeat(256);

    assertThatThrownBy(() -> NotificationDelivery.create(1L, 2L, ChannelType.PUSH, sentToken))
        .isInstanceOf(BusinessException.class)
        .extracting(e -> ((BusinessException) e).getErrorCode())
        .isEqualTo(NotificationErrorCode.INVALID_NOTIFICATION_DELIVERY);
  }

  @Test
  void 알림_ID가_없으면_예외() {
    assertThatThrownBy(() -> NotificationDelivery.create(null, 2L, ChannelType.EMAIL, "a@b.com"))
        .isInstanceOf(BusinessException.class)
        .extracting(e -> ((BusinessException) e).getErrorCode())
        .isEqualTo(NotificationErrorCode.INVALID_NOTIFICATION_DELIVERY);
  }

  @Test
  void 발송에_성공하면_SENT_상태와_발송_시각을_기록한다() {
    LocalDateTime sentAt = LocalDateTime.of(2026, 12, 9, 10, 0);

    NotificationDelivery sent =
        NotificationDelivery.create(1L, 2L, ChannelType.PUSH, "fcm-token").sent(sentAt);

    assertThat(sent.getStatus()).isEqualTo(DeliveryStatus.SENT);
    assertThat(sent.getAttemptCount()).isEqualTo(1);
    assertThat(sent.getSentAt()).isEqualTo(sentAt);
    assertThat(sent.getFailureReason()).isNull();
  }

  @Test
  void 발송에_실패하면_FAILED_상태와_사유를_남기고_100자를_넘는_사유는_자른다() {
    String reason = "r".repeat(150);

    NotificationDelivery failed =
        NotificationDelivery.create(1L, 2L, ChannelType.PUSH, "fcm-token").failed(reason);

    assertThat(failed.getStatus()).isEqualTo(DeliveryStatus.FAILED);
    assertThat(failed.getAttemptCount()).isEqualTo(1);
    assertThat(failed.getSentAt()).isNull();
    assertThat(failed.getFailureReason()).hasSize(100);
  }
}
