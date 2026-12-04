package com.teamon5.livepick.notification.infrastructure.mysql.repository;

import com.teamon5.livepick.notification.infrastructure.mysql.entity.NotificationTemplateEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationTemplateJpaRepository
    extends JpaRepository<NotificationTemplateEntity, Long> {}
