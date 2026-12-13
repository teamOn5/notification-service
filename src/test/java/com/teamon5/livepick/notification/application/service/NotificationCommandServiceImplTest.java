package com.teamon5.livepick.notification.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.msa.common.core.error.BusinessException;
import com.msa.common.core.error.CommonErrorCode;
import com.teamon5.livepick.notification.domain.enums.NotificationCategory;
import com.teamon5.livepick.notification.domain.enums.NotificationType;
import com.teamon5.livepick.notification.domain.exception.NotificationErrorCode;
import com.teamon5.livepick.notification.domain.model.Notification;
import com.teamon5.livepick.notification.infrastructure.mysql.entity.NotificationEntity;
import com.teamon5.livepick.notification.infrastructure.mysql.mapper.NotificationEntityMapper;
import com.teamon5.livepick.notification.infrastructure.mysql.repository.NotificationJpaRepository;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class NotificationCommandServiceImplTest {

  private static final UUID USER_ID = UUID.randomUUID();
  private static final UUID NOTIFICATION_UUID = UUID.randomUUID();

  private final NotificationJpaRepository repository = mock(NotificationJpaRepository.class);
  private final NotificationCommandServiceImpl service =
      new NotificationCommandServiceImpl(repository);

  @Test
  void 본인_알림을_삭제하면_삭제_일자를_기록해_저장한다() {
    when(repository.findByNotificationUuidAndRecipientIdAndDeletedAtIsNull(
        NOTIFICATION_UUID, USER_ID)).thenReturn(Optional.of(entity()));

    service.delete(USER_ID, NOTIFICATION_UUID);

    verify(repository).save(argThat(entity -> entity.getDeletedAt() != null));
  }

  @Test
  void 알림이_없거나_다른_회원의_알림이면_NOTI4040_예외가_발생한다() {
    when(repository.findByNotificationUuidAndRecipientIdAndDeletedAtIsNull(
        NOTIFICATION_UUID, USER_ID)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> service.delete(USER_ID, NOTIFICATION_UUID))
        .isInstanceOf(BusinessException.class)
        .extracting(e -> ((BusinessException) e).getErrorCode())
        .isEqualTo(NotificationErrorCode.NOTIFICATION_NOT_FOUND);
    verify(repository, never()).save(any());
  }

  @Test
  void 로그인하지_않으면_삭제할_때_UNAUTHORIZED_예외가_발생한다() {
    assertThatThrownBy(() -> service.delete(null, NOTIFICATION_UUID))
        .isInstanceOf(BusinessException.class)
        .extracting(e -> ((BusinessException) e).getErrorCode())
        .isEqualTo(CommonErrorCode.UNAUTHORIZED);
  }

  @Test
  void 카테고리를_주지_않으면_읽은_알림_전체를_삭제한다() {
    when(repository.softDeleteRead(eq(USER_ID), any(LocalDateTime.class))).thenReturn(12);

    int deletedCount = service.deleteReadNotifications(USER_ID, null);

    assertThat(deletedCount).isEqualTo(12);
    verify(repository, never()).softDeleteReadByCategory(any(), any(), any());
  }

  @Test
  void 카테고리를_주면_해당_카테고리의_읽은_알림만_삭제한다() {
    when(repository.softDeleteReadByCategory(
        eq(USER_ID), eq(NotificationCategory.LIVE), any(LocalDateTime.class))).thenReturn(3);

    int deletedCount = service.deleteReadNotifications(USER_ID, NotificationCategory.LIVE);

    assertThat(deletedCount).isEqualTo(3);
    verify(repository, never()).softDeleteRead(any(), any());
  }

  @Test
  void 일괄_삭제도_로그인하지_않으면_UNAUTHORIZED_예외가_발생한다() {
    assertThatThrownBy(() -> service.deleteReadNotifications(null, null))
        .isInstanceOf(BusinessException.class)
        .extracting(e -> ((BusinessException) e).getErrorCode())
        .isEqualTo(CommonErrorCode.UNAUTHORIZED);
  }

  private NotificationEntity entity() {
    return NotificationEntityMapper.toEntity(Notification.restore(
        1L,
        NOTIFICATION_UUID,
        USER_ID,
        UUID.randomUUID(),
        null,
        NotificationType.LIVE_STARTED,
        NotificationCategory.LIVE,
        false,
        "예약한 라이브가 시작됐어요",
        null,
        "{\"live_id\":\"live-uuid\"}",
        null,
        false,
        null,
        LocalDateTime.of(2026, 12, 1, 20, 0),
        null));
  }
}
