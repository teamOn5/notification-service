package com.teamon5.livepick.notification.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.notification.domain.enums.NotificationCategory;
import com.teamon5.livepick.notification.domain.enums.NotificationType;
import com.teamon5.livepick.notification.domain.exception.NotificationErrorCode;
import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class NotificationTest {

  private static final UUID RECIPIENT_ID = UUID.randomUUID();
  private static final UUID SOURCE_EVENT_ID = UUID.randomUUID();
  private static final String PAYLOAD = "{\"liveId\":\"abc\"}";

  @Test
  void 알림을_생성하면_UUID가_발급되고_안_읽은_상태로_시작한다() {
    Notification notification = create("라이브 시작", "본문", PAYLOAD, null);

    assertThat(notification.getId()).isNull();
    assertThat(notification.getNotificationUuid()).isNotNull();
    assertThat(notification.isRead()).isFalse();
    assertThat(notification.getReadAt()).isNull();
    assertThat(notification.getDeletedAt()).isNull();
  }

  @Test
  void 본문과_이동_주소는_없어도_된다() {
    Notification notification = create("라이브 시작", null, PAYLOAD, null);

    assertThat(notification.getContent()).isNull();
    assertThat(notification.getTargetLink()).isNull();
  }

  @Test
  void 제목이_100자를_넘으면_예외() {
    String title = "가".repeat(101);

    assertThatThrownBy(() -> create(title, null, PAYLOAD, null))
        .isInstanceOf(BusinessException.class)
        .extracting(e -> ((BusinessException) e).getErrorCode())
        .isEqualTo(NotificationErrorCode.INVALID_NOTIFICATION);
  }

  @Test
  void 본문이_1000자를_넘으면_예외() {
    String content = "가".repeat(1001);

    assertThatThrownBy(() -> create("제목", content, PAYLOAD, null))
        .isInstanceOf(BusinessException.class)
        .extracting(e -> ((BusinessException) e).getErrorCode())
        .isEqualTo(NotificationErrorCode.INVALID_NOTIFICATION);
  }

  @Test
  void payload가_비어_있으면_예외() {
    assertThatThrownBy(() -> create("제목", null, "", null))
        .isInstanceOf(BusinessException.class)
        .extracting(e -> ((BusinessException) e).getErrorCode())
        .isEqualTo(NotificationErrorCode.INVALID_NOTIFICATION);
  }

  @Test
  void 이동_주소가_255자를_넘으면_예외() {
    String targetLink = "a".repeat(256);

    assertThatThrownBy(() -> create("제목", null, PAYLOAD, targetLink))
        .isInstanceOf(BusinessException.class)
        .extracting(e -> ((BusinessException) e).getErrorCode())
        .isEqualTo(NotificationErrorCode.INVALID_NOTIFICATION);
  }

  @Test
  void 원본_이벤트_ID가_없으면_예외() {
    assertThatThrownBy(
            () ->
                Notification.create(
                    RECIPIENT_ID,
                    null,
                    1L,
                    NotificationType.LIVE_STARTED,
                    NotificationCategory.LIVE,
                    false,
                    "제목",
                    null,
                    PAYLOAD,
                    null))
        .isInstanceOf(BusinessException.class)
        .extracting(e -> ((BusinessException) e).getErrorCode())
        .isEqualTo(NotificationErrorCode.INVALID_NOTIFICATION);
  }

  @Test
  void 읽음_처리하면_읽음_상태와_읽은_시각이_채워진다() {
    LocalDateTime readAt = LocalDateTime.of(2026, 12, 1, 20, 5);
    Notification notification = create("라이브 시작", null, PAYLOAD, null);

    Notification read = notification.read(readAt);

    assertThat(read.isRead()).isTrue();
    assertThat(read.getReadAt()).isEqualTo(readAt);
    assertThat(read.getNotificationUuid()).isEqualTo(notification.getNotificationUuid());
  }

  @Test
  void 읽은_시각이_없으면_예외() {
    Notification notification = create("라이브 시작", null, PAYLOAD, null);

    assertThatThrownBy(() -> notification.read(null))
        .isInstanceOf(BusinessException.class)
        .extracting(e -> ((BusinessException) e).getErrorCode())
        .isEqualTo(NotificationErrorCode.INVALID_NOTIFICATION);
  }

  @Test
  void 삭제하면_삭제_일자만_기록되고_나머지_값은_유지된다() {
    Notification notification = create("라이브 시작", "본문", PAYLOAD, null);
    LocalDateTime deletedAt = LocalDateTime.of(2026, 12, 9, 10, 0);

    Notification deleted = notification.delete(deletedAt);

    assertThat(deleted.getDeletedAt()).isEqualTo(deletedAt);
    assertThat(deleted.getNotificationUuid()).isEqualTo(notification.getNotificationUuid());
    assertThat(deleted.getTitle()).isEqualTo("라이브 시작");
    assertThat(deleted.isRead()).isEqualTo(notification.isRead());
  }

  private Notification create(String title, String content, String payload, String targetLink) {
    return Notification.create(
        RECIPIENT_ID,
        SOURCE_EVENT_ID,
        1L,
        NotificationType.LIVE_STARTED,
        NotificationCategory.LIVE,
        false,
        title,
        content,
        payload,
        targetLink);
  }
}
