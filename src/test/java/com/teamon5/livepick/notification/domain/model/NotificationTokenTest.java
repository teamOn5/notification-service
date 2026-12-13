package com.teamon5.livepick.notification.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.notification.domain.enums.ChannelType;
import com.teamon5.livepick.notification.domain.enums.TokenStatus;
import com.teamon5.livepick.notification.domain.exception.NotificationErrorCode;
import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class NotificationTokenTest {

  private static final UUID USER_ID = UUID.randomUUID();
  private static final UUID NEW_USER_ID = UUID.randomUUID();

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

  @Test
  void 재등록하면_소유자와_기기명이_바뀌고_실패_이력이_초기화된다() {
    NotificationToken before = restored("iPhone 16", TokenStatus.INACTIVE, 5, "UNREGISTERED");

    NotificationToken after = before.reactivate(NEW_USER_ID, "Galaxy S24");

    assertThat(after.getUserId()).isEqualTo(NEW_USER_ID);
    assertThat(after.getDeviceName()).isEqualTo("Galaxy S24");
    assertThat(after.getStatus()).isEqualTo(TokenStatus.ACTIVE);
    assertThat(after.getFailureCount()).isZero();
    assertThat(after.getFailureReason()).isNull();
  }

  @Test
  void 재등록할_때_기기명이_없으면_기존_기기명을_유지한다() {
    NotificationToken before = restored("iPhone 16", TokenStatus.ACTIVE, 0, null);

    NotificationToken after = before.reactivate(USER_ID, null);

    assertThat(after.getDeviceName()).isEqualTo("iPhone 16");
  }

  @Test
  void 재등록할_때_기기명이_50자를_넘으면_예외() {
    NotificationToken before = restored(null, TokenStatus.ACTIVE, 0, null);

    assertThatThrownBy(() -> before.reactivate(USER_ID, "a".repeat(51)))
        .isInstanceOf(BusinessException.class)
        .extracting(e -> ((BusinessException) e).getErrorCode())
        .isEqualTo(NotificationErrorCode.INVALID_NOTIFICATION_TOKEN);
  }

  @Test
  void 생성하면_외부_노출용_UUID가_발급된다() {
    NotificationToken token =
        NotificationToken.create(USER_ID, ChannelType.PUSH, "fcm-token", null);

    assertThat(token.getUuid()).isNotNull();
  }

  @Test
  void 비활성화하면_INACTIVE가_되고_다른_값은_그대로다() {
    NotificationToken before = restored("iPhone 16", TokenStatus.ACTIVE, 2, "UNREGISTERED");

    NotificationToken after = before.deactivate();

    assertThat(after.getStatus()).isEqualTo(TokenStatus.INACTIVE);
    assertThat(after.getUuid()).isEqualTo(before.getUuid());
    assertThat(after.getUserId()).isEqualTo(USER_ID);
    assertThat(after.getFailureCount()).isEqualTo(2);
    assertThat(after.getDeviceName()).isEqualTo("iPhone 16");
  }

  @Test
  void 활성화하면_ACTIVE가_되고_실패_이력이_초기화된다() {
    NotificationToken before = restored("iPhone 16", TokenStatus.INACTIVE, 5, "UNREGISTERED");

    NotificationToken after = before.activate();

    assertThat(after.getStatus()).isEqualTo(TokenStatus.ACTIVE);
    assertThat(after.getUuid()).isEqualTo(before.getUuid());
    assertThat(after.getFailureCount()).isZero();
    assertThat(after.getFailureReason()).isNull();
    assertThat(after.getDeviceName()).isEqualTo("iPhone 16");
  }

  @Test
  void 다른_회원의_토큰이면_소유자_확인에서_예외() {
    NotificationToken token = restored("iPhone 16", TokenStatus.ACTIVE, 0, null);

    assertThatThrownBy(() -> token.requireOwnedBy(NEW_USER_ID))
        .isInstanceOf(BusinessException.class)
        .extracting(e -> ((BusinessException) e).getErrorCode())
        .isEqualTo(NotificationErrorCode.NOTIFICATION_TOKEN_FORBIDDEN);
  }

  @Test
  void 이메일_토큰은_삭제할_수_없다() {
    NotificationToken token = restoredWithChannel(ChannelType.EMAIL);

    assertThatThrownBy(token::requireDeletable)
        .isInstanceOf(BusinessException.class)
        .extracting(e -> ((BusinessException) e).getErrorCode())
        .isEqualTo(NotificationErrorCode.NOTIFICATION_TOKEN_DELETE_FORBIDDEN);
  }

  @Test
  void 푸시_토큰은_삭제할_수_있다() {
    NotificationToken token = restoredWithChannel(ChannelType.PUSH);

    token.requireDeletable();
  }

  private static NotificationToken restored(
      String deviceName, TokenStatus status, int failureCount, String failureReason) {
    return restoredWithChannel(ChannelType.PUSH, deviceName, status, failureCount, failureReason);
  }

  private static NotificationToken restoredWithChannel(ChannelType channelType) {
    return restoredWithChannel(channelType, "iPhone 16", TokenStatus.ACTIVE, 0, null);
  }

  private static NotificationToken restoredWithChannel(
      ChannelType channelType,
      String deviceName,
      TokenStatus status,
      int failureCount,
      String failureReason) {
    return NotificationToken.restore(
        1L,
        UUID.randomUUID(),
        USER_ID,
        channelType,
        "fcm-token",
        deviceName,
        status,
        failureCount,
        failureReason,
        null,
        LocalDateTime.of(2026, 12, 1, 20, 0),
        LocalDateTime.of(2026, 12, 1, 20, 0));
  }

}
