package com.teamon5.livepick.notification.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.notification.domain.exception.NotificationErrorCode;
import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class NotificationSettingTest {

  private static final LocalDateTime CONSENTED_AT = LocalDateTime.of(2026, 11, 30, 10, 0);
  private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 1, 20, 0);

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

  @Test
  void 보낸_항목만_변경하고_나머지는_유지한다() {
    NotificationSetting setting = NotificationSetting.create(UUID.randomUUID());

    NotificationSetting updated = setting.update(null, null, false, null, null, NOW);

    assertThat(updated.isShopEnabled()).isFalse();
    assertThat(updated.isAllEnabled()).isTrue();
    assertThat(updated.isLiveEnabled()).isTrue();
    assertThat(updated.isBenefitCouponEnabled()).isFalse();
  }

  @Test
  void 혜택_쿠폰을_켜면_동의_일시를_기록한다() {
    NotificationSetting setting = NotificationSetting.create(UUID.randomUUID());

    NotificationSetting updated = setting.update(null, true, null, null, null, NOW);

    assertThat(updated.isBenefitCouponEnabled()).isTrue();
    assertThat(updated.getMarketingConsentedAt()).isEqualTo(NOW);
  }

  @Test
  void 이미_동의한_항목을_다시_켜면_기존_동의_일시를_유지한다() {
    NotificationSetting setting = consented();

    NotificationSetting updated = setting.update(null, true, null, null, true, NOW);

    assertThat(updated.getMarketingConsentedAt()).isEqualTo(CONSENTED_AT);
    assertThat(updated.getNightConsentedAt()).isEqualTo(CONSENTED_AT);
  }

  @Test
  void 혜택_쿠폰을_끄면_동의_일시가_null이고_야간은_그대로다() {
    NotificationSetting setting = consented();

    NotificationSetting updated = setting.update(null, false, null, null, null, NOW);

    assertThat(updated.isBenefitCouponEnabled()).isFalse();
    assertThat(updated.getMarketingConsentedAt()).isNull();
    assertThat(updated.isNightEnabled()).isTrue();
    assertThat(updated.getNightConsentedAt()).isEqualTo(CONSENTED_AT);
  }

  @Test
  void 야간을_끄면_야간_동의_일시가_null이다() {
    NotificationSetting setting = consented();

    NotificationSetting updated = setting.update(null, null, null, null, false, NOW);

    assertThat(updated.isNightEnabled()).isFalse();
    assertThat(updated.getNightConsentedAt()).isNull();
  }

  @Test
  void 혜택_쿠폰과_야간을_함께_켤_수_있다() {
    NotificationSetting setting = NotificationSetting.create(UUID.randomUUID());

    NotificationSetting updated = setting.update(null, true, null, null, true, NOW);

    assertThat(updated.isNightEnabled()).isTrue();
    assertThat(updated.getNightConsentedAt()).isEqualTo(NOW);
  }

  @Test
  void 혜택_쿠폰_미동의_상태에서_야간을_켜면_예외() {
    NotificationSetting setting = NotificationSetting.create(UUID.randomUUID());

    assertThatThrownBy(() -> setting.update(null, null, null, null, true, NOW))
        .isInstanceOf(BusinessException.class)
        .extracting(e -> ((BusinessException) e).getErrorCode())
        .isEqualTo(NotificationErrorCode.NIGHT_REQUIRES_BENEFIT_COUPON);
  }

  @Test
  void 변경할_항목이_없으면_예외() {
    NotificationSetting setting = NotificationSetting.create(UUID.randomUUID());

    assertThatThrownBy(() -> setting.update(null, null, null, null, null, NOW))
        .isInstanceOf(BusinessException.class)
        .extracting(e -> ((BusinessException) e).getErrorCode())
        .isEqualTo(NotificationErrorCode.EMPTY_NOTIFICATION_SETTING_UPDATE);
  }

  private NotificationSetting consented() {
    return NotificationSetting.restore(1L, UUID.randomUUID(), true, true, true, true, true,
        CONSENTED_AT, CONSENTED_AT, CONSENTED_AT);
  }
}
