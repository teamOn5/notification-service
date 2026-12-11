package com.teamon5.livepick.notification.application.facade;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import com.msa.common.core.error.BusinessException;
import com.msa.common.core.error.CommonErrorCode;
import com.teamon5.livepick.notification.application.dto.NotificationSendCommand;
import com.teamon5.livepick.notification.application.service.NotificationSendService;
import com.teamon5.livepick.notification.application.service.NotificationTemplateService;
import com.teamon5.livepick.notification.application.service.NotificationTokenService;
import com.teamon5.livepick.notification.domain.enums.ChannelType;
import com.teamon5.livepick.notification.domain.enums.NotificationType;
import com.teamon5.livepick.notification.domain.model.NotificationTemplate;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class NotificationDispatchFacadeTest {

  private final NotificationTemplateService templateService =
      mock(NotificationTemplateService.class);
  private final NotificationTokenService tokenService = mock(NotificationTokenService.class);
  private final NotificationSendService sendService = mock(NotificationSendService.class);
  private final NotificationDispatchFacade facade =
      new NotificationDispatchFacade(templateService, tokenService, sendService);

  @Test
  void 활성_템플릿이_없으면_발송하지_않는다() {
    given(templateService.findActivePushTemplate(NotificationType.LIVE_CREATED))
        .willThrow(new BusinessException(CommonErrorCode.INVALID_INPUT));

    facade.dispatch(NotificationType.LIVE_CREATED, List.of(UUID.randomUUID()),
        UUID.randomUUID(), Map.of("title", "제목"));

    verifyNoInteractions(tokenService, sendService);
  }

  @Test
  void 수신자가_없으면_토큰을_조회하지_않는다() {
    facade.dispatch(NotificationType.LIVE_CREATED, List.of(), UUID.randomUUID(), Map.of());

    verifyNoInteractions(templateService, tokenService, sendService);
  }

  @Test
  void 중복_수신자는_한_번만_발송한다() {
    UUID recipient = UUID.randomUUID();
    NotificationTemplate template = activeTemplate(NotificationType.LIVE_STARTED);
    given(templateService.findActivePushTemplate(NotificationType.LIVE_STARTED))
        .willReturn(template);
    given(tokenService.getActivePushTokens(anyCollection())).willReturn(List.of());

    facade.dispatch(NotificationType.LIVE_STARTED, List.of(recipient, recipient),
        UUID.randomUUID(), Map.of("title", "제목"));

    verify(sendService, times(1)).send(any(NotificationSendCommand.class));
  }

  @Test
  void 변수가_맞지_않아_발송에_실패하면_다음_수신자를_계속_처리한다() {
    NotificationTemplate template = activeTemplate(NotificationType.LIVE_CANCELED);
    given(templateService.findActivePushTemplate(NotificationType.LIVE_CANCELED))
        .willReturn(template);
    given(tokenService.getActivePushTokens(anyCollection())).willReturn(List.of());
    given(sendService.send(any(NotificationSendCommand.class)))
        .willThrow(new BusinessException(CommonErrorCode.INVALID_INPUT))
        .willReturn(null);

    assertThatCode(() -> facade.dispatch(NotificationType.LIVE_CANCELED,
        List.of(UUID.randomUUID(), UUID.randomUUID()), UUID.randomUUID(), Map.of()))
        .doesNotThrowAnyException();
    verify(sendService, times(2)).send(any(NotificationSendCommand.class));
  }

  private static NotificationTemplate activeTemplate(NotificationType type) {
    return NotificationTemplate.create(type, ChannelType.PUSH, "제목", "내용", true);
  }
}
