package com.teamon5.livepick.notification.domain.enums;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class NotificationTypeTest {

  @Test
  void 라이브_알림_타입은_LIVE_카테고리에_속한다() {
    assertThat(NotificationType.LIVE_STARTED.category()).isEqualTo(NotificationCategory.LIVE);
  }

  @Test
  void 쿠폰_만료_알림은_혜택_쿠폰_카테고리에_속한다() {
    assertThat(NotificationType.COUPON_EXPIRING.category())
        .isEqualTo(NotificationCategory.BENEFIT_COUPON);
  }
}
