package com.teamon5.livepick.notification.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.notification.domain.exception.NotificationErrorCode;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class NotificationSettingTest {

  @Test
  void 설정을_생성하면_광고성과_야간_수신은_꺼져_있다() {
    NotificationSetting setting = NotificationSetting.create(UUID.randomUUID());

    assertThat(setting.isAllEnabled()).isTrue();
    assertThat(setting.isShopEnabled()).isTrue();
    assertThat(setting.isLiveEnabled()).isTrue();
    assertThat(setting.isBenefitCouponEnabled()).isFalse();
    assertThat(setting.isNightEnabled()).isFalse();
    assertThat(setting.getMarketingConsentedAt()).isNull();
    assertThat(setting.getNightConsentedAt()).isNull();
  }

  @Test
  void 유저_ID가_없으면_예외() {
    assertThatThrownBy(() -> NotificationSetting.create(null))
        .isInstanceOf(BusinessException.class)
        .extracting(e -> ((BusinessException) e).getErrorCode())
        .isEqualTo(NotificationErrorCode.INVALID_NOTIFICATION_SETTING);
  }
}
