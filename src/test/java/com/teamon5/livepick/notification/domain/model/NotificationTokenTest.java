package com.teamon5.livepick.notification.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.notification.domain.enums.ChannelType;
import com.teamon5.livepick.notification.domain.enums.TokenStatus;
import com.teamon5.livepick.notification.domain.exception.NotificationErrorCode;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class NotificationTokenTest {

  private static final UUID USER_ID = UUID.randomUUID();

  @Test
  void 토큰을_생성하면_ACTIVE_상태와_실패_횟수_0으로_시작한다() {
    NotificationToken token =
        NotificationToken.create(USER_ID, ChannelType.PUSH, "fcm-token", "Galaxy S24");

    assertThat(token.getStatus()).isEqualTo(TokenStatus.ACTIVE);
    assertThat(token.getFailureCount()).isZero();
    assertThat(token.getUserId()).isEqualTo(USER_ID);
  }

  @Test
  void IN_APP_채널_토큰은_만들_수_없다() {
    assertThatThrownBy(
            () -> NotificationToken.create(USER_ID, ChannelType.IN_APP, "fcm-token", null))
        .isInstanceOf(BusinessException.class)
        .extracting(e -> ((BusinessException) e).getErrorCode())
        .isEqualTo(NotificationErrorCode.UNSUPPORTED_CHANNEL_TYPE);
  }

  @Test
  void 토큰이_255자를_넘으면_예외() {
    String value = "a".repeat(256);

    assertThatThrownBy(() -> NotificationToken.create(USER_ID, ChannelType.PUSH, value, null))
        .isInstanceOf(BusinessException.class)
        .extracting(e -> ((BusinessException) e).getErrorCode())
        .isEqualTo(NotificationErrorCode.INVALID_NOTIFICATION_TOKEN);
  }

  @Test
  void 기기명이_50자를_넘으면_예외() {
    String deviceName = "a".repeat(51);

    assertThatThrownBy(
            () -> NotificationToken.create(USER_ID, ChannelType.PUSH, "fcm-token", deviceName))
        .isInstanceOf(BusinessException.class)
        .extracting(e -> ((BusinessException) e).getErrorCode())
        .isEqualTo(NotificationErrorCode.INVALID_NOTIFICATION_TOKEN);
  }

  @Test
  void 유저_ID가_없으면_예외() {
    assertThatThrownBy(() -> NotificationToken.create(null, ChannelType.EMAIL, "a@b.com", null))
        .isInstanceOf(BusinessException.class)
        .extracting(e -> ((BusinessException) e).getErrorCode())
        .isEqualTo(NotificationErrorCode.INVALID_NOTIFICATION_TOKEN);
  }
}
