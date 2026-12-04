package com.teamon5.livepick.notification.infrastructure.mysql.repository;

import com.teamon5.livepick.notification.infrastructure.mysql.entity.NotificationDeliveryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationDeliveryJpaRepository
    extends JpaRepository<NotificationDeliveryEntity, Long> {}
