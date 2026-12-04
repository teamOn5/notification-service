package com.teamon5.livepick.notification.infrastructure.mysql.repository;

import com.teamon5.livepick.notification.infrastructure.mysql.entity.NotificationSettingEntity;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationSettingJpaRepository
    extends JpaRepository<NotificationSettingEntity, Long> {

  Optional<NotificationSettingEntity> findByUserId(UUID userId);
}
