package com.teamon5.livepick.notification.infrastructure.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import com.teamon5.livepick.notification.domain.enums.NotificationCategory;
import com.teamon5.livepick.notification.domain.enums.NotificationType;
import com.teamon5.livepick.notification.domain.model.Notification;
import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class NotificationJpaEntityTest {

  @Test
  void 도메인으로_엔티티를_만들고_다시_도메인으로_바꾸면_값이_같다() {
    LocalDateTime now = LocalDateTime.of(2026, 12, 1, 10, 0);
    Notification notification =
        Notification.restore(
            1L,
            UUID.randomUUID(),
            UUID.randomUUID(),
            UUID.randomUUID(),
            2L,
            NotificationType.COUPON_EXPIRING,
            NotificationCategory.BENEFIT_COUPON,
            true,
            "쿠폰 만료 예정",
            "내일 쿠폰이 만료돼요.",
            "{\"couponId\":\"abc\"}",
            "/coupons/abc",
            true,
            now,
            now,
            now);

    Notification restored = NotificationJpaEntity.from(notification).toDomain();

    assertThat(restored).usingRecursiveComparison().isEqualTo(notification);
  }
}
