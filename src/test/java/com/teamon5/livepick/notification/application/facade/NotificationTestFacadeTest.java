package com.teamon5.livepick.notification.application.facade;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.notification.application.dto.NotificationSendResult;
import com.teamon5.livepick.notification.application.dto.NotificationTestSendCommand;
import com.teamon5.livepick.notification.application.dto.NotificationTestSendResult;
import com.teamon5.livepick.notification.application.service.NotificationSendService;
import com.teamon5.livepick.notification.application.service.NotificationTemplateService;
import com.teamon5.livepick.notification.application.service.NotificationTokenService;
import com.teamon5.livepick.notification.domain.enums.ChannelType;
import com.teamon5.livepick.notification.domain.enums.NotificationType;
import com.teamon5.livepick.notification.domain.enums.TokenStatus;
import com.teamon5.livepick.notification.domain.exception.NotificationErrorCode;
import com.teamon5.livepick.notification.domain.model.NotificationTemplate;
import com.teamon5.livepick.notification.domain.model.NotificationToken;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class NotificationTestFacadeTest {

  private static final LocalDateTime AT = LocalDateTime.of(2026, 12, 9, 10, 0);
  private static final NotificationTestSendCommand ONE_RECIPIENT =
      new NotificationTestSendCommand(List.of(UUID.randomUUID()), null);

  private final NotificationTemplateService templateService =
      mock(NotificationTemplateService.class);
  private final NotificationTokenService tokenService = mock(NotificationTokenService.class);
  private final NotificationSendService sendService = mock(NotificationSendService.class);
  private final NotificationTestFacade facade =
      new NotificationTestFacade(templateService, tokenService, sendService);

  @Test
  void 관리자가_아니면_템플릿_테스트_발송을_거절한다() {
    assertThatThrownBy(() -> facade.sendByTemplate("MEMBER", UUID.randomUUID(), ONE_RECIPIENT))
        .isInstanceOf(BusinessException.class)
        .extracting(e -> ((BusinessException) e).getErrorCode())
        .isEqualTo(NotificationErrorCode.NOTIFICATION_ADMIN_FORBIDDEN);

    verifyNoInteractions(templateService, tokenService, sendService);
  }

  @Test
  void 사용_중지된_템플릿이면_발송하지_않는다() {
    when(templateService.findByUuid(any())).thenReturn(template(false));

    assertThatThrownBy(() -> facade.sendByTemplate("MANAGER", UUID.randomUUID(), ONE_RECIPIENT))
        .isInstanceOf(BusinessException.class)
        .extracting(e -> ((BusinessException) e).getErrorCode())
        .isEqualTo(NotificationErrorCode.INACTIVE_NOTIFICATION_TEMPLATE);

    verify(sendService, never()).send(any());
  }

  @Test
  void 수신자별로_발송하고_결과를_합산한다() {
    UUID userA = UUID.randomUUID();
    UUID userB = UUID.randomUUID();
    when(templateService.findByUuid(any())).thenReturn(template(true));
    when(tokenService.getActivePushTokens(anyList())).thenReturn(List.of(token(userA)));
    when(sendService.send(any()))
        .thenReturn(new NotificationSendResult(1, 1, 0))
        .thenReturn(new NotificationSendResult(0, 0, 0));

    NotificationTestSendResult result = facade.sendByTemplate(
        "MANAGER", UUID.randomUUID(),
        new NotificationTestSendCommand(List.of(userA, userB, userA), Map.of("shop_name", "샵")));

    assertThat(result).isEqualTo(new NotificationTestSendResult(2, 1, 1, 0));
  }

  private static NotificationTemplate template(boolean active) {
    return NotificationTemplate.restore(
        1L, UUID.randomUUID(), NotificationType.LIVE_STARTED, ChannelType.PUSH,
        "제목", "내용", active, AT, AT);
  }

  private static NotificationToken token(UUID userId) {
    return NotificationToken.restore(
        1L, UUID.randomUUID(), userId, ChannelType.PUSH, "token", null,
        TokenStatus.ACTIVE, 0, null, null, AT, AT);
  }
}
