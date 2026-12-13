package com.teamon5.livepick.notification.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.msa.common.core.error.BusinessException;
import com.msa.common.core.error.CommonErrorCode;
import com.teamon5.livepick.notification.application.dto.NotificationTokenRegisterResult;
import com.teamon5.livepick.notification.domain.enums.ChannelType;
import com.teamon5.livepick.notification.domain.enums.TokenStatus;
import com.teamon5.livepick.notification.domain.exception.NotificationErrorCode;
import com.teamon5.livepick.notification.domain.model.NotificationToken;
import com.teamon5.livepick.notification.infrastructure.mysql.entity.NotificationTokenEntity;
import com.teamon5.livepick.notification.infrastructure.mysql.mapper.NotificationTokenEntityMapper;
import com.teamon5.livepick.notification.infrastructure.mysql.repository.NotificationTokenJpaRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.dao.DataIntegrityViolationException;

class NotificationTokenServiceImplTest {

  private static final UUID USER_ID = UUID.randomUUID();
  private static final UUID OTHER_USER_ID = UUID.randomUUID();
  private static final UUID TOKEN_ID = UUID.randomUUID();
  private static final String TOKEN = "fcm-token";
  private static final LocalDateTime AT = LocalDateTime.of(2026, 12, 1, 20, 0);

  private final NotificationTokenJpaRepository repository =
      mock(NotificationTokenJpaRepository.class);
  private final NotificationTokenServiceImpl service =
      new NotificationTokenServiceImpl(repository);

  @Test
  void 새_토큰이면_PUSH_ACTIVE로_등록하고_created가_참이다() {
    when(repository.findByToken(TOKEN)).thenReturn(Optional.empty());
    when(repository.saveAndFlush(any())).thenAnswer(invocation -> invocation.getArgument(0));

    NotificationTokenRegisterResult result = service.register(USER_ID, TOKEN, "iPhone 16");

    assertThat(result.created()).isTrue();
    assertThat(result.token().getUserId()).isEqualTo(USER_ID);
    assertThat(result.token().getChannelType()).isEqualTo(ChannelType.PUSH);
    assertThat(result.token().getStatus()).isEqualTo(TokenStatus.ACTIVE);
    assertThat(result.token().getDeviceName()).isEqualTo("iPhone 16");
  }

  @Test
  void 같은_토큰이_이미_있으면_소유자를_바꾸고_created가_거짓이다() {
    when(repository.findByToken(TOKEN)).thenReturn(Optional.of(
        NotificationTokenEntityMapper.toEntity(restored(USER_ID, TokenStatus.INACTIVE, 5))));
    when(repository.saveAndFlush(any())).thenAnswer(invocation -> invocation.getArgument(0));

    NotificationTokenRegisterResult result =
        service.register(OTHER_USER_ID, TOKEN, "Galaxy S24");

    assertThat(result.created()).isFalse();
    assertThat(result.token().getUserId()).isEqualTo(OTHER_USER_ID);
    assertThat(result.token().getStatus()).isEqualTo(TokenStatus.ACTIVE);
    assertThat(result.token().getFailureCount()).isZero();
    assertThat(result.token().getDeviceName()).isEqualTo("Galaxy S24");
  }

  @Test
  void 같은_토큰_재등록_시_기기명이_없으면_기존_기기명을_유지한다() {
    when(repository.findByToken(TOKEN)).thenReturn(Optional.of(
        NotificationTokenEntityMapper.toEntity(restored(USER_ID, TokenStatus.ACTIVE, 0))));
    when(repository.saveAndFlush(any())).thenAnswer(invocation -> invocation.getArgument(0));

    NotificationTokenRegisterResult result = service.register(USER_ID, TOKEN, null);

    assertThat(result.token().getDeviceName()).isEqualTo("iPhone 16");
  }

  @Test
  void 로그인하지_않으면_등록할_수_없다() {
    assertThatThrownBy(() -> service.register(null, TOKEN, null))
        .isInstanceOf(BusinessException.class)
        .extracting(e -> ((BusinessException) e).getErrorCode())
        .isEqualTo(CommonErrorCode.UNAUTHORIZED);
    verifyNoInteractions(repository);
  }

  @Test
  void 동시에_같은_토큰이_등록되어_unique_제약에_걸리면_409다() {
    when(repository.findByToken(TOKEN)).thenReturn(Optional.empty());
    when(repository.saveAndFlush(any()))
        .thenThrow(new DataIntegrityViolationException("duplicate token"));

    assertThatThrownBy(() -> service.register(USER_ID, TOKEN, null))
        .isInstanceOf(BusinessException.class)
        .extracting(e -> ((BusinessException) e).getErrorCode())
        .isEqualTo(CommonErrorCode.CONFLICT);
  }

  @Test
  void 내_토큰을_비활성화하면_INACTIVE로_저장한다() {
    when(repository.findByUuid(TOKEN_ID))
        .thenReturn(Optional.of(entity(USER_ID, ChannelType.PUSH)));
    when(repository.saveAndFlush(any())).thenAnswer(invocation -> invocation.getArgument(0));

    service.deactivate(USER_ID, TOKEN_ID);

    assertThat(savedStatus()).isEqualTo(TokenStatus.INACTIVE);
  }

  @Test
  void 이메일_토큰도_비활성화할_수_있다() {
    when(repository.findByUuid(TOKEN_ID))
        .thenReturn(Optional.of(entity(USER_ID, ChannelType.EMAIL)));
    when(repository.saveAndFlush(any())).thenAnswer(invocation -> invocation.getArgument(0));

    service.deactivate(USER_ID, TOKEN_ID);

    assertThat(savedStatus()).isEqualTo(TokenStatus.INACTIVE);
  }

  private TokenStatus savedStatus() {
    ArgumentCaptor<NotificationTokenEntity> captor =
        ArgumentCaptor.forClass(NotificationTokenEntity.class);
    verify(repository).saveAndFlush(captor.capture());
    return captor.getValue().getStatus();
  }

  @Test
  void 내_토큰을_활성화하면_ACTIVE로_저장한다() {
    when(repository.findByUuid(TOKEN_ID))
        .thenReturn(Optional.of(entity(USER_ID, ChannelType.PUSH)));
    when(repository.saveAndFlush(any())).thenAnswer(invocation -> invocation.getArgument(0));

    service.activate(USER_ID, TOKEN_ID);

    assertThat(savedStatus()).isEqualTo(TokenStatus.ACTIVE);
  }

  @Test
  void 다른_회원의_토큰은_활성화할_수_없다() {
    when(repository.findByUuid(TOKEN_ID))
        .thenReturn(Optional.of(entity(OTHER_USER_ID, ChannelType.PUSH)));

    assertThatThrownBy(() -> service.activate(USER_ID, TOKEN_ID))
        .isInstanceOf(BusinessException.class)
        .extracting(e -> ((BusinessException) e).getErrorCode())
        .isEqualTo(NotificationErrorCode.NOTIFICATION_TOKEN_FORBIDDEN);
    verify(repository, never()).saveAndFlush(any());
  }

  @Test
  void 다른_회원의_토큰은_비활성화할_수_없다() {
    when(repository.findByUuid(TOKEN_ID))
        .thenReturn(Optional.of(entity(OTHER_USER_ID, ChannelType.PUSH)));

    assertThatThrownBy(() -> service.deactivate(USER_ID, TOKEN_ID))
        .isInstanceOf(BusinessException.class)
        .extracting(e -> ((BusinessException) e).getErrorCode())
        .isEqualTo(NotificationErrorCode.NOTIFICATION_TOKEN_FORBIDDEN);
    verify(repository, never()).saveAndFlush(any());
  }

  @Test
  void 없는_토큰을_비활성화하면_404다() {
    when(repository.findByUuid(TOKEN_ID)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> service.deactivate(USER_ID, TOKEN_ID))
        .isInstanceOf(BusinessException.class)
        .extracting(e -> ((BusinessException) e).getErrorCode())
        .isEqualTo(NotificationErrorCode.NOTIFICATION_TOKEN_NOT_FOUND);
  }

  @Test
  void 로그인하지_않으면_토큰을_비활성화할_수_없다() {
    assertThatThrownBy(() -> service.deactivate(null, TOKEN_ID))
        .isInstanceOf(BusinessException.class)
        .extracting(e -> ((BusinessException) e).getErrorCode())
        .isEqualTo(CommonErrorCode.UNAUTHORIZED);
    verifyNoInteractions(repository);
  }

  @Test
  void 내_푸시_토큰을_삭제하면_DB에서_지운다() {
    when(repository.findByUuid(TOKEN_ID))
        .thenReturn(Optional.of(entity(USER_ID, ChannelType.PUSH)));

    service.delete(USER_ID, TOKEN_ID);

    verify(repository).deleteByUuid(TOKEN_ID);
  }

  @Test
  void 이메일_토큰은_삭제할_수_없고_DB를_건드리지_않는다() {
    when(repository.findByUuid(TOKEN_ID))
        .thenReturn(Optional.of(entity(USER_ID, ChannelType.EMAIL)));

    assertThatThrownBy(() -> service.delete(USER_ID, TOKEN_ID))
        .isInstanceOf(BusinessException.class)
        .extracting(e -> ((BusinessException) e).getErrorCode())
        .isEqualTo(NotificationErrorCode.NOTIFICATION_TOKEN_DELETE_FORBIDDEN);
    verify(repository, never()).deleteByUuid(any());
  }

  @Test
  void 다른_회원의_토큰은_삭제할_수_없다() {
    when(repository.findByUuid(TOKEN_ID))
        .thenReturn(Optional.of(entity(OTHER_USER_ID, ChannelType.PUSH)));

    assertThatThrownBy(() -> service.delete(USER_ID, TOKEN_ID))
        .isInstanceOf(BusinessException.class)
        .extracting(e -> ((BusinessException) e).getErrorCode())
        .isEqualTo(NotificationErrorCode.NOTIFICATION_TOKEN_FORBIDDEN);
    verify(repository, never()).deleteByUuid(any());
  }

  @Test
  void 없는_토큰을_삭제하면_404다() {
    when(repository.findByUuid(TOKEN_ID)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> service.delete(USER_ID, TOKEN_ID))
        .isInstanceOf(BusinessException.class)
        .extracting(e -> ((BusinessException) e).getErrorCode())
        .isEqualTo(NotificationErrorCode.NOTIFICATION_TOKEN_NOT_FOUND);
    verify(repository, never()).deleteByUuid(any());
  }

  @Test
  void 내_토큰_목록을_조회하면_PUSH와_EMAIL을_등록_순서대로_돌려준다() {
    NotificationTokenEntity push = entity(USER_ID, ChannelType.PUSH);
    NotificationTokenEntity email = entity(USER_ID, ChannelType.EMAIL);
    when(repository.findAllByUserIdOrderByIdAsc(USER_ID)).thenReturn(List.of(push, email));

    List<NotificationToken> tokens = service.getTokens(USER_ID);

    assertThat(tokens)
        .extracting(NotificationToken::getChannelType)
        .containsExactly(ChannelType.PUSH, ChannelType.EMAIL);
  }

  @Test
  void 토큰이_없으면_빈_목록을_돌려준다() {
    when(repository.findAllByUserIdOrderByIdAsc(USER_ID)).thenReturn(List.of());

    assertThat(service.getTokens(USER_ID)).isEmpty();
  }

  @Test
  void 로그인하지_않으면_토큰_목록을_조회할_수_없다() {
    assertThatThrownBy(() -> service.getTokens(null))
        .isInstanceOf(BusinessException.class)
        .extracting(e -> ((BusinessException) e).getErrorCode())
        .isEqualTo(CommonErrorCode.UNAUTHORIZED);
    verifyNoInteractions(repository);
  }

  private static NotificationTokenEntity entity(UUID owner, ChannelType channelType) {
    return NotificationTokenEntityMapper.toEntity(NotificationToken.restore(
        1L,
        TOKEN_ID,
        owner,
        channelType,
        TOKEN,
        "iPhone 16",
        TokenStatus.ACTIVE,
        0,
        null,
        null,
        AT,
        AT));
  }

  private static NotificationToken restored(UUID userId, TokenStatus status, int failureCount) {
    return NotificationToken.restore(
        1L,
        TOKEN_ID,
        userId,
        ChannelType.PUSH,
        TOKEN,
        "iPhone 16",
        status,
        failureCount,
        failureCount > 0 ? "UNREGISTERED" : null,
        null,
        AT,
        AT);
  }
}
