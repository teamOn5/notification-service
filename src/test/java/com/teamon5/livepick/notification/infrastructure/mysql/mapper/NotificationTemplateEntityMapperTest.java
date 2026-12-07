package com.teamon5.livepick.notification.infrastructure.mysql.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import com.teamon5.livepick.notification.domain.enums.ChannelType;
import com.teamon5.livepick.notification.domain.enums.NotificationType;
import com.teamon5.livepick.notification.domain.model.NotificationTemplate;
import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class NotificationTemplateEntityMapperTest {

  @Test
  void 도메인을_엔티티로_바꾸고_다시_도메인으로_바꾸면_값이_같다() {
    LocalDateTime now = LocalDateTime.of(2026, 12, 1, 10, 0);
    NotificationTemplate template =
        NotificationTemplate.restore(
            1L,
            UUID.randomUUID(),
            NotificationType.LIVE_STARTED,
            ChannelType.PUSH,
            "제목",
            "내용",
            false,
            now,
            now);

    NotificationTemplate restored =
        NotificationTemplateEntityMapper.toDomain(
            NotificationTemplateEntityMapper.toEntity(template));

    assertThat(restored).usingRecursiveComparison().isEqualTo(template);
  }
}
