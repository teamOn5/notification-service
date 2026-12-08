package com.teamon5.livepick.notification.application.service;

import com.msa.common.core.error.BusinessException;
import com.msa.common.core.error.CommonErrorCode;
import com.teamon5.livepick.notification.application.dto.NotificationReadAllResult;
import com.teamon5.livepick.notification.application.dto.NotificationReadResult;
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
public class NotificationReadServiceImpl implements NotificationReadService {

  private static final int LOOKBACK_DAYS = 30;
  private static final ZoneId SERVICE_ZONE = ZoneId.of("Asia/Seoul");

  private final NotificationJpaRepository notificationJpaRepository;

  @Override
  @Transactional
  public NotificationReadResult read(UUID userId, UUID notificationUuid) {
    requireLogin(userId);
    Notification notification = findOwnedNotification(userId, notificationUuid);
    if (!notification.isRead()) {
      notification = save(notification.read(LocalDateTime.now(SERVICE_ZONE)));
    }
    return new NotificationReadResult(notification, countUnread(userId));
  }

  @Override
  @Transactional
  public NotificationReadAllResult readAll(UUID userId, NotificationCategory category) {
    requireLogin(userId);
    int updatedCount = notificationJpaRepository.markAllRead(
        userId, LocalDateTime.now(SERVICE_ZONE), category);
    return new NotificationReadAllResult(updatedCount, countUnread(userId));
  }

  private void requireLogin(UUID userId) {
    if (userId == null) {
      throw new BusinessException(CommonErrorCode.UNAUTHORIZED);
    }
  }

  private Notification findOwnedNotification(UUID userId, UUID notificationUuid) {
    NotificationEntity entity = notificationJpaRepository
        .findByNotificationUuidAndRecipientIdAndDeletedAtIsNull(notificationUuid, userId)
        .orElseThrow(() -> new BusinessException(NotificationErrorCode.NOTIFICATION_NOT_FOUND));
    return NotificationEntityMapper.toDomain(entity);
  }

  private Notification save(Notification notification) {
    return NotificationEntityMapper.toDomain(
        notificationJpaRepository.save(NotificationEntityMapper.toEntity(notification)));
  }

  private long countUnread(UUID userId) {
    LocalDateTime since = LocalDateTime.now(SERVICE_ZONE).minusDays(LOOKBACK_DAYS);
    return notificationJpaRepository
        .countByRecipientIdAndReadFalseAndDeletedAtIsNullAndCreatedAtGreaterThanEqual(
            userId, since);
  }
}
