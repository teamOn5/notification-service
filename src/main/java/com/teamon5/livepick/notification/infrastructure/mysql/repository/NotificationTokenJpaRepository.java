package com.teamon5.livepick.notification.infrastructure.mysql.repository;

import com.teamon5.livepick.notification.domain.enums.ChannelType;
import com.teamon5.livepick.notification.domain.enums.TokenStatus;
import com.teamon5.livepick.notification.infrastructure.mysql.entity.NotificationTokenEntity;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationTokenJpaRepository
    extends JpaRepository<NotificationTokenEntity, Long> {

  Optional<NotificationTokenEntity> findByToken(String token);

  List<NotificationTokenEntity> findAllByUserIdOrderByIdAsc(UUID userId);

  List<NotificationTokenEntity> findAllByUserIdInAndChannelTypeAndStatus(
      Collection<UUID> userIds, ChannelType channelType, TokenStatus status);

  Optional<NotificationTokenEntity> findByUuid(UUID uuid);

  long deleteByUuid(UUID uuid);
}
