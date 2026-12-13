package com.teamon5.livepick.notification.application.service;

import com.msa.common.core.error.BusinessException;
import com.msa.common.core.error.CommonErrorCode;
import com.teamon5.livepick.notification.domain.enums.NotificationCategory;
import com.teamon5.livepick.notification.domain.exception.NotificationErrorCode;
import com.teamon5.livepick.notification.domain.model.Notification;
import com.teamon5.livepick.notification.infrastructure.mysql.entity.NotificationEntity;
import com.teamon5.livepick.notification.infrastructure.mysql.mapper.NotificationEntityMapper;
import com.teamon5.livepick.notification.infrastructure.mysql.repository.NotificationJpaRepository;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NotificationCommandServiceImpl implements NotificationCommandService {

  private static final ZoneId SERVICE_ZONE = ZoneId.of("Asia/Seoul");

  private final NotificationJpaRepository notificationJpaRepository;

  @Override
  @Transactional
  public void delete(UUID userId, UUID notificationUuid) {
    requireLogin(userId);
    NotificationEntity entity = notificationJpaRepository
        .findByNotificationUuidAndRecipientIdAndDeletedAtIsNull(notificationUuid, userId)
        .orElseThrow(() -> new BusinessException(NotificationErrorCode.NOTIFICATION_NOT_FOUND));
    Notification deleted = NotificationEntityMapper.toDomain(entity).delete(now());
    notificationJpaRepository.save(NotificationEntityMapper.toEntity(deleted));
  }

  @Override
  @Transactional
  public int deleteReadNotifications(UUID userId, NotificationCategory category) {
    requireLogin(userId);
    if (category == null) {
      return notificationJpaRepository.softDeleteRead(userId, now());
    }
    return notificationJpaRepository.softDeleteReadByCategory(userId, category, now());
  }

  private void requireLogin(UUID userId) {
    if (userId == null) {
      throw new BusinessException(CommonErrorCode.UNAUTHORIZED);
    }
  }

  private LocalDateTime now() {
    return LocalDateTime.now(SERVICE_ZONE);
  }
}
