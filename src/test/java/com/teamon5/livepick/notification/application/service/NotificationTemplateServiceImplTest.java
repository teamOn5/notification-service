package com.teamon5.livepick.notification.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.msa.common.core.error.BusinessException;
import com.msa.common.core.error.CommonErrorCode;
import com.msa.common.core.page.PageResult;
import com.teamon5.livepick.notification.application.dto.NotificationTemplateRegisterCommand;
import com.teamon5.livepick.notification.application.dto.NotificationTemplateSearchQuery;
import com.teamon5.livepick.notification.application.dto.NotificationTemplateUpdateCommand;
import com.teamon5.livepick.notification.domain.enums.ChannelType;
import com.teamon5.livepick.notification.domain.enums.NotificationType;
import com.teamon5.livepick.notification.domain.exception.NotificationErrorCode;
import com.teamon5.livepick.notification.domain.model.NotificationTemplate;
import com.teamon5.livepick.notification.infrastructure.mysql.entity.NotificationTemplateEntity;
import com.teamon5.livepick.notification.infrastructure.mysql.repository.NotificationTemplateJpaRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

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

  @Test
  void 관리자가_아니면_목록_조회도_403_예외이고_조회하지_않는다() {
    assertThatThrownBy(() -> service.search("MEMBER", searchQuery(0, 20)))
        .isInstanceOf(BusinessException.class)
        .extracting(e -> ((BusinessException) e).getErrorCode())
        .isEqualTo(NotificationErrorCode.NOTIFICATION_TEMPLATE_FORBIDDEN);
    verifyNoInteractions(repository);
  }

  @Test
  void 관리자가_조회하면_페이지_결과와_전체_개수를_반환한다() {
    NotificationTemplateEntity entity = new NotificationTemplateEntity(
        1L, UUID.randomUUID(), NotificationType.LIVE_STARTED, ChannelType.PUSH,
        "제목", "{{live_title}} 시작", true,
        LocalDateTime.of(2026, 12, 1, 20, 0), LocalDateTime.of(2026, 12, 1, 20, 0));
    when(repository.findAll(any(Specification.class), any(Pageable.class)))
        .thenReturn(new PageImpl<>(List.of(entity), PageRequest.of(0, 20), 25));

    PageResult<NotificationTemplate> result = service.search("MANAGER", searchQuery(0, 20));

    assertThat(result.content()).hasSize(1);
    assertThat(result.content().get(0).getNotificationType())
        .isEqualTo(NotificationType.LIVE_STARTED);
    assertThat(result.page()).isZero();
    assertThat(result.size()).isEqualTo(20);
    assertThat(result.totalElements()).isEqualTo(25);
    assertThat(result.totalPages()).isEqualTo(2);
  }

  @Test
  void 페이지_번호가_음수이면_400_예외이다() {
    assertThatThrownBy(() -> service.search("MANAGER", searchQuery(-1, 20)))
        .isInstanceOf(BusinessException.class)
        .extracting(e -> ((BusinessException) e).getErrorCode())
        .isEqualTo(CommonErrorCode.INVALID_INPUT);
    verifyNoInteractions(repository);
  }

  @Test
  void 페이지_크기가_100을_넘으면_400_예외이다() {
    assertThatThrownBy(() -> service.search("MANAGER", searchQuery(0, 101)))
        .isInstanceOf(BusinessException.class)
        .extracting(e -> ((BusinessException) e).getErrorCode())
        .isEqualTo(CommonErrorCode.INVALID_INPUT);
    verifyNoInteractions(repository);
  }

  @Test
  void 관리자가_아니면_수정_403_예외이고_조회하지_않는다() {
    assertThatThrownBy(
            () -> service.update("MEMBER", UUID.randomUUID(), updateCommand(null, null)))
        .isInstanceOf(BusinessException.class)
        .extracting(e -> ((BusinessException) e).getErrorCode())
        .isEqualTo(NotificationErrorCode.NOTIFICATION_TEMPLATE_FORBIDDEN);
    verifyNoInteractions(repository);
  }

  @Test
  void 알림_타입이나_채널을_바꾸려_하면_400_예외이고_조회하지_않는다() {
    NotificationTemplateUpdateCommand command =
        new NotificationTemplateUpdateCommand(
            NotificationType.ORDER_DELIVERED, null, "제목", null, null);

    assertThatThrownBy(() -> service.update("MANAGER", UUID.randomUUID(), command))
        .isInstanceOf(BusinessException.class)
        .extracting(e -> ((BusinessException) e).getErrorCode())
        .isEqualTo(NotificationErrorCode.IMMUTABLE_NOTIFICATION_TEMPLATE_TYPE_CHANNEL);
    verifyNoInteractions(repository);
  }

  @Test
  void 없는_템플릿이면_404_예외이다() {
    when(repository.findByTemplateUuid(any())).thenReturn(Optional.empty());

    assertThatThrownBy(
            () -> service.update("MANAGER", UUID.randomUUID(), updateCommand("새 제목", null)))
        .isInstanceOf(BusinessException.class)
        .extracting(e -> ((BusinessException) e).getErrorCode())
        .isEqualTo(NotificationErrorCode.NOTIFICATION_TEMPLATE_NOT_FOUND);
  }

  @Test
  void 관리자가_제목과_사용_여부를_수정하면_바뀐_값을_저장한다() {
    UUID templateUuid = UUID.randomUUID();
    when(repository.findByTemplateUuid(templateUuid))
        .thenReturn(Optional.of(entity(templateUuid)));
    when(repository.saveAndFlush(any())).thenAnswer(invocation -> invocation.getArgument(0));

    NotificationTemplate updated =
        service.update("MANAGER", templateUuid, updateCommand("새 제목", false));

    assertThat(updated.getTemplateUuid()).isEqualTo(templateUuid);
    assertThat(updated.getTitleTemplate()).isEqualTo("새 제목");
    assertThat(updated.getContentTemplate()).isEqualTo("{{live_title}} 시작");
    assertThat(updated.isActive()).isFalse();
  }

  private NotificationTemplateEntity entity(UUID templateUuid) {
    return new NotificationTemplateEntity(
        1L, templateUuid, NotificationType.LIVE_STARTED, ChannelType.PUSH,
        "제목", "{{live_title}} 시작", true,
        LocalDateTime.of(2026, 12, 1, 20, 0), LocalDateTime.of(2026, 12, 1, 20, 0));
  }

  private NotificationTemplateUpdateCommand updateCommand(String title, Boolean active) {
    return new NotificationTemplateUpdateCommand(null, null, title, null, active);
  }

  private NotificationTemplateSearchQuery searchQuery(int page, int size) {
    return new NotificationTemplateSearchQuery(null, null, null, page, size);
  }

  private NotificationTemplateRegisterCommand command() {
    return new NotificationTemplateRegisterCommand(
        NotificationType.LIVE_STARTED, ChannelType.PUSH, "제목", "{{live_title}} 시작", true);
  }
}
