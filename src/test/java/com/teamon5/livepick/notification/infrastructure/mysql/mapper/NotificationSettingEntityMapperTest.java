package com.teamon5.livepick.notification.infrastructure.mysql.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import com.teamon5.livepick.notification.domain.model.NotificationSetting;
import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class NotificationSettingEntityMapperTest {

  @Test
  void 도메인을_엔티티로_바꾸고_다시_도메인으로_바꾸면_값이_같다() {
    LocalDateTime now = LocalDateTime.of(2026, 12, 1, 10, 0);
    NotificationSetting setting =
        NotificationSetting.restore(
            1L, UUID.randomUUID(), true, true, false, true, true, now, now, now);

    NotificationSetting restored =
        NotificationSettingEntityMapper.toDomain(NotificationSettingEntityMapper.toEntity(setting));

    assertThat(restored).usingRecursiveComparison().isEqualTo(setting);
  }
}
