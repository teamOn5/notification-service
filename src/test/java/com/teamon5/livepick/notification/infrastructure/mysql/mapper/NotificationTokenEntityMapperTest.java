package com.teamon5.livepick.notification.infrastructure.mysql.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import com.teamon5.livepick.notification.domain.enums.ChannelType;
import com.teamon5.livepick.notification.domain.enums.TokenStatus;
import com.teamon5.livepick.notification.domain.model.NotificationToken;
import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class NotificationTokenEntityMapperTest {

  @Test
  void 도메인을_엔티티로_바꾸고_다시_도메인으로_바꾸면_값이_같다() {
    LocalDateTime now = LocalDateTime.of(2026, 12, 1, 10, 0);
    NotificationToken token =
        NotificationToken.restore(
            1L,
            UUID.randomUUID(),
            UUID.randomUUID(),
            ChannelType.PUSH,
            "fcm-token",
            "Galaxy S24",
            TokenStatus.INACTIVE,
            3,
            "UNREGISTERED",
            now,
            now,
            now);

    NotificationToken restored =
        NotificationTokenEntityMapper.toDomain(NotificationTokenEntityMapper.toEntity(token));

    assertThat(restored).usingRecursiveComparison().isEqualTo(token);
  }
}
