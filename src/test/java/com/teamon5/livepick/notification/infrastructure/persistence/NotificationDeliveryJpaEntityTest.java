package com.teamon5.livepick.notification.infrastructure.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import com.teamon5.livepick.notification.domain.enums.ChannelType;
import com.teamon5.livepick.notification.domain.enums.DeliveryStatus;
import com.teamon5.livepick.notification.domain.model.NotificationDelivery;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class NotificationDeliveryJpaEntityTest {

  @Test
  void 도메인으로_엔티티를_만들고_다시_도메인으로_바꾸면_값이_같다() {
    LocalDateTime now = LocalDateTime.of(2026, 12, 1, 10, 0);
    NotificationDelivery delivery =
        NotificationDelivery.restore(
            1L,
            2L,
            3L,
            ChannelType.EMAIL,
            "user@example.com",
            DeliveryStatus.FAILED,
            2,
            now,
            null,
            "TIMEOUT",
            now);

    NotificationDelivery restored = NotificationDeliveryJpaEntity.from(delivery).toDomain();

    assertThat(restored).usingRecursiveComparison().isEqualTo(delivery);
  }
}
