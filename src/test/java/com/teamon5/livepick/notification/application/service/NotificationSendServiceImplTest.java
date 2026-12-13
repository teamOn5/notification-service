package com.teamon5.livepick.notification.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.notification.application.client.PushSender;
import com.teamon5.livepick.notification.application.dto.NotificationSendCommand;
import com.teamon5.livepick.notification.application.dto.NotificationSendResult;
import com.teamon5.livepick.notification.application.dto.PushSendResult;
import com.teamon5.livepick.notification.domain.enums.ChannelType;
import com.teamon5.livepick.notification.domain.enums.DeliveryStatus;
import com.teamon5.livepick.notification.domain.enums.NotificationCategory;
import com.teamon5.livepick.notification.domain.enums.NotificationType;
import com.teamon5.livepick.notification.domain.enums.TokenStatus;
import com.teamon5.livepick.notification.domain.exception.NotificationErrorCode;
import com.teamon5.livepick.notification.domain.model.Notification;
import com.teamon5.livepick.notification.domain.model.NotificationTemplate;
import com.teamon5.livepick.notification.domain.model.NotificationToken;
import com.teamon5.livepick.notification.infrastructure.mysql.entity.NotificationDeliveryEntity;
import com.teamon5.livepick.notification.infrastructure.mysql.entity.NotificationEntity;
import com.teamon5.livepick.notification.infrastructure.mysql.mapper.NotificationEntityMapper;
import com.teamon5.livepick.notification.infrastructure.mysql.repository.NotificationDeliveryJpaRepository;
import com.teamon5.livepick.notification.infrastructure.mysql.repository.NotificationJpaRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class NotificationSendServiceImplTest {

  private static final UUID RECIPIENT_ID = UUID.randomUUID();
  private static final LocalDateTime AT = LocalDateTime.of(2026, 12, 9, 10, 0);

  private final NotificationJpaRepository notificationJpaRepository =
      mock(NotificationJpaRepository.class);
  private final NotificationDeliveryJpaRepository deliveryRepository =
      mock(NotificationDeliveryJpaRepository.class);
  private final PushSender pushSender = mock(PushSender.class);
  private final NotificationSendServiceImpl service =
      new NotificationSendServiceImpl(notificationJpaRepository, deliveryRepository, pushSender);

  @Test
  void 토큰마다_발송하고_성공과_실패를_발송_이력에_남긴다() {
    NotificationEntity savedNotification = savedNotification();
    when(notificationJpaRepository.saveAndFlush(any())).thenReturn(savedNotification);
    when(deliveryRepository.saveAndFlush(any()))
        .thenAnswer(invocation -> invocation.getArgument(0));
    when(pushSender.send(eq("token-a"), any(), any())).thenReturn(PushSendResult.sent());
    when(pushSender.send(eq("token-b"), any(), any()))
        .thenReturn(PushSendResult.failed("UNREGISTERED"));

    NotificationSendResult result = service.send(command(List.of(
        token(1L, "token-a"), token(2L, "token-b")),
        Map.of("shop_name", "테스트샵", "live_title", "특가")));

    assertThat(result).isEqualTo(new NotificationSendResult(2, 1, 1));
    ArgumentCaptor<NotificationDeliveryEntity> captor =
        ArgumentCaptor.forClass(NotificationDeliveryEntity.class);
    verify(deliveryRepository, times(4)).saveAndFlush(captor.capture());
    List<NotificationDeliveryEntity> saved = captor.getAllValues();
    // 저장 순서: 토큰 A 생성(PENDING) → A 성공(SENT) → 토큰 B 생성(PENDING) → B 실패(FAILED)
    assertThat(saved.get(1).getStatus()).isEqualTo(DeliveryStatus.SENT);
    assertThat(saved.get(3).getStatus()).isEqualTo(DeliveryStatus.FAILED);
    assertThat(saved.get(3).getFailureReason()).isEqualTo("UNREGISTERED");
  }

  @Test
  void 템플릿_변수가_없으면_발송하지_않고_예외를_던진다() {
    assertThatThrownBy(() -> service.send(command(List.of(token(1L, "token-a")), Map.of())))
        .isInstanceOf(BusinessException.class)
        .extracting(e -> ((BusinessException) e).getErrorCode())
        .isEqualTo(NotificationErrorCode.NOTIFICATION_TEMPLATE_VARIABLE_MISSING);

    verify(notificationJpaRepository, never()).saveAndFlush(any());
    verifyNoInteractions(pushSender);
  }

  private static NotificationSendCommand command(
      List<NotificationToken> tokens, Map<String, String> variables) {
    NotificationTemplate template = NotificationTemplate.restore(
        1L, UUID.randomUUID(), NotificationType.LIVE_STARTED, ChannelType.PUSH,
        "{{shop_name}} 라이브", "{{live_title}} 시작", true, AT, AT);
    return new NotificationSendCommand(
        template, RECIPIENT_ID, UUID.randomUUID(), variables, tokens);
  }

  private static NotificationToken token(long id, String token) {
    return NotificationToken.restore(
        id, UUID.randomUUID(), RECIPIENT_ID, ChannelType.PUSH, token, null,
        TokenStatus.ACTIVE, 0, null, null, AT, AT);
  }

  private static NotificationEntity savedNotification() {
    return NotificationEntityMapper.toEntity(Notification.restore(
        7L, UUID.randomUUID(), RECIPIENT_ID, UUID.randomUUID(), 1L,
        NotificationType.LIVE_STARTED, NotificationCategory.LIVE, false,
        "테스트샵 라이브", "특가 시작", "{}", null, false, null, AT, null));
  }
}
