package com.teamon5.livepick.notification.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationDeliveryJpaRepository
    extends JpaRepository<NotificationDeliveryJpaEntity, Long> {}
