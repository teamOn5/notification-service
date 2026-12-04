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
import com.teamon5.livepick.notification.application.dto.NotificationSettingUpdateCommand;
import com.teamon5.livepick.notification.application.dto.NotificationSettingUpdateResult;
import com.teamon5.livepick.notification.domain.enums.ConsentType;
import com.teamon5.livepick.notification.domain.model.NotificationSetting;
import com.teamon5.livepick.notification.infrastructure.mysql.entity.NotificationSettingEntity;
import com.teamon5.livepick.notification.infrastructure.mysql.repository.NotificationSettingJpaRepository;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class NotificationSettingServiceImplTest {

  private static final UUID USER_ID = UUID.randomUUID();
  private static final LocalDateTime UPDATED_AT = LocalDateTime.of(2026, 12, 1, 20, 0);

  private final NotificationSettingJpaRepository repository =
      mock(NotificationSettingJpaRepository.class);
  private final NotificationSettingServiceImpl service =
      new NotificationSettingServiceImpl(repository);

  @Test
  void 저장된_설정을_조회한다() {
    when(repository.findByUserId(USER_ID)).thenReturn(Optional.of(entity(false)));

    NotificationSetting setting = service.get(USER_ID);

    assertThat(setting.getUserId()).isEqualTo(USER_ID);
    verify(repository, never()).saveAndFlush(any());
  }

  @Test
  void 설정이_없으면_기본값으로_생성해_반환한다() {
    when(repository.findByUserId(USER_ID)).thenReturn(Optional.empty());
    when(repository.saveAndFlush(any())).thenReturn(entity(false));

    NotificationSetting setting = service.get(USER_ID);

    assertThat(setting.isBenefitCouponEnabled()).isFalse();
    verify(repository).saveAndFlush(any());
  }

  @Test
  void 로그인하지_않으면_조회할_수_없다() {
    assertThatThrownBy(() -> service.get(null))
        .isInstanceOf(BusinessException.class)
        .extracting(e -> ((BusinessException) e).getErrorCode())
        .isEqualTo(CommonErrorCode.UNAUTHORIZED);
    verifyNoInteractions(repository);
  }

  @Test
  void 혜택_쿠폰을_켜면_광고성_동의_결과를_반환한다() {
    when(repository.findByUserId(USER_ID)).thenReturn(Optional.of(entity(false)));
    when(repository.saveAndFlush(any())).thenReturn(entity(true));

    NotificationSettingUpdateResult result = service.update(USER_ID,
        new NotificationSettingUpdateCommand(null, true, null, null, null));

    assertThat(result.setting().isBenefitCouponEnabled()).isTrue();
    assertThat(result.consentResult().type()).isEqualTo(ConsentType.MARKETING);
    assertThat(result.consentResult().agreed()).isTrue();
    assertThat(result.consentResult().processedAt()).isNotNull();
  }

  @Test
  void 동의_변경이_없으면_동의_결과가_없다() {
    when(repository.findByUserId(USER_ID)).thenReturn(Optional.of(entity(false)));
    when(repository.saveAndFlush(any())).thenReturn(entity(false));

    NotificationSettingUpdateResult result = service.update(USER_ID,
        new NotificationSettingUpdateCommand(null, null, false, null, null));

    assertThat(result.consentResult()).isNull();
  }

  @Test
  void 로그인하지_않으면_변경할_수_없다() {
    assertThatThrownBy(() -> service.update(null,
        new NotificationSettingUpdateCommand(true, null, null, null, null)))
        .isInstanceOf(BusinessException.class)
        .extracting(e -> ((BusinessException) e).getErrorCode())
        .isEqualTo(CommonErrorCode.UNAUTHORIZED);
    verifyNoInteractions(repository);
  }

  private NotificationSettingEntity entity(boolean benefitCouponEnabled) {
    return new NotificationSettingEntity(1L, USER_ID, true, benefitCouponEnabled, true, true,
        false, benefitCouponEnabled ? UPDATED_AT : null, null, UPDATED_AT);
  }
}
