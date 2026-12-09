package com.teamon5.livepick.notification.infrastructure.mysql.repository;

import com.teamon5.livepick.notification.infrastructure.mysql.entity.NotificationTokenEntity;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationTokenJpaRepository
    extends JpaRepository<NotificationTokenEntity, Long> {

  Optional<NotificationTokenEntity> findByToken(String token);

  List<NotificationTokenEntity> findAllByUserIdOrderByIdAsc(UUID userId);

  Optional<NotificationTokenEntity> findByUuid(UUID uuid);

  long deleteByUuid(UUID uuid);
}
