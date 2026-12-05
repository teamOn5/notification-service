package com.teamon5.livepick.notification.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.msa.common.core.error.BusinessException;
import com.msa.common.core.error.CommonErrorCode;
import com.teamon5.livepick.notification.application.dto.NotificationTokenRegisterResult;
import com.teamon5.livepick.notification.domain.enums.ChannelType;
import com.teamon5.livepick.notification.domain.enums.TokenStatus;
import com.teamon5.livepick.notification.domain.model.NotificationToken;
import com.teamon5.livepick.notification.infrastructure.mysql.mapper.NotificationTokenEntityMapper;
import com.teamon5.livepick.notification.infrastructure.mysql.repository.NotificationTokenJpaRepository;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

class NotificationTokenServiceImplTest {

  private static final UUID USER_ID = UUID.randomUUID();
  private static final UUID OTHER_USER_ID = UUID.randomUUID();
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

  private static NotificationToken restored(UUID userId, TokenStatus status, int failureCount) {
    return NotificationToken.restore(
        1L,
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
