package com.teamon5.livepick.notification.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.notification.application.dto.NotificationTemplateRegisterCommand;
import com.teamon5.livepick.notification.domain.enums.ChannelType;
import com.teamon5.livepick.notification.domain.enums.NotificationType;
import com.teamon5.livepick.notification.domain.exception.NotificationErrorCode;
import com.teamon5.livepick.notification.domain.model.NotificationTemplate;
import com.teamon5.livepick.notification.infrastructure.mysql.repository.NotificationTemplateJpaRepository;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

class NotificationTemplateServiceImplTest {

  private final NotificationTemplateJpaRepository repository =
      mock(NotificationTemplateJpaRepository.class);
  private final NotificationTemplateService service =
      new NotificationTemplateServiceImpl(repository);

  @Test
  void 관리자가_아니면_403_예외이고_저장하지_않는다() {
    assertThatThrownBy(() -> service.register("MEMBER", command()))
        .isInstanceOf(BusinessException.class)
        .extracting(e -> ((BusinessException) e).getErrorCode())
        .isEqualTo(NotificationErrorCode.NOTIFICATION_TEMPLATE_FORBIDDEN);
    verifyNoInteractions(repository);
  }

  @Test
  void 권한_헤더가_없으면_403_예외이다() {
    assertThatThrownBy(() -> service.register(null, command()))
        .isInstanceOf(BusinessException.class)
        .extracting(e -> ((BusinessException) e).getErrorCode())
        .isEqualTo(NotificationErrorCode.NOTIFICATION_TEMPLATE_FORBIDDEN);
  }

  @Test
  void 관리자가_등록하면_UUID가_발급된_템플릿을_저장한다() {
    when(repository.saveAndFlush(any())).thenAnswer(invocation -> invocation.getArgument(0));

    NotificationTemplate saved = service.register("MANAGER", command());

    assertThat(saved.getTemplateUuid()).isNotNull();
    assertThat(saved.getNotificationType()).isEqualTo(NotificationType.LIVE_STARTED);
    assertThat(saved.getChannelType()).isEqualTo(ChannelType.PUSH);
    assertThat(saved.isActive()).isTrue();
  }

  @Test
  void 같은_알림_타입과_채널이_이미_있으면_409_예외이다() {
    when(repository.saveAndFlush(any()))
        .thenThrow(new DataIntegrityViolationException("uk_notification_templates_type_channel"));

    assertThatThrownBy(() -> service.register("MANAGER", command()))
        .isInstanceOf(BusinessException.class)
        .extracting(e -> ((BusinessException) e).getErrorCode())
        .isEqualTo(NotificationErrorCode.DUPLICATE_NOTIFICATION_TEMPLATE);
  }

  private NotificationTemplateRegisterCommand command() {
    return new NotificationTemplateRegisterCommand(
        NotificationType.LIVE_STARTED, ChannelType.PUSH, "제목", "{{live_title}} 시작", true);
  }
}
