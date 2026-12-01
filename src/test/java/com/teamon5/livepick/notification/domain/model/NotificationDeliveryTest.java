package com.teamon5.livepick.notification.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.notification.domain.enums.ChannelType;
import com.teamon5.livepick.notification.domain.enums.DeliveryStatus;
import com.teamon5.livepick.notification.domain.exception.NotificationErrorCode;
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
}
