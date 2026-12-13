package com.teamon5.livepick.notification.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.msa.common.core.error.BusinessException;
import com.msa.common.core.error.CommonErrorCode;
import com.teamon5.livepick.notification.application.dto.NotificationReadAllResult;
import com.teamon5.livepick.notification.application.dto.NotificationReadResult;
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

class NotificationReadServiceImplTest {

  private static final UUID USER_ID = UUID.randomUUID();
  private static final LocalDateTime CREATED_AT = LocalDateTime.of(2026, 12, 1, 20, 0);

  private final NotificationJpaRepository repository = mock(NotificationJpaRepository.class);
  private final NotificationReadServiceImpl service = new NotificationReadServiceImpl(repository);

  @Test
  void 안_읽은_알림을_읽으면_읽음_상태로_저장하고_안_읽은_수를_반환한다() {
    NotificationEntity entity = entity(false, null);
    when(repository.findByNotificationUuidAndRecipientIdAndDeletedAtIsNull(
        entity.getNotificationUuid(), USER_ID)).thenReturn(Optional.of(entity));
    when(repository.save(any(NotificationEntity.class))).thenAnswer(i -> i.getArgument(0));
    when(repository.countByRecipientIdAndReadFalseAndDeletedAtIsNullAndCreatedAtGreaterThanEqual(
        eq(USER_ID), any())).thenReturn(2L);

    NotificationReadResult result = service.read(USER_ID, entity.getNotificationUuid());

    assertThat(result.notification().isRead()).isTrue();
    assertThat(result.notification().getReadAt()).isNotNull();
    assertThat(result.unreadCount()).isEqualTo(2L);
    verify(repository).save(any(NotificationEntity.class));
  }

  @Test
  void 이미_읽은_알림이면_저장하지_않고_기존_읽은_시각을_유지한다() {
    LocalDateTime readAt = LocalDateTime.of(2026, 12, 1, 20, 3);
    NotificationEntity entity = entity(true, readAt);
    when(repository.findByNotificationUuidAndRecipientIdAndDeletedAtIsNull(
        entity.getNotificationUuid(), USER_ID)).thenReturn(Optional.of(entity));

    NotificationReadResult result = service.read(USER_ID, entity.getNotificationUuid());

    assertThat(result.notification().getReadAt()).isEqualTo(readAt);
    verify(repository, never()).save(any());
  }

  @Test
  void 본인_알림이_아니거나_없으면_NOTI4040_예외가_발생한다() {
    UUID notificationUuid = UUID.randomUUID();
    when(repository.findByNotificationUuidAndRecipientIdAndDeletedAtIsNull(
        notificationUuid, USER_ID)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> service.read(USER_ID, notificationUuid))
        .isInstanceOf(BusinessException.class)
        .extracting(e -> ((BusinessException) e).getErrorCode())
        .isEqualTo(NotificationErrorCode.NOTIFICATION_NOT_FOUND);
    verify(repository, never()).save(any());
  }

  @Test
  void 단건_읽음_처리에서_로그인하지_않으면_UNAUTHORIZED_예외가_발생한다() {
    assertThatThrownBy(() -> service.read(null, UUID.randomUUID()))
        .isInstanceOf(BusinessException.class)
        .extracting(e -> ((BusinessException) e).getErrorCode())
        .isEqualTo(CommonErrorCode.UNAUTHORIZED);
  }

  @Test
  void 모두_읽음_처리는_변경된_건수와_안_읽은_수를_반환한다() {
    when(repository.markAllRead(eq(USER_ID), any(), isNull())).thenReturn(3);
    when(repository.countByRecipientIdAndReadFalseAndDeletedAtIsNullAndCreatedAtGreaterThanEqual(
        eq(USER_ID), any())).thenReturn(0L);

    NotificationReadAllResult result = service.readAll(USER_ID, null);

    assertThat(result.updatedCount()).isEqualTo(3);
    assertThat(result.unreadCount()).isEqualTo(0L);
  }

  @Test
  void 모두_읽음_처리는_카테고리를_그대로_전달한다() {
    when(repository.markAllRead(eq(USER_ID), any(), eq(NotificationCategory.LIVE))).thenReturn(0);

    NotificationReadAllResult result = service.readAll(USER_ID, NotificationCategory.LIVE);

    assertThat(result.updatedCount()).isZero();
    verify(repository).markAllRead(eq(USER_ID), any(), eq(NotificationCategory.LIVE));
  }

  @Test
  void 모두_읽음_처리에서_로그인하지_않으면_UNAUTHORIZED_예외가_발생한다() {
    assertThatThrownBy(() -> service.readAll(null, null))
        .isInstanceOf(BusinessException.class)
        .extracting(e -> ((BusinessException) e).getErrorCode())
        .isEqualTo(CommonErrorCode.UNAUTHORIZED);
    verify(repository, never()).markAllRead(any(), any(), any());
  }

  private NotificationEntity entity(boolean read, LocalDateTime readAt) {
    return NotificationEntityMapper.toEntity(Notification.restore(
        1L,
        UUID.randomUUID(),
        USER_ID,
        UUID.randomUUID(),
        null,
        NotificationType.LIVE_STARTED,
        NotificationCategory.LIVE,
        false,
        "예약한 라이브가 시작됐어요",
        "겨울 니트 특가 라이브가 지금 시작됐어요",
        "{\"live_id\":\"live-uuid\"}",
        "/lives/live-uuid",
        read,
        readAt,
        CREATED_AT,
        null));
  }
}
