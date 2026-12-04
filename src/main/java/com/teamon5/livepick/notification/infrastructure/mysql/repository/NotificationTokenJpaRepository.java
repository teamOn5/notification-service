package com.teamon5.livepick.notification.infrastructure.mysql.repository;

import com.teamon5.livepick.notification.infrastructure.mysql.entity.NotificationTokenEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationTokenJpaRepository
    extends JpaRepository<NotificationTokenEntity, Long> {}
