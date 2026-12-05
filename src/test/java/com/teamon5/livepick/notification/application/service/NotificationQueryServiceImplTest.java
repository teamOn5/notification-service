package com.teamon5.livepick.notification.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.msa.common.core.error.BusinessException;
import com.msa.common.core.error.CommonErrorCode;
import com.teamon5.livepick.notification.application.dto.NotificationListResult;
import com.teamon5.livepick.notification.application.dto.NotificationSearchQuery;
import com.teamon5.livepick.notification.domain.enums.NotificationCategory;
import com.teamon5.livepick.notification.domain.enums.NotificationType;
import com.teamon5.livepick.notification.domain.model.Notification;
import com.teamon5.livepick.notification.infrastructure.mysql.entity.NotificationEntity;
import com.teamon5.livepick.notification.infrastructure.mysql.mapper.NotificationEntityMapper;
import com.teamon5.livepick.notification.infrastructure.mysql.repository.NotificationJpaRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

class NotificationQueryServiceImplTest {

  private static final UUID USER_ID = UUID.randomUUID();
  private static final LocalDateTime CREATED_AT = LocalDateTime.of(2026, 12, 1, 20, 0);

  private final NotificationJpaRepository repository = mock(NotificationJpaRepository.class);
  private final NotificationQueryServiceImpl service =
      new NotificationQueryServiceImpl(repository);

  @Test
  void 조회_건수가_size를_넘으면_다음_커서가_생긴다() {
    doReturn(List.of(entity(), entity(), entity()))
        .when(repository).findBy(any(Specification.class), any());
    when(repository.countByRecipientIdAndReadFalseAndDeletedAtIsNullAndCreatedAtGreaterThanEqual(
        any(), any())).thenReturn(3L);

    NotificationListResult result = service.getNotifications(query(null, 2));

    assertThat(result.notifications().content()).hasSize(2);
    assertThat(result.notifications().hasNext()).isTrue();
    assertThat(result.notifications().nextCursor()).isNotBlank();
    assertThat(result.unreadCount()).isEqualTo(3L);
  }

  @Test
  void 조회_건수가_size_이하이면_다음_커서가_없다() {
    doReturn(List.of(entity())).when(repository).findBy(any(Specification.class), any());

    NotificationListResult result = service.getNotifications(query(null, 20));

    assertThat(result.notifications().hasNext()).isFalse();
    assertThat(result.notifications().nextCursor()).isNull();
  }

  @Test
  void 형식이_잘못된_커서이면_INVALID_INPUT_예외가_발생한다() {
    assertThatThrownBy(() -> service.getNotifications(query("!!!", 20)))
        .isInstanceOf(BusinessException.class)
        .satisfies(e -> assertThat(((BusinessException) e).getErrorCode())
            .isEqualTo(CommonErrorCode.INVALID_INPUT));
  }

  @Test
  void 로그인하지_않으면_UNAUTHORIZED_예외가_발생한다() {
    assertThatThrownBy(() -> service.getNotifications(
        new NotificationSearchQuery(null, null, null, null, 20)))
        .isInstanceOf(BusinessException.class)
        .satisfies(e -> assertThat(((BusinessException) e).getErrorCode())
            .isEqualTo(CommonErrorCode.UNAUTHORIZED));
  }

  private NotificationSearchQuery query(String cursor, int size) {
    return new NotificationSearchQuery(USER_ID, NotificationCategory.LIVE, null, cursor, size);
  }

  private NotificationEntity entity() {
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
        false,
        null,
        CREATED_AT,
        null));
  }
}
