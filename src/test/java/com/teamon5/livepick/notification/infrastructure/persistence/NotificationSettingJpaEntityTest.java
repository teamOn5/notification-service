package com.teamon5.livepick.notification.infrastructure.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import com.teamon5.livepick.notification.domain.model.NotificationSetting;
import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class NotificationSettingJpaEntityTest {

  @Test
  void 도메인으로_엔티티를_만들고_다시_도메인으로_바꾸면_값이_같다() {
    LocalDateTime now = LocalDateTime.of(2026, 12, 1, 10, 0);
    NotificationSetting setting =
        NotificationSetting.restore(
            1L, UUID.randomUUID(), true, true, false, true, true, now, now, now);

    NotificationSetting restored = NotificationSettingJpaEntity.from(setting).toDomain();

    assertThat(restored).usingRecursiveComparison().isEqualTo(setting);
  }
}
